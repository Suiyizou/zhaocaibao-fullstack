package com.zdy.zhaocaibao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.dto.JobQueryDTO;
import com.zdy.zhaocaibao.entity.JobPost;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zdy.zhaocaibao.vo.JobPostVO;

import java.util.List;

/**
 * <p>
 * 招聘职位表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface IJobPostService extends IService<JobPost> {

    /**
     * 分页搜索职位列表
     * @param queryDTO 查询条件
     * @return 职位列表(包含企业信息)
     */
    Page<JobPostVO> searchJobs(JobQueryDTO queryDTO);

    /**
     * 获取职位详情(包含企业信息)
     * @param id 职位ID
     * @return 职位详情
     */
    JobPostVO getJobDetail(Long id);

    /**
     * 发布职位
     * @param jobPost 职位信息
     * @param userId 当前用户ID
     * @return 职位ID
     */
    Long createJob(JobPost jobPost, Long userId);

    /**
     * 获取我发布的职位
     * @param userId 当前用户ID
     * @return 职位列表
     */
    List<JobPost> getMyPostedJobs(Long userId);

    /**
     * 修改职位状态
     * @param id 职位ID
     * @param status 状态
     * @param userId 当前用户ID
     */
    void updateJobStatus(Long id, Integer status, Long userId);
}
