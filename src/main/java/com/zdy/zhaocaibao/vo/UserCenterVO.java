package com.zdy.zhaocaibao.vo;

import lombok.Data;

@Data
public class UserCenterVO {
    // --- 基础信息 (sys_user) ---
    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String avatar;
    private String email;

    // --- 应聘者扩展 (APPLICANT) ---
    private String realName;
    private String phone;      // 来自简历的联系电话
    private String eduLevel;
    private Long appliedCount; // 已投递数量

    // --- 企业扩展 (ENTERPRISE) ---
    private String enterpriseName;
    private String industry;
    private Integer auditStatus;
    private Integer activeJobsCount;   // 在招职位数
    private Integer pendingResumeCount; // 待处理简历数
}
