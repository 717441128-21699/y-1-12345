package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.message.MessagePageQueryDTO;
import com.hazchem.supervision.dto.message.MessageSendDTO;
import com.hazchem.supervision.service.MessageService;
import com.hazchem.supervision.vo.message.MessageListVO;
import com.hazchem.supervision.vo.message.MessageVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/page")
    public Result<PageResult<MessageListVO>> page(MessagePageQueryDTO queryDTO) {
        return Result.success(messageService.pageList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<MessageVO> getById(@PathVariable Long id) {
        return Result.success(messageService.getById(id));
    }

    @PostMapping("/send")
    public Result<Void> sendMessage(@Valid @RequestBody MessageSendDTO sendDTO) {
        messageService.sendMessage(sendDTO);
        return Result.success();
    }

    @PostMapping("/batch-send")
    public Result<Void> batchSendMessage(@Valid @RequestBody List<MessageSendDTO> sendDTOList) {
        messageService.batchSendMessage(sendDTOList);
        return Result.success();
    }

    @PostMapping("/read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success();
    }

    @PostMapping("/batch-read")
    public Result<Void> batchMarkAsRead(@RequestBody List<Long> ids) {
        messageService.batchMarkAsRead(ids);
        return Result.success();
    }

    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        messageService.markAllAsRead();
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        return Result.success(messageService.getUnreadCount());
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return Result.success();
    }

    @DeleteMapping("/batch")
    public Result<Void> batchDeleteMessage(@RequestBody List<Long> ids) {
        messageService.batchDeleteMessage(ids);
        return Result.success();
    }
}
