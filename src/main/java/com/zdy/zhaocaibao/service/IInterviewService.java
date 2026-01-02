package com.zdy.zhaocaibao.service;

import com.zdy.zhaocaibao.entity.Interview;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 面试安排表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface IInterviewService extends IService<Interview> {

    /**
     * 发起面试邀请
     * @param interview 面试信息
     * @param userId 企业用户ID
     * @return 是否成功
     */
    boolean inviteInterview(Interview interview, Long userId);

    /**
     * 确认面试
     * @param id 面试ID
     * @param status 状态: 1-接受, 2-拒绝
     * @param userId 应聘者ID
     * @return 是否成功
     */
    boolean confirmInterview(Long id, Integer status, Long userId);

    /**
     * 提交面试评价
     * @param appRecordId 投递记录ID
     * @param feedback 评价内容
     * @param status 结果状态: 3-通过, 4-不合适
     * @param userId 企业用户ID
     * @return 是否成功
     */
    boolean submitFeedback(Long appRecordId, String feedback, Integer status, Long userId);
}
