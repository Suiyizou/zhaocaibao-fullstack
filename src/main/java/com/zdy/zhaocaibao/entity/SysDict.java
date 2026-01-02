package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 字典表
 */
@Data
@TableName("sys_dict")
public class SysDict implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 字典类型(如: edu_level)
     */
    private String type;

    /**
     * 展示文字(如: 本科)
     */
    private String label;

    /**
     * 实际值(如: 1)
     */
    private String value;

    /**
     * 排序
     */
    private Integer sort;
}
