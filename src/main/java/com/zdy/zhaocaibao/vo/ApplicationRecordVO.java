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
    // 应聘者姓名
    private String applicantName;
    // 学历
    private String eduLevel;
    // 工作年限
    private Integer workExp;
    // 联系电话
    private String phone;
}
