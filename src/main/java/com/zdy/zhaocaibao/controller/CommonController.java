package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.common.exception.ServiceException;
import com.zdy.zhaocaibao.entity.SysDict;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.ISysDictService;
import com.zdy.zhaocaibao.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/common")
public class CommonController {

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysUserService sysUserService;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Value("${server.port}")
    private String port;

    /**
     * 获取字典
     */
    @GetMapping("/dict/{type}")
    public Result<List<SysDict>> getDict(@PathVariable String type) {
        return Result.success(sysDictService.list(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getType, type)
                .orderByAsc(SysDict::getSort)));
    }

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        // 1. 获取原文件名
        String originalFilename = file.getOriginalFilename();
        // 2. 获取文件后缀
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        // 3. 生成新文件名 (UUID + 时间)
        String fileName = UUID.randomUUID().toString() + suffix;
        
        // 4. 按日期分类目录
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        String datePath = sdf.format(new Date());
        File destDir = new File(uploadPath + datePath);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        try {
            // 5. 保存文件
            file.transferTo(new File(destDir, fileName));
            
            // 6. 返回访问URL
            // 返回相对路径，前端可以通过 /uploads/ + relativePath 访问
            String relativePath = datePath + "/" + fileName;
            String accessPath = "/uploads/" + relativePath;
            return Result.success(accessPath);
        } catch (IOException e) {
            throw new ServiceException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传用户头像
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        // 1. 上传文件
        Result<String> uploadResult = upload(file, request);
        String avatarUrl = uploadResult.getData();

        // 2. 获取当前用户
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        if (currentUser == null) {
            throw new ServiceException("用户未登录");
        }

        // 3. 更新用户头像
        currentUser.setAvatar(avatarUrl);
        sysUserService.updateById(currentUser);

        return Result.success(avatarUrl);
    }
}
