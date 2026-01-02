package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.dto.JobQueryDTO;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import com.zdy.zhaocaibao.service.IInterviewService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.service.IResumeService;
import com.zdy.zhaocaibao.vo.ApplicationRecordVO;
import com.zdy.zhaocaibao.vo.JobPostVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApplicantController {

    @Autowired
    private IResumeService resumeService;
    @Autowired
    private IJobPostService jobPostService;
    @Autowired
    private IApplicationRecordService applicationRecordService;
    @Autowired
    private IInterviewService interviewService;

    // --- 简历管理 ---

    /**
     * 获取我的简历
     */
    @GetMapping("/resume/my")
    public Result<Resume> getMyResume(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        return Result.success(resumeService.getByUserId(currentUser.getId()));
    }

    /**
     * 保存/更新简历
     */
    @PostMapping("/resume/save")
    public Result<?> saveResume(@RequestBody Resume resume, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        resume.setUserId(currentUser.getId());
        try {
            resumeService.saveOrUpdateResume(resume);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 简历智能解析
     */
    @PostMapping("/resume/parse")
    public Result<Resume> parseResume(@RequestParam String fileUrl) {
        // TODO: 调用解析服务
        return Result.success(null);
    }

    /**
     * 导出简历PDF
     */
    @GetMapping("/resume/export")
    public void exportResume(HttpServletResponse response) {
        // TODO: 导出PDF流
    }

    // --- 职位探索与投递 ---

    /**
     * 职位搜索列表
     */
    @GetMapping("/job/list")
    public Result<Page<JobPostVO>> getJobList(JobQueryDTO queryDTO) {
        return Result.success(jobPostService.searchJobs(queryDTO));
    }

    /**
     * 职位详情查询
     */
    @GetMapping("/job/{id}")
    public Result<JobPostVO> getJobDetail(@PathVariable Long id) {
        return Result.success(jobPostService.getJobDetail(id));
    }

    /**
     * 提交投递申请
     */
    @PostMapping("/apply/submit")
    public Result<?> submitApplication(@RequestBody Map<String, Long> params, HttpServletRequest request) {
        Long jobId = params.get("jobId");
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        try {
            applicationRecordService.submitApplication(currentUser.getId(), jobId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 我的投递进度
     */
    @GetMapping("/apply/my-list")
    public Result<List<ApplicationRecordVO>> getMyApplicationList(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        return Result.success(applicationRecordService.getMyApplications(currentUser.getId()));
    }

    /**
     * 面试确认回执
     */
    @PostMapping("/apply/interview-confirm")
    public Result<?> confirmInterview(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString()); // 1-接受, 2-拒绝
        
        try {
            interviewService.confirmInterview(id, status, currentUser.getId());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
