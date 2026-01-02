package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.exception.ServiceException;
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
        record.setStatus(1); // 1-已投递/待查看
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

        // 4. 更新状态
        record.setStatus(status);
        updateById(record);
    }
}
