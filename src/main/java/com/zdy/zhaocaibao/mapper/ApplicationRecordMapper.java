package com.zdy.zhaocaibao.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zdy.zhaocaibao.vo.ApplicationRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 投递与流程记录表 Mapper 接口
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface ApplicationRecordMapper extends BaseMapper<ApplicationRecord> {

    /**
     * 查询我的投递记录
     */
    List<ApplicationRecordVO> selectMyApplications(@Param("userId") Long userId);

    /**
     * 查询企业收到的简历
     */
    Page<ApplicationRecordVO> selectReceivedApplications(Page<ApplicationRecordVO> page, 
                                                         @Param("enterpriseId") Long enterpriseId,
                                                         @Param("jobId") Long jobId,
                                                         @Param("status") Integer status);
}
