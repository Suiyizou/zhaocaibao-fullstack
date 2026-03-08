package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 简历信息表
 */
@Data
@TableName("resume")
public class Resume implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联sys_user
     */
    private Long userId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 性别: 0-女, 1-男, 2-保密
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private LocalDate birthday;

    /**
     * 最高学历(关联字典)
     */
    private String eduLevel;

    /**
     * 工作年限
     */
    private Integer experienceYear;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 简历邮箱
     */
    private String email;

    /**
     * 个人标签(如: Java,Vue,大厂经历)
     */
    private String tags;

    /**
     * 结构化内容(存储教育经历、工作项目经验等详情)
     */
    private String contentJson;

    /**
     * 原始简历文件(PDF/Word)地址
     */
    private String attachmentUrl;

    /**
     * Markdown 格式的简历内容
     */
    private String mdContent;

    /**
     * 生成的 PDF 简历地址
     */
    private String pdfUrl;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
