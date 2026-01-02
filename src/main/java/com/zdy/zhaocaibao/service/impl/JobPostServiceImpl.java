package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.exception.ServiceException;
import com.zdy.zhaocaibao.dto.JobQueryDTO;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.mapper.JobPostMapper;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zdy.zhaocaibao.vo.JobPostVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 招聘职位表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class JobPostServiceImpl extends ServiceImpl<JobPostMapper, JobPost> implements IJobPostService {

    @Autowired
    private IEnterpriseService enterpriseService;

    @Override
    public Page<JobPostVO> searchJobs(JobQueryDTO queryDTO) {
        Page<JobPostVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return baseMapper.selectJobPage(page, queryDTO);
    }

    @Override
    public JobPostVO getJobDetail(Long id) {
        // 增加热度
        baseMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<JobPost>()
                .eq(JobPost::getId, id)
                .setSql("hot_level = hot_level + 1"));
        
        return baseMapper.selectJobDetail(id);
    }

    @Override
    public Long createJob(JobPost jobPost, Long userId) {
        // 1. 获取企业信息
        Enterprise enterprise = enterpriseService.getByUserId(userId);
        if (enterprise == null) {
            throw new ServiceException("请先完善企业信息");
        }
        // 2. 校验审核状态 (可选: 只有审核通过才能发布)
        if (enterprise.getAuditStatus() != 1) {
             throw new ServiceException("企业资质审核未通过，无法发布职位");
        }

        // 3. 填充信息
        jobPost.setEnterpriseId(enterprise.getId());
        jobPost.setCreateTime(LocalDateTime.now());
        jobPost.setHotLevel(0);
        jobPost.setStatus(1); // 默认招聘中

        save(jobPost);
        return jobPost.getId();
    }

    @Override
    public List<JobPost> getMyPostedJobs(Long userId) {
        Enterprise enterprise = enterpriseService.getByUserId(userId);
        if (enterprise == null) {
            throw new ServiceException("企业信息不存在");
        }
        return list(new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getEnterpriseId, enterprise.getId())
                .orderByDesc(JobPost::getCreateTime));
    }

    @Override
    public void updateJobStatus(Long id, Integer status, Long userId) {
        JobPost jobPost = getById(id);
        if (jobPost == null) {
            throw new ServiceException("职位不存在");
        }
        
        // 如果 userId 为 null，说明是管理员操作
        if (userId != null) {
            Enterprise enterprise = enterpriseService.getByUserId(userId);
            if (enterprise == null) {
                throw new ServiceException("企业信息不存在");
            }
            if (!jobPost.getEnterpriseId().equals(enterprise.getId())) {
                throw new ServiceException("无权操作该职位");
            }
        }
        
        jobPost.setStatus(status);
        updateById(jobPost);
    }
}
