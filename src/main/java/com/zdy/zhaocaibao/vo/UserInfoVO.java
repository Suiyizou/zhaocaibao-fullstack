package com.zdy.zhaocaibao.vo;

import com.zdy.zhaocaibao.entity.SysUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserInfoVO extends SysUser {
    // --- 企业信息 ---
    private String enterpriseName;
    private Integer enterpriseAuditStatus; // 0-待审, 1-通过, 2-驳回

    // --- 应聘者信息 ---
    private String realName;
    private String eduLevel;
    private Integer experienceYear;
    private String resumeAttachmentUrl;
}
