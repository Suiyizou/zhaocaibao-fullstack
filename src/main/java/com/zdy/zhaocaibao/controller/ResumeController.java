package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.IResumeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 简历信息表 前端控制器（企业端查看和导出 PDF）
 * </p>
 */
@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private IResumeService resumeService;

    /**
     * 根据 ID 获取简历（用于企业端查看）
     */
    @GetMapping("/{id}")
    public Result<Resume> getResumeById(@PathVariable Long id) {
        return Result.success(resumeService.getById(id));
    }

    /**
     * 导出 PDF 简历（求职者导出自己的简历）
     */
    @PostMapping("/export-pdf")
    public Result<Map<String, String>> exportPdf(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        try {
            String pdfUrl = resumeService.exportToPdf(currentUser.getId());
            Map<String, String> result = new HashMap<>();
            result.put("pdfUrl", pdfUrl);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("导出 PDF 失败：" + e.getMessage());
        }
    }

    /**
     * 根据用户 ID 获取 PDF 简历（企业端查看求职者简历）
     * 通过求职者的 userId 直接获取其 PDF 简历
     */
    @PostMapping("/pdf-by-user-id")
    public Result<Map<String, String>> getPdfByUserId(@RequestParam Long userId) {
        try {
            // 获取该用户的简历
            Resume resume = resumeService.getByUserId(userId);
            if (resume == null) {
                return Result.error("该用户还没有创建简历");
            }

            // 优先返回已有的 PDF 附件
            if (resume.getPdfUrl() != null && !resume.getPdfUrl().isEmpty()) {
                Map<String, String> result = new HashMap<>();
                result.put("pdfUrl", resume.getPdfUrl());
                return Result.success(result);
            }

            // 如果没有 PDF，则根据 mdContent 生成
            if (resume.getMdContent() != null && !resume.getMdContent().isEmpty()) {
                String pdfUrl = resumeService.exportToPdf(userId);
                Map<String, String> result = new HashMap<>();
                result.put("pdfUrl", pdfUrl);
                return Result.success(result);
            }

            return Result.error("该用户还没有填写简历内容");
        } catch (Exception e) {
            return Result.error("获取 PDF 失败：" + e.getMessage());
        }
    }

    /**
     * 根据简历 ID 导出 PDF（兼容旧接口，逐步废弃）
     */
    @PostMapping("/export-pdf-by-id")
    public Result<Map<String, String>> exportPdfById(@RequestParam Long resumeId) {
        try {
            // 先获取简历
            Resume resume = resumeService.getById(resumeId);
            if (resume == null) {
                return Result.error("简历不存在");
            }

            // 优先返回已有的 PDF 附件
            if (resume.getPdfUrl() != null && !resume.getPdfUrl().isEmpty()) {
                Map<String, String> result = new HashMap<>();
                result.put("pdfUrl", resume.getPdfUrl());
                return Result.success(result);
            }

            // 如果没有 PDF，则根据 mdContent 生成
            if (resume.getUserId() != null) {
                String pdfUrl = resumeService.exportToPdf(resume.getUserId());
                Map<String, String> result = new HashMap<>();
                result.put("pdfUrl", pdfUrl);
                return Result.success(result);
            }

            return Result.error("无法生成 PDF 简历");
        } catch (Exception e) {
            return Result.error("导出 PDF 失败：" + e.getMessage());
        }
    }
}
