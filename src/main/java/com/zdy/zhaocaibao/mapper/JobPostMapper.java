package com.zdy.zhaocaibao.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.dto.JobQueryDTO;
import com.zdy.zhaocaibao.entity.JobPost;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zdy.zhaocaibao.vo.JobPostVO;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 招聘职位表 Mapper 接口
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface JobPostMapper extends BaseMapper<JobPost> {

    /**
     * 自定义分页查询职位列表
     */
    Page<JobPostVO> selectJobPage(Page<JobPostVO> page, @Param("query") JobQueryDTO queryDTO);

    /**
     * 查询职位详情
     */
    JobPostVO selectJobDetail(@Param("id") Long id);
}
