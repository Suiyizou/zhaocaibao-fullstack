package com.zdy.zhaocaibao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zdy.zhaocaibao.vo.ApplicationRecordVO;

import java.util.List;

/**
 * <p>
 * 投递与流程记录表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface IApplicationRecordService extends IService<ApplicationRecord> {

    /**
     * 提交投递申请
     * @param userId 当前用户ID
     * @param jobId 职位ID
     * @return 是否成功
     */
    boolean submitApplication(Long userId, Long jobId);

    /**
     * 获取我的投递记录
     * @param userId 用户ID
     * @return 投递记录列表
     */
    List<ApplicationRecordVO> getMyApplications(Long userId);

    /**
     * 获取企业收到的简历
     * @param userId 企业用户ID
     * @param jobId 职位ID(可选筛选)
     * @param status 状态(可选筛选)
     * @return 申请记录列表
     */
    Page<ApplicationRecordVO> getReceivedApplications(Long userId, Long jobId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 更新投递状态
     * @param id 记录ID
     * @param status 新状态
     * @param userId 企业用户ID(用于鉴权)
     */
    void updateStatus(Long id, Integer status, Long userId);
}
