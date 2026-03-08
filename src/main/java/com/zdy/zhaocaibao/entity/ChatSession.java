package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 聊天会话表
 */
@Data
@TableName("chat_session")
public class ChatSession implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID1（应聘者）
     */
    private Long userId1;

    /**
     * 用户 ID2（企业 HR）
     */
    private Long userId2;

    /**
     * 职位 ID
     */
    private Long jobId;

    /**
     * 职位标题
     */
    private String jobTitle;

    /**
     * 企业 ID
     */
    private Long enterpriseId;

    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * 企业 Logo
     */
    private String enterpriseLogo;

    /**
     * 求职者用户 ID（应聘者 ID）
     */
    private Long applicantId;

    /**
     * 求职者姓名
     */
    private String applicantName;

    /**
     * 求职者头像
     */
    private String applicantAvatar;

    /**
     * 最后一条消息内容
     */
    private String lastMessage;

    /**
     * 最后一条消息时间
     */
    private LocalDateTime lastMessageTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
