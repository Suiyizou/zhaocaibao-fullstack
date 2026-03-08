package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zdy.zhaocaibao.common.ApplicationStatus;
import com.zdy.zhaocaibao.entity.SysMessage;
import com.zdy.zhaocaibao.mapper.SysMessageMapper;
import com.zdy.zhaocaibao.service.ISysMessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统消息 服务实现类
 */
@Service
public class SysMessageServiceImpl extends ServiceImpl<SysMessageMapper, SysMessage> implements ISysMessageService {

    @Override
    public void sendInterviewNotification(Long applicantId, Long interviewId, String jobTitle, String interviewTime,
                                         String interviewPlace, String interviewer) {
        SysMessage message = new SysMessage();
        message.setUserId(applicantId);
        message.setTitle("面试邀请通知");
        message.setContent(String.format(
            "您申请的职位【%s】已通过初步筛选，企业邀请您参加面试。\n" +
            "面试时间：%s\n" +
            "面试地点：%s\n" +
            "面试官：%s\n" +
            "请提前做好准备，祝您面试顺利！",
            jobTitle, interviewTime, interviewPlace, interviewer
        ));
        message.setType(2); // 面试通知
        message.setRelatedId(interviewId);
        message.setRelatedType("interview");
        message.setIsRead(0);
        message.setCreatedTime(LocalDateTime.now());

        save(message);
    }

    @Override
    public void sendStatusChangeNotification(Long applicantId, Integer oldStatus, Integer newStatus, String jobTitle) {
        String oldStatusText = ApplicationStatus.getStatusText(oldStatus);
        String newStatusText = ApplicationStatus.getStatusText(newStatus);

        SysMessage message = new SysMessage();
        message.setUserId(applicantId);
        message.setTitle("申请状态更新");
        message.setContent(String.format(
            "您的职位申请【%s】状态已更新：%s → %s",
            jobTitle, oldStatusText, newStatusText
        ));
        message.setType(4); // 状态变更通知
        message.setRelatedId(null);
        message.setRelatedType("application");
        message.setIsRead(0);
        message.setCreatedTime(LocalDateTime.now());

        save(message);
    }

    @Override
    public void sendOfferNotification(Long applicantId, String jobTitle, String offerDetails) {
        SysMessage message = new SysMessage();
        message.setUserId(applicantId);
        message.setTitle("录用通知");
        message.setContent(String.format(
            "恭喜您！您申请的职位【%s】已通过最终审核，企业决定向您发出录用通知。\n" +
            "%s\n" +
            "请及时查看并确认，如有疑问请联系企业HR。",
            jobTitle, offerDetails
        ));
        message.setType(3); // 录用通知
        message.setRelatedId(null);
        message.setRelatedType("job");
        message.setIsRead(0);
        message.setCreatedTime(LocalDateTime.now());

        save(message);
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        LambdaQueryWrapper<SysMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMessage::getUserId, userId)
                   .eq(SysMessage::getIsRead, 0);
        return (int) count(queryWrapper);
    }

    @Override
    public List<SysMessage> getUserMessages(Long userId, Integer limit) {
        LambdaQueryWrapper<SysMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMessage::getUserId, userId)
                   .orderByDesc(SysMessage::getCreatedTime);
        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }
        return list(queryWrapper);
    }

    @Override
    public void markAsRead(Long messageId, Long userId) {
        LambdaUpdateWrapper<SysMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysMessage::getId, messageId)
                    .eq(SysMessage::getUserId, userId)
                    .set(SysMessage::getIsRead, 1);
        update(updateWrapper);
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<SysMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysMessage::getUserId, userId)
                    .eq(SysMessage::getIsRead, 0)
                    .set(SysMessage::getIsRead, 1);
        update(updateWrapper);
    }
}