package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.exception.ServiceException;
import com.zdy.zhaocaibao.common.ApplicationStatus;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.mapper.ApplicationRecordMapper;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.service.IResumeService;
import com.zdy.zhaocaibao.service.ISysMessageService;
import com.zdy.zhaocaibao.vo.ApplicationRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 投递与流程记录表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class ApplicationRecordServiceImpl extends ServiceImpl<ApplicationRecordMapper, ApplicationRecord> implements IApplicationRecordService {

    @Autowired
    private IResumeService resumeService;
    @Autowired
    private IJobPostService jobPostService;
    @Autowired
    private IEnterpriseService enterpriseService;

    @Autowired
    private ISysMessageService messageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitApplication(Long userId, Long jobId) {
        // 1. 检查是否已投递过
        Long count = count(new LambdaQueryWrapper<ApplicationRecord>()
                .eq(ApplicationRecord::getApplicantId, userId)
                .eq(ApplicationRecord::getJobId, jobId));
        if (count > 0) {
            throw new ServiceException("您已经投递过该职位，请勿重复投递");
        }

        // 2. 检查是否有简历
        Resume resume = resumeService.getByUserId(userId);
        if (resume == null) {
            throw new ServiceException("请先完善您的简历");
        }

        // 3. 检查职位是否存在及状态
        JobPost jobPost = jobPostService.getById(jobId);
        if (jobPost == null || jobPost.getStatus() != 1) {
            throw new ServiceException("该职位已下架或不存在");
        }

        // 4. 创建投递记录
        ApplicationRecord record = new ApplicationRecord();
        record.setApplicantId(userId);
        record.setJobId(jobId);
        record.setResumeId(resume.getId());
        record.setEnterpriseId(jobPost.getEnterpriseId());
        record.setStatus(ApplicationStatus.APPLIED); // 已投递/待筛选
        record.setApplyTime(LocalDateTime.now());

        return save(record);
    }

    @Override
    public List<ApplicationRecordVO> getMyApplications(Long userId) {
        return baseMapper.selectMyApplications(userId);
    }

    @Override
    public Page<ApplicationRecordVO> getReceivedApplications(Long userId, Long jobId, Integer status, Integer pageNum, Integer pageSize) {
        // 1. 获取当前用户的企业ID
        Enterprise enterprise = enterpriseService.getByUserId(userId);
        if (enterprise == null) {
            throw new ServiceException("企业信息不存在");
        }

        // 2. 分页查询
        Page<ApplicationRecordVO> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectReceivedApplications(page, enterprise.getId(), jobId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status, Long userId) {
        // 1. 获取当前用户的企业ID
        Enterprise enterprise = enterpriseService.getByUserId(userId);
        if (enterprise == null) {
            throw new ServiceException("企业信息不存在");
        }

        // 2. 查询记录
        ApplicationRecord record = getById(id);
        if (record == null) {
            throw new ServiceException("记录不存在");
        }

        // 3. 权限校验
        if (!record.getEnterpriseId().equals(enterprise.getId())) {
            throw new ServiceException("无权操作该记录");
        }

        // 4. 保存旧状态
        Integer oldStatus = record.getStatus();

        // 5. 检查是否为最终状态（如果是最终状态则不允许再修改）
        if (ApplicationStatus.isFinalStatus(oldStatus)) {
            throw new ServiceException("该申请已处于最终状态，无法修改");
        }

        // 6. 验证状态转换是否合法
        Integer[] validNextStatuses = ApplicationStatus.getNextValidStatus(oldStatus);
        boolean isValid = false;
        for (Integer validStatus : validNextStatuses) {
            if (validStatus.equals(status)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            throw new ServiceException("状态转换不合法，当前状态[" + ApplicationStatus.getStatusText(oldStatus) +
                "]不能转换为[" + ApplicationStatus.getStatusText(status) + "]");
        }

        // 7. 更新状态
        record.setStatus(status);
        updateById(record);

        // 7. 发送状态变更通知
        try {
            // 获取职位信息
            JobPost job = jobPostService.getById(record.getJobId());
            if (job != null) {
                messageService.sendStatusChangeNotification(
                    record.getApplicantId(),
                    oldStatus,
                    status,
                    job.getTitle()
                );

                // 如果是录用状态，发送录用通知
                if (status == ApplicationStatus.HIRED) {
                    messageService.sendOfferNotification(
                        record.getApplicantId(),
                        job.getTitle(),
                        "恭喜您被录用！请及时与企业联系确认入职事宜。"
                    );
                }
            }
        } catch (Exception e) {
            // 通知发送失败不影响主流程，但需要记录日志
            // 这里简单打印，实际项目应该使用日志框架
            System.err.println("发送状态变更通知失败: " + e.getMessage());
        }
    }
}
