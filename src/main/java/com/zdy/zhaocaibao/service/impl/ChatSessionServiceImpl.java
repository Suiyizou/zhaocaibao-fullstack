package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.entity.ChatSession;
import com.zdy.zhaocaibao.mapper.ChatSessionMapper;
import com.zdy.zhaocaibao.service.IChatSessionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 聊天会话表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-03-03
 */
@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements IChatSessionService {

    @Override
    public List<ChatSession> getSessionsByUserId(Long userId) {
        return baseMapper.getSessionsByUserId(userId);
    }

    @Override
    public ChatSession getOrCreateSession(Long userId1, Long userId2, Long jobId,
                                          String jobTitle, Long enterpriseId,
                                          String enterpriseName, String enterpriseLogo) {
        // 先查询是否存在
        ChatSession session = baseMapper.getSessionByUsersAndJob(userId1, userId2, jobId);
        if (session != null) {
            return session;
        }

        // 创建新会话（userId1 是求职者，会自动保存求职者信息）
        // 传入 null，让 Mapper 直接从 enterprise 表获取 Logo
        baseMapper.createSession(userId1, userId2, jobId, jobTitle,
                enterpriseId, null, null);

        // 查询刚创建的会话
        return baseMapper.getSessionByUsersAndJob(userId1, userId2, jobId);
    }

    @Override
    public void updateLastMessage(Long sessionId, String lastMessage) {
        baseMapper.updateLastMessage(sessionId, lastMessage, LocalDateTime.now());
    }

    @Override
    public ChatSession getByUserIdAndJobId(Long userId, Long jobId) {
        return getOne(new LambdaQueryWrapper<ChatSession>()
                .and(wrapper -> wrapper.eq(ChatSession::getUserId1, userId)
                        .or().eq(ChatSession::getUserId2, userId))
                .eq(ChatSession::getJobId, jobId));
    }
}
