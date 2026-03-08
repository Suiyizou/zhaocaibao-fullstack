package com.zdy.zhaocaibao.service;

import com.zdy.zhaocaibao.entity.ChatSession;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 聊天会话表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-03-03
 */
public interface IChatSessionService extends IService<ChatSession> {

    /**
     * 获取用户的聊天会话列表
     */
    List<ChatSession> getSessionsByUserId(Long userId);

    /**
     * 获取或创建会话
     */
    ChatSession getOrCreateSession(Long userId1, Long userId2, Long jobId,
                                   String jobTitle, Long enterpriseId,
                                   String enterpriseName, String enterpriseLogo);

    /**
     * 更新最后一条消息
     */
    void updateLastMessage(Long sessionId, String lastMessage);

    /**
     * 根据用户 ID 和职位 ID 获取会话
     */
    ChatSession getByUserIdAndJobId(Long userId, Long jobId);
}
