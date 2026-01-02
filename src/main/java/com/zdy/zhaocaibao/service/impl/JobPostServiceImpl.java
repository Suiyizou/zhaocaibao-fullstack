package com.zdy.zhaocaibao.service.impl;

import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.mapper.JobPostMapper;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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

}
