package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.common.exception.ServiceException;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.Interview;
import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.mapper.InterviewMapper;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IInterviewService;
import com.zdy.zhaocaibao.service.ISysMessageService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.common.ApplicationStatus;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 面试安排表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class InterviewServiceImpl extends ServiceImpl<InterviewMapper, Interview> implements IInterviewService {

    @Autowired
    private IEnterpriseService enterpriseService;
    @Autowired
    private IApplicationRecordService applicationRecordService;
    @Autowired
    private ISysMessageService messageService;
    @Autowired
    private IJobPostService jobPostService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean inviteInterview(Interview interview, Long userId) {
        // 1. 校验企业权限
        Enterprise enterprise = enterpriseService.getByUserId(userId);
        if (enterprise == null) {
            throw new ServiceException("企业信息不存在");
        }

        // 2. 校验投递记录
        ApplicationRecord record = applicationRecordService.getById(interview.getAppRecordId());
        if (record == null) {
            throw new ServiceException("投递记录不存在");
        }
        if (!record.getEnterpriseId().equals(enterprise.getId())) {
            throw new ServiceException("无权操作该记录");
        }

        // 3. 保存面试信息
        interview.setStatus(0); // 0-待进行(待确认)
        save(interview);

        // 4. 更新投递状态为 "待面试"
        Integer oldStatus = record.getStatus();
        record.setStatus(ApplicationStatus.INTERVIEW_PENDING);
        applicationRecordService.updateById(record);

        // 5. 发送面试通知
        try {
            JobPost job = jobPostService.getById(record.getJobId());
            if (job != null) {
                // 发送状态变更通知
                messageService.sendStatusChangeNotification(
                    record.getApplicantId(),
                    oldStatus,
                    ApplicationStatus.INTERVIEW_PENDING,
                    job.getTitle()
                );

                // 发送详细的面试通知
                messageService.sendInterviewNotification(
                    record.getApplicantId(),
                    interview.getId(),
                    job.getTitle(),
                    interview.getInterviewTime() != null ? interview.getInterviewTime().toString() : "待定",
                    interview.getAddress() != null ? interview.getAddress() : "待定",
                    interview.getInterviewer() != null ? interview.getInterviewer() : "企业HR"
                );
            }
        } catch (Exception e) {
            // 通知发送失败不影响主流程
            System.err.println("发送面试通知失败: " + e.getMessage());
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmInterview(Long id, Integer status, Long userId) {
        // 1. 查询面试记录
        Interview interview = getById(id);
        if (interview == null) {
            throw new ServiceException("面试记录不存在");
        }

        // 2. 校验权限 (通过投递记录关联到应聘者)
        ApplicationRecord record = applicationRecordService.getById(interview.getAppRecordId());
        if (!record.getApplicantId().equals(userId)) {
            throw new ServiceException("无权操作该记录");
        }

        // 3. 更新状态
        // status: 1-已接受(待进行), 2-已拒绝(已取消)
        interview.setStatus(status == 1 ? 0 : 2); 
        // 这里逻辑稍微调整一下：
        // 数据库 status: 0-待进行, 1-已完成, 2-已取消
        // 我们可以约定：初始插入是 0。
        // 如果用户拒绝，改为 2。
        // 如果用户接受，保持 0 (或者加一个状态字段表示"已确认")。
        // 为了简单，这里假设用户拒绝才更新为 2，接受则不做状态变更，仅作为通知。
        
        if (status == 2) {
            interview.setStatus(2);
            updateById(interview);
            
            // 同时更新投递状态为 "面试已取消" (假设状态码 6)
            record.setStatus(6);
            applicationRecordService.updateById(record);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitFeedback(Long appRecordId, String feedback, Integer status, Long userId) {
        // 1. 校验企业权限
        Enterprise enterprise = enterpriseService.getByUserId(userId);
        if (enterprise == null) {
            throw new ServiceException("企业信息不存在");
        }

        // 2. 查询投递记录
        ApplicationRecord record = applicationRecordService.getById(appRecordId);
        if (record == null) {
            throw new ServiceException("投递记录不存在");
        }
        if (!record.getEnterpriseId().equals(enterprise.getId())) {
            throw new ServiceException("无权操作该记录");
        }

        // 3. 映射旧状态值到新状态值（兼容旧接口）
        Integer newStatus = status;
        if (status == 3) { // 面试通过
            newStatus = ApplicationStatus.INTERVIEW_PASSED; // 6
        } else if (status == 4) { // 面试不通过
            newStatus = ApplicationStatus.INTERVIEW_FAILED; // 7
        }
        // 其他状态保持不变（理论上不会有）

        // 4. 更新投递记录 (反馈和状态)
        record.setFeedback(feedback);
        record.setStatus(newStatus);
        applicationRecordService.updateById(record);

        // 5. 更新面试记录为已完成
        // 找到该投递记录关联的最近一次面试
        Interview interview = getOne(new LambdaQueryWrapper<Interview>()
                .eq(Interview::getAppRecordId, appRecordId)
                .orderByDesc(Interview::getInterviewTime)
                .last("LIMIT 1"));

        if (interview != null) {
            interview.setStatus(1); // 1-已完成
            updateById(interview);
        }

        return true;
    }
}
