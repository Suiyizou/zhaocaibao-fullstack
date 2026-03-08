package com.zdy.zhaocaibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 聊天消息实体
 */
@Data
@TableName("chat_message")
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息 ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 消息类型：SEND_MSG-发送消息，JOIN_MSG-加入聊天，LEAVE_MSG-离开聊天
     */
    private String type;

    /**
     * 发送者 ID
     */
    private Long senderId;

    /**
     * 发送者名称
     */
    private String senderName;

    /**
     * 接收者 ID (如果是群聊可以为 null)
     */
    private Long receiverId;

    /**
     * 关联的职位 ID (用于区分是哪个职位的聊天)
     */
    private Long jobId;

    /**
     * 职位标题
     */
    private String jobTitle;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 发送时间（用于前端显示）
     */
    private LocalDateTime sendTime;

    /**
     * 是否已读
     */
    private Integer isRead;

    // 构造函数
    public ChatMessage() {}

    public ChatMessage(String type, Long senderId, String senderName, String content, LocalDateTime createTime) {
        this.type = type;
        this.senderId = senderId;
        this.senderName = senderName;
        this.content = content;
        this.createTime = createTime;
        this.sendTime = createTime; // 默认 sendTime 等于 createTime
        this.isRead = 0;
    }
}
