package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.entity.SysMessage;
import com.zdy.zhaocaibao.service.ISysMessageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private ISysMessageService messageService;

    /**
     * 获取当前用户的消息列表
     */
    @GetMapping("/list")
    public Result<List<SysMessage>> getMessageList(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<SysMessage> messages = messageService.getUserMessages(userId, 50);
        return Result.success(messages);
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Integer count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 标记单条消息为已读
     */
    @PostMapping("/read/{id}")
    public Result<?> readMessage(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        messageService.markAsRead(id, userId);
        return Result.success();
    }

    /**
     * 标记所有消息为已读
     */
    @PostMapping("/read-all")
    public Result<?> readAllMessages(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        messageService.markAllAsRead(userId);
        return Result.success();
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        com.zdy.zhaocaibao.entity.SysUser currentUser =
            (com.zdy.zhaocaibao.entity.SysUser) request.getAttribute("currentUser");
        return currentUser.getId();
    }
}
