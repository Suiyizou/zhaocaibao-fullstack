package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 企业信息表
 */
@Data
@TableName("enterprise")
public class Enterprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联sys_user(负责人账号)
     */
    private Long userId;

    /**
     * 企业名称
     */
    private String name;

    /**
     * 企业Logo
     */
    private String logo;

    /**
     * 行业类别
     */
    private String industry;

    /**
     * 人员规模
     */
    private String scale;

    /**
     * 企业评分(0-5)
     */
    private java.math.BigDecimal enterpriseRating;

    /**
     * 公司介绍
     */
    private String description;

    /**
     * 营业执照图
     */
    private String licenseUrl;

    /**
     * 审核状态: 0-待审, 1-通过, 2-驳回
     */
    private Integer auditStatus;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
