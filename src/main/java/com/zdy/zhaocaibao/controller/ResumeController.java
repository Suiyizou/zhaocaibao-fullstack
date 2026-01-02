package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.IResumeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 简历信息表 前端控制器
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@RestController
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private IResumeService resumeService;

    /**
     * 获取我的简历
     */
    @GetMapping("/my")
    public Result<Resume> getMyResume(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        return Result.success(resumeService.getByUserId(currentUser.getId()));
    }

    /**
     * 保存/更新我的简历
     */
    @PostMapping("/save")
    public Result<?> saveMyResume(@RequestBody Resume resume, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        resume.setUserId(currentUser.getId());
        
        try {
            resumeService.saveOrUpdateResume(resume);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
