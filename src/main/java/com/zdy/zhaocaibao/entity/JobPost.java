package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 招聘职位表
 */
@Data
@TableName("job_post")
public class JobPost implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属企业
     */
    private Long enterpriseId;

    /**
     * 职位标题
     */
    private String title;

    /**
     * 职位类别
     */
    private String category;

    /**
     * 最低薪资(k)
     */
    private Integer salaryMin;

    /**
     * 最高薪资(k)
     */
    private Integer salaryMax;

    /**
     * 城市
     */
    private String city;

    /**
     * 任职要求
     */
    private String requirement;

    /**
     * 职位描述
     */
    private String description;

    /**
     * 热度值(点击量)
     */
    private Integer hotLevel;

    /**
     * 1-招聘中, 0-已下架
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
