package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.entity.ChatMessage;
import com.zdy.zhaocaibao.entity.ChatSession;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * WebSocket 聊天控制器 - 处理 STOMP 消息
 */
@Controller
public class ChatController {

    @Autowired
    private ChatMessageService chatMessageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 处理发送消息请求
     * 前端发送：POST /app/chat/send
     */
    @MessageMapping("/chat/send")
    public void sendMessage(@Payload ChatMessage message, SimpMessageHeaderAccessor headerAccessor) {
        System.out.println("=== [SEND] 收到发送消息请求：" + message.getContent());

        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null) {
            message.setSenderId(currentUser.getId());
            message.setSenderName(currentUser.getNickname());
            System.out.println("=== [SEND] 发送者：" + currentUser.getId() + " - " + currentUser.getNickname());
        }

        // 保存到服务
        ChatMessage savedMessage = chatMessageService.sendMessage(
                message.getSenderId(),
                message.getSenderName(),
                message.getReceiverId(),
                message.getJobId(),
                message.getJobTitle(),
                message.getContent()
        );
        System.out.println("=== [SEND] 消息已保存到数据库，ID: " + savedMessage.getId());

        // 只发送给接收者
        System.out.println("=== [SEND] 发送消息给接收者：" + message.getReceiverId());
        messagingTemplate.convertAndSendToUser(
                String.valueOf(message.getReceiverId()),
                "/queue/messages",
                savedMessage
        );
    }

    /**
     * 处理加入聊天房间请求
     * 前端发送：POST /app/chat/join
     */
    @MessageMapping("/chat/join")
    public void joinChat(ChatMessage message, SimpMessageHeaderAccessor headerAccessor) {
        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null) {
            message.setSenderId(currentUser.getId());
            message.setSenderName(currentUser.getNickname());
            chatMessageService.setUserOnline(currentUser.getId(), true);
            message.setType("JOIN_MSG");
            message.setContent(currentUser.getNickname() + " 加入了聊天");

            // 通知其他参与者
            messagingTemplate.convertAndSend(
                    "/topic/job-" + message.getJobId() + "-chat",
                    message
            );

            // 广播在线状态变化
            broadcastOnlineStatus(currentUser.getId(), true);
        }
    }

    /**
     * 处理离开聊天房间请求
     * 前端发送：POST /app/chat/leave
     */
    @MessageMapping("/chat/leave")
    public void leaveChat(ChatMessage message, SimpMessageHeaderAccessor headerAccessor) {
        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null) {
            chatMessageService.setUserOnline(currentUser.getId(), false);
            message.setType("LEAVE_MSG");
            message.setContent(currentUser.getNickname() + " 离开了聊天");

            messagingTemplate.convertAndSend(
                    "/topic/job-" + message.getJobId() + "-chat",
                    message
            );

            // 广播在线状态变化
            broadcastOnlineStatus(currentUser.getId(), false);
        }
    }

    /**
     * 广播在线状态变化
     */
    private void broadcastOnlineStatus(Long userId, boolean online) {
        // 广播到/job-{jobId}-chat/topic/online-status
        // 这里简化处理，直接发送到公共主题
        Map<String, Object> statusUpdate = Map.of(
                "userId", userId,
                "online", online,
                "timestamp", System.currentTimeMillis()
        );
        messagingTemplate.convertAndSend("/topic/online-status", statusUpdate);
    }

    /**
     * 获取我的聊天列表
     * 前端发送：POST /app/chat/my-chats
     */
    @MessageMapping("/chat/my-chats")
    @SendToUser("/queue/my-chats")
    public Object getMyChats(SimpMessageHeaderAccessor headerAccessor) {
        System.out.println("=== [MY-CHATS] 开始处理聊天列表请求 ===");
        System.out.println("=== [MY-CHATS] SessionId: " + headerAccessor.getSessionId());
        System.out.println("=== [MY-CHATS] Session Attributes: " + headerAccessor.getSessionAttributes());

        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        System.out.println("=== [MY-CHATS] currentUser: " + (currentUser != null ? currentUser.getUsername() : "null"));

        if (currentUser != null) {
            Object result = chatMessageService.getChatList(currentUser.getId());
            System.out.println("=== [MY-CHATS] 返回聊天列表：" + result);
            return result;
        }

        System.out.println("=== [MY-CHATS] 错误：currentUser 为空，返回空对象");
        return new java.util.HashMap<String, Object>();
    }

    /**
     * 获取联系人列表（基于投递记录）
     * 前端发送：POST /app/chat/contacts
     */
    @MessageMapping("/chat/contacts")
    public void getContacts(SimpMessageHeaderAccessor headerAccessor) {
        System.out.println("=== [CONTACTS] 开始处理联系人请求 ===");
        System.out.println("=== [CONTACTS] SessionId: " + headerAccessor.getSessionId());
        System.out.println("=== [CONTACTS] 所有 session attributes: " + headerAccessor.getSessionAttributes());

        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        System.out.println("=== [CONTACTS] currentUser=" + (currentUser != null ? currentUser.getUsername() : "null"));

        // 获取用户 ID（从 session 或从 headerAccessor 中的简单用户 ID）
        Long userId = null;
        if (currentUser != null) {
            userId = currentUser.getId();
            System.out.println("=== [CONTACTS] 用户 ID: " + userId);
        } else {
            // 尝试从 session attributes 获取 userId
            Object userIdObj = headerAccessor.getSessionAttributes().get("userId");
            if (userIdObj != null) {
                userId = Long.valueOf(userIdObj.toString());
                System.out.println("=== [CONTACTS] 从 session 获取用户 ID: " + userId);
            }
        }

        if (userId != null) {
            List<Map<String, Object>> contacts = chatMessageService.getContactsByApplications(userId);
            System.out.println("=== [CONTACTS] 返回联系人列表，数量：" + contacts.size());

            // 使用 convertAndSendToUser 发送消息（目的地不带 /user 前缀）
            String destination = "/queue/contacts";
            System.out.println("=== [CONTACTS] 准备发送消息到：/user/" + userId + destination);

            messagingTemplate.convertAndSendToUser(
                    String.valueOf(userId),
                    destination,
                    contacts
            );
            System.out.println("=== [CONTACTS] 已调用 convertAndSendToUser");
        } else {
            System.err.println("=== [CONTACTS] 错误：无法获取用户 ID");
        }
    }

    /**
     * 创建或获取会话
     * 前端发送：POST /app/chat/create-session
     */
    @MessageMapping("/chat/create-session")
    @SendToUser("/queue/session-created")
    public Object createSession(@Payload Map<String, Object> params, SimpMessageHeaderAccessor headerAccessor) {
        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null) {
            Long jobId = Long.valueOf(params.get("jobId").toString());
            ChatSession session = chatMessageService.createSessionFromApplication(currentUser.getId(), jobId);
            return session;
        }
        return null;
    }

    /**
     * 处理心跳请求
     * 前端发送：POST /app/chat/heartbeat
     */
    @MessageMapping("/chat/heartbeat")
    public void heartbeat(@Payload Map<String, Object> params, SimpMessageHeaderAccessor headerAccessor) {
        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null) {
            // 更新在线状态
            chatMessageService.setUserOnline(currentUser.getId(), true);
            System.out.println("=== [HEARTBEAT] 用户心跳：" + currentUser.getId());
        }
    }

    /**
     * 获取聊天记录
     * 前端发送：POST /app/chat/history
     */
    @MessageMapping("/chat/history")
    public void getHistory(@Payload Map<String, Object> params, SimpMessageHeaderAccessor headerAccessor) {
        System.out.println("=== [HISTORY] 开始获取聊天记录 ===");
        System.out.println("=== [HISTORY] 请求参数：" + params);

        // 从 WebSocket session 中获取当前用户
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null) {
            Long userId1 = currentUser.getId();
            Long userId2 = Long.valueOf(params.get("userId2").toString());
            Long jobId = Long.valueOf(params.get("jobId").toString());
            // replyTo 格式：/user/queue/chat-history-{jobId}，需要提取 queue 部分
            String replyTo = params.get("replyTo").toString();
            // 提取队列地址：/user/queue/xxx -> /queue/xxx
            String queueDest = replyTo.startsWith("/user") ? replyTo.substring(5) : replyTo;

            System.out.println("=== [HISTORY] userId1=" + userId1 + ", userId2=" + userId2 + ", jobId=" + jobId);
            System.out.println("=== [HISTORY] replyTo=" + replyTo);
            System.out.println("=== [HISTORY] 发送队列地址：" + queueDest);

            List<ChatMessage> history = chatMessageService.getMessages(userId1, userId2, jobId, 50);
            System.out.println("=== [HISTORY] 查询结果数量：" + (history != null ? history.size() : 0));

            // 使用 convertAndSendToUser 发送，框架会自动发送到 /user/{userId}/queue/xxx
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(userId1),
                    queueDest,
                    history
            );
            System.out.println("=== [HISTORY] 消息已发送到 /user/" + userId1 + queueDest);
        } else {
            System.out.println("=== [HISTORY] 错误：currentUser 为空");
        }
    }

    /**
     * 标记消息为已读
     * 前端发送：POST /app/chat/read
     */
    @MessageMapping("/chat/read")
    public void markAsRead(ChatMessage message, SimpMessageHeaderAccessor headerAccessor) {
        // 从 WebSocket session 中获取用户信息
        SysUser currentUser = (SysUser) headerAccessor.getSessionAttributes().get("currentUser");
        if (currentUser != null && message.getReceiverId() != null && message.getJobId() != null) {
            chatMessageService.markAsRead(currentUser.getId(), message.getReceiverId(), message.getJobId());

            // 通知对方消息已读
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(message.getReceiverId()),
                    "/queue/messages-read",
                    java.util.Map.of(
                            "senderId", currentUser.getId(),
                            "jobId", message.getJobId()
                    )
            );
        }
    }
}
