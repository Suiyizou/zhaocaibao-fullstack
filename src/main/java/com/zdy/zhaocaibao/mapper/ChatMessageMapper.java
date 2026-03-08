package com.zdy.zhaocaibao.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.entity.ChatMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 聊天消息表 Mapper 接口
 * </p>
 *
 * @author zdy
 * @since 2026-03-03
 */
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    /**
     * 获取聊天记录
     */
    List<ChatMessage> getMessages(@Param("userId1") Long userId1,
                                  @Param("userId2") Long userId2,
                                  @Param("jobId") Long jobId,
                                  @Param("limit") int limit);

    /**
     * 获取未读消息数量
     */
    int getUnreadCount(@Param("currentUserId") Long currentUserId,
                       @Param("otherUserId") Long otherUserId,
                       @Param("jobId") Long jobId);

    /**
     * 标记消息为已读
     */
    void markAsRead(@Param("currentUserId") Long currentUserId,
                    @Param("otherUserId") Long otherUserId,
                    @Param("jobId") Long jobId);

    /**
     * 获取最后一条消息
     */
    ChatMessage getLastMessage(@Param("userId1") Long userId1,
                               @Param("userId2") Long userId2,
                               @Param("jobId") Long jobId);
}
