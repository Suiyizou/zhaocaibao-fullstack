package com.zdy.zhaocaibao.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.entity.ChatSession;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 聊天会话表 Mapper 接口
 * </p>
 *
 * @author zdy
 * @since 2026-03-03
 */
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    /**
     * 获取用户的聊天会话列表
     */
    List<ChatSession> getSessionsByUserId(@Param("userId") Long userId);

    /**
     * 获取或创建会话
     */
    ChatSession getSessionByUsersAndJob(@Param("userId1") Long userId1,
                                        @Param("userId2") Long userId2,
                                        @Param("jobId") Long jobId);

    /**
     * 创建会话（自动从 user_id1 关联获取求职者信息）
     */
    int createSession(@Param("userId1") Long userId1,
                      @Param("userId2") Long userId2,
                      @Param("jobId") Long jobId,
                      @Param("jobTitle") String jobTitle,
                      @Param("enterpriseId") Long enterpriseId,
                      @Param("enterpriseName") String enterpriseName,
                      @Param("enterpriseLogo") String enterpriseLogo);

    /**
     * 更新最后一条消息
     */
    int updateLastMessage(@Param("id") Long id,
                          @Param("lastMessage") String lastMessage,
                          @Param("lastMessageTime") LocalDateTime lastMessageTime);
}
