package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.mapper.ResumeMapper;
import com.zdy.zhaocaibao.service.IResumeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 * 简历信息表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements IResumeService {

    @Override
    public Resume getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Resume>().eq(Resume::getUserId, userId));
    }

    @Override
    public boolean saveOrUpdateResume(Resume resume) {
        if (resume.getUserId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        
        // 检查该用户是否已有简历
        Resume existResume = getByUserId(resume.getUserId());
        if (existResume != null) {
            resume.setId(existResume.getId());
        }
        
        resume.setUpdateTime(LocalDateTime.now());
        return saveOrUpdate(resume);
    }
}
