package com.zdy.zhaocaibao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zdy.zhaocaibao.entity.SysMessage;

import java.util.List;

/**
 * 系统消息 服务接口
 */
public interface ISysMessageService extends IService<SysMessage> {

    /**
     * 发送面试通知
     */
    void sendInterviewNotification(Long applicantId, Long interviewId, String jobTitle, String interviewTime,
                                   String interviewPlace, String interviewer);

    /**
     * 发送状态变更通知
     */
    void sendStatusChangeNotification(Long applicantId, Integer oldStatus, Integer newStatus, String jobTitle);

    /**
     * 发送录用通知
     */
    void sendOfferNotification(Long applicantId, String jobTitle, String offerDetails);

    /**
     * 获取用户未读消息数量
     */
    Integer getUnreadCount(Long userId);

    /**
     * 获取用户消息列表
     */
    List<SysMessage> getUserMessages(Long userId, Integer limit);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId, Long userId);

    /**
     * 标记所有消息为已读
     */
    void markAllAsRead(Long userId);
}