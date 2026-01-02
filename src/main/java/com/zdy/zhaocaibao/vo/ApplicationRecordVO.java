package com.zdy.zhaocaibao.vo;

import com.zdy.zhaocaibao.entity.ApplicationRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ApplicationRecordVO extends ApplicationRecord {
    // 职位名称
    private String jobTitle;
    // 企业名称
    private String enterpriseName;
    // 薪资范围
    private Integer jobSalaryMin;
    private Integer jobSalaryMax;
    // 城市
    private String jobCity;

    // --- 候选人信息 ---
    private String candidateName;
    private String candidateEdu;
    private Integer candidateExp;
    private String candidatePhone;
}
