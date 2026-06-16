package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.message.MessagePageQueryDTO;
import com.hazchem.supervision.dto.message.MessageQueryDTO;
import com.hazchem.supervision.dto.message.MessageSendDTO;
import com.hazchem.supervision.entity.message.Message;
import com.hazchem.supervision.entity.message.MessageReceiver;
import com.hazchem.supervision.entity.system.SysUser;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.message.MessageMapper;
import com.hazchem.supervision.mapper.message.MessageReceiverMapper;
import com.hazchem.supervision.mapper.system.SysUserMapper;
import com.hazchem.supervision.service.MessageService;
import com.hazchem.supervision.util.SecurityUtils;
import com.hazchem.supervision.vo.message.MessageListVO;
import com.hazchem.supervision.vo.message.MessageVO;
import com.hazchem.supervision.websocket.WebSocketServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final MessageReceiverMapper messageReceiverMapper;
    private final SysUserMapper sysUserMapper;
    private final ObjectMapper objectMapper;

    private static final int MSG_TYPE_SYSTEM = 1;
    private static final int MSG_TYPE_APPROVAL = 2;
    private static final int MSG_TYPE_ALERT = 3;
    private static final int MSG_TYPE_WAYBILL = 4;
    private static final int MSG_TYPE_PERMIT = 5;

    private static final int PRIORITY_HIGH = 1;
    private static final int PRIORITY_MEDIUM = 2;
    private static final int PRIORITY_LOW = 3;

    private static final int UNREAD = 0;
    private static final int READ = 1;

    @Override
    public void sendSystemMessage(String title, String content, List<Long> receiverIds) {
        MessageSendDTO sendDTO = new MessageSendDTO();
        sendDTO.setTitle(title);
        sendDTO.setContent(content);
        sendDTO.setMsgType(MSG_TYPE_SYSTEM);
        sendDTO.setPriority(PRIORITY_MEDIUM);
        sendDTO.setReceiverIds(receiverIds);
        sendMessage(sendDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(MessageSendDTO sendDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();

        Message message = new Message();
        message.setTitle(sendDTO.getTitle());
        message.setContent(sendDTO.getContent());
        message.setMsgType(sendDTO.getMsgType());
        message.setPriority(sendDTO.getPriority() != null ? sendDTO.getPriority() : PRIORITY_MEDIUM);
        message.setBusinessId(sendDTO.getBusinessId());
        message.setBusinessType(sendDTO.getBusinessType());
        message.setSenderId(currentUserId);
        message.setSenderName(currentUsername != null ? currentUsername : "系统");
        messageMapper.insert(message);

        List<Long> receiverIds = sendDTO.getReceiverIds();
        if (receiverIds == null || receiverIds.isEmpty()) {
            throw new BusinessException("接收人不能为空");
        }

        List<SysUser> users = sysUserMapper.selectBatchIds(receiverIds);
        Map<Long, String> userNameMap = users.stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName, (a, b) -> a));

        List<MessageReceiver> receivers = new ArrayList<>();
        for (Long receiverId : receiverIds) {
            MessageReceiver receiver = new MessageReceiver();
            receiver.setMessageId(message.getId());
            receiver.setReceiverId(receiverId);
            receiver.setReceiverName(userNameMap.get(receiverId));
            receiver.setIsRead(UNREAD);
            receivers.add(receiver);
        }

        for (MessageReceiver receiver : receivers) {
            messageReceiverMapper.insert(receiver);
        }

        pushMessageToWebSocket(message, receiverIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSendMessage(List<MessageSendDTO> sendDTOList) {
        if (sendDTOList == null || sendDTOList.isEmpty()) {
            return;
        }
        for (MessageSendDTO sendDTO : sendDTOList) {
            sendMessage(sendDTO);
        }
    }

    @Override
    public PageResult<MessageListVO> pageList(MessagePageQueryDTO queryDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        Page<MessageReceiver> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<MessageReceiver> receiverWrapper = new LambdaQueryWrapper<>();
        receiverWrapper.eq(MessageReceiver::getReceiverId, currentUserId);

        if (queryDTO.getIsRead() != null) {
            receiverWrapper.eq(MessageReceiver::getIsRead, queryDTO.getIsRead());
        }

        receiverWrapper.orderByDesc(MessageReceiver::getCreateTime);
        messageReceiverMapper.selectPage(page, receiverWrapper);

        List<MessageReceiver> receivers = page.getRecords();
        List<MessageListVO> records = new ArrayList<>();

        if (!receivers.isEmpty()) {
            List<Long> messageIds = receivers.stream()
                    .map(MessageReceiver::getMessageId)
                    .collect(Collectors.toList());

            LambdaQueryWrapper<Message> messageWrapper = new LambdaQueryWrapper<>();
            messageWrapper.in(Message::getId, messageIds);
            if (StrUtil.isNotBlank(queryDTO.getTitle())) {
                messageWrapper.like(Message::getTitle, queryDTO.getTitle());
            }
            if (queryDTO.getMsgType() != null) {
                messageWrapper.eq(Message::getMsgType, queryDTO.getMsgType());
            }
            if (queryDTO.getPriority() != null) {
                messageWrapper.eq(Message::getPriority, queryDTO.getPriority());
            }
            if (queryDTO.getStartTime() != null) {
                messageWrapper.ge(Message::getCreateTime, queryDTO.getStartTime());
            }
            if (queryDTO.getEndTime() != null) {
                messageWrapper.le(Message::getCreateTime, queryDTO.getEndTime());
            }

            List<Message> messages = messageMapper.selectList(messageWrapper);
            Map<Long, Message> messageMap = messages.stream()
                    .collect(Collectors.toMap(Message::getId, m -> m, (a, b) -> a));

            for (MessageReceiver receiver : receivers) {
                Message message = messageMap.get(receiver.getMessageId());
                if (message != null) {
                    MessageListVO vo = convertToListVO(message, receiver);
                    records.add(vo);
                }
            }
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public MessageVO getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        Message message = messageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }

        LambdaQueryWrapper<MessageReceiver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageReceiver::getMessageId, id);
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        MessageReceiver receiver = messageReceiverMapper.selectOne(wrapper);

        if (receiver == null) {
            throw new BusinessException("无权查看该消息");
        }

        if (receiver.getIsRead() == UNREAD) {
            markAsRead(id);
        }

        return convertToVO(message, receiver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        LambdaUpdateWrapper<MessageReceiver> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MessageReceiver::getMessageId, id);
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        wrapper.eq(MessageReceiver::getIsRead, UNREAD);
        wrapper.set(MessageReceiver::getIsRead, READ);
        wrapper.set(MessageReceiver::getReadTime, LocalDateTime.now());
        messageReceiverMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchMarkAsRead(List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }
        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaUpdateWrapper<MessageReceiver> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(MessageReceiver::getMessageId, ids);
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        wrapper.eq(MessageReceiver::getIsRead, UNREAD);
        wrapper.set(MessageReceiver::getIsRead, READ);
        wrapper.set(MessageReceiver::getReadTime, LocalDateTime.now());
        messageReceiverMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        LambdaUpdateWrapper<MessageReceiver> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        wrapper.eq(MessageReceiver::getIsRead, UNREAD);
        wrapper.set(MessageReceiver::getIsRead, READ);
        wrapper.set(MessageReceiver::getReadTime, LocalDateTime.now());
        messageReceiverMapper.update(null, wrapper);
    }

    @Override
    public Integer getUnreadCount() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return 0;
        }

        LambdaQueryWrapper<MessageReceiver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        wrapper.eq(MessageReceiver::getIsRead, UNREAD);
        Long count = messageReceiverMapper.selectCount(wrapper);
        return count.intValue();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        LambdaQueryWrapper<MessageReceiver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageReceiver::getMessageId, id);
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        messageReceiverMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteMessage(List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }
        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaQueryWrapper<MessageReceiver> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(MessageReceiver::getMessageId, ids);
        wrapper.eq(MessageReceiver::getReceiverId, currentUserId);
        messageReceiverMapper.delete(wrapper);
    }

    @Override
    public void pushByBusinessType(String businessType, Long businessId, String title, String content, List<Long> receiverIds) {
        MessageSendDTO sendDTO = new MessageSendDTO();
        sendDTO.setTitle(title);
        sendDTO.setContent(content);
        sendDTO.setBusinessType(businessType);
        sendDTO.setBusinessId(businessId);
        sendDTO.setReceiverIds(receiverIds);

        Integer msgType = getMsgTypeByBusinessType(businessType);
        sendDTO.setMsgType(msgType);
        sendDTO.setPriority(PRIORITY_MEDIUM);

        sendMessage(sendDTO);
    }

    private void pushMessageToWebSocket(Message message, List<Long> receiverIds) {
        try {
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("id", message.getId());
            messageData.put("title", message.getTitle());
            messageData.put("content", message.getContent());
            messageData.put("msgType", message.getMsgType());
            messageData.put("msgTypeName", getMsgTypeName(message.getMsgType()));
            messageData.put("priority", message.getPriority());
            messageData.put("priorityName", getPriorityName(message.getPriority()));
            messageData.put("businessId", message.getBusinessId());
            messageData.put("businessType", message.getBusinessType());
            messageData.put("senderName", message.getSenderName());
            messageData.put("createTime", message.getCreateTime());

            String jsonMessage = objectMapper.writeValueAsString(messageData);

            for (Long receiverId : receiverIds) {
                WebSocketServer.sendMessageToUser(receiverId, jsonMessage);
            }

            log.info("WebSocket消息推送完成，消息ID：{}，接收人数：{}", message.getId(), receiverIds.size());
        } catch (JsonProcessingException e) {
            log.error("WebSocket消息序列化失败", e);
        } catch (Exception e) {
            log.error("WebSocket消息推送失败", e);
        }
    }

    private Integer getMsgTypeByBusinessType(String businessType) {
        if (StrUtil.isBlank(businessType)) {
            return MSG_TYPE_SYSTEM;
        }
        return switch (businessType.toLowerCase()) {
            case "permit", "许可" -> MSG_TYPE_PERMIT;
            case "waybill", "运单" -> MSG_TYPE_WAYBILL;
            case "alert", "告警" -> MSG_TYPE_ALERT;
            case "approval", "审批" -> MSG_TYPE_APPROVAL;
            default -> MSG_TYPE_SYSTEM;
        };
    }

    private MessageListVO convertToListVO(Message message, MessageReceiver receiver) {
        MessageListVO vo = BeanUtil.copyProperties(message, MessageListVO.class);
        vo.setIsRead(receiver.getIsRead());
        vo.setReadTime(receiver.getReadTime());
        vo.setMsgTypeName(getMsgTypeName(message.getMsgType()));
        vo.setPriorityName(getPriorityName(message.getPriority()));
        return vo;
    }

    private MessageVO convertToVO(Message message, MessageReceiver receiver) {
        MessageVO vo = BeanUtil.copyProperties(message, MessageVO.class);
        vo.setIsRead(receiver.getIsRead());
        vo.setReadTime(receiver.getReadTime());
        vo.setMsgTypeName(getMsgTypeName(message.getMsgType()));
        vo.setPriorityName(getPriorityName(message.getPriority()));
        return vo;
    }

    private String getMsgTypeName(Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case MSG_TYPE_SYSTEM -> "系统通知";
            case MSG_TYPE_APPROVAL -> "审批通知";
            case MSG_TYPE_ALERT -> "告警通知";
            case MSG_TYPE_WAYBILL -> "运单通知";
            case MSG_TYPE_PERMIT -> "许可通知";
            default -> "未知";
        };
    }

    private String getPriorityName(Integer priority) {
        if (priority == null) {
            return null;
        }
        return switch (priority) {
            case PRIORITY_HIGH -> "高";
            case PRIORITY_MEDIUM -> "中";
            case PRIORITY_LOW -> "低";
            default -> "未知";
        };
    }
}
