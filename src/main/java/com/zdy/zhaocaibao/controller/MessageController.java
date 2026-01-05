package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    /**
     * 获取消息列表 (Mock)
     * 适配 Arco Design Pro 前端
     */
    @PostMapping("/list")
    public Result<List<Object>> getMessageList() {
        // 返回空列表，消除前端报错
        return Result.success(new ArrayList<>());
    }
    
    /**
     * 标记已读 (Mock)
     */
    @PostMapping("/read")
    public Result<?> readMessage() {
        return Result.success();
    }
}
