package com.zdy.zhaocaibao.vo;

import com.zdy.zhaocaibao.entity.JobPost;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class JobPostVO extends JobPost {
    // 企业名称
    private String enterpriseName;
    // 企业Logo
    private String enterpriseLogo;
    // 企业规模
    private String enterpriseScale;
    // 行业类别
    private String enterpriseIndustry;
    // 企业评分(0-5)
    private java.math.BigDecimal enterpriseRating;
    // 企业介绍
    private String enterpriseDesc;
}
