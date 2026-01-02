package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 面试安排表
 */
@Data
@TableName("interview")
public class Interview implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联投递记录
     */
    private Long appRecordId;

    /**
     * 面试时间
     */
    private LocalDateTime interviewTime;

    /**
     * 面试地点(或会议链接)
     */
    private String address;

    /**
     * 面试官姓名
     */
    private String interviewer;

    /**
     * 面试类型: 0-线下面试, 1-远程面试
     */
    private Integer type;

    /**
     * 0-待进行, 1-已完成, 2-已取消
     */
    private Integer status;
}
