package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统消息表
 */
@Data
@TableName("sys_message")
public class SysMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 接收用户ID
     */
    private Long userId;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型: 1-系统通知, 2-面试通知, 3-录用通知, 4-状态变更通知
     */
    private Integer type;

    /**
     * 关联业务ID（如面试ID、投递记录ID）
     */
    private Long relatedId;

    /**
     * 关联业务类型: interview, application, job
     */
    private String relatedType;

    /**
     * 是否已读: 0-未读, 1-已读
     */
    private Integer isRead;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 获取消息类型文本
     */
    public String getTypeText() {
        if (type == null) return "未知";
        switch (type) {
            case 1: return "系统通知";
            case 2: return "面试通知";
            case 3: return "录用通知";
            case 4: return "状态变更";
            default: return "其他通知";
        }
    }
}