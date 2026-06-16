package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.message.MessagePageQueryDTO;
import com.hazchem.supervision.dto.message.MessageSendDTO;
import com.hazchem.supervision.vo.message.MessageListVO;
import com.hazchem.supervision.vo.message.MessageVO;

import java.util.List;

public interface MessageService {

    void sendSystemMessage(String title, String content, List<Long> receiverIds);

    void sendMessage(MessageSendDTO sendDTO);

    void batchSendMessage(List<MessageSendDTO> sendDTOList);

    PageResult<MessageListVO> pageList(MessagePageQueryDTO queryDTO);

    MessageVO getById(Long id);

    void markAsRead(Long id);

    void batchMarkAsRead(List<Long> ids);

    void markAllAsRead();

    Integer getUnreadCount();

    void deleteMessage(Long id);

    void batchDeleteMessage(List<Long> ids);

    void pushByBusinessType(String businessType, Long businessId, String title, String content, List<Long> receiverIds);
}
