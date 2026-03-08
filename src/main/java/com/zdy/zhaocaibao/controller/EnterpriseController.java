package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.common.annotation.Log;
import com.zdy.zhaocaibao.entity.*;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IInterviewService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.service.ISysMessageService;
import com.zdy.zhaocaibao.common.ApplicationStatus;
import com.zdy.zhaocaibao.vo.ApplicationRecordVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EnterpriseController {

    @Autowired
    private IEnterpriseService enterpriseService;
    @Autowired
    private IJobPostService jobPostService;
    @Autowired
    private IApplicationRecordService applicationRecordService;
    @Autowired
    private IInterviewService interviewService;
    @Autowired
    private ISysMessageService messageService;

    /**
     * 获取企业发布的职位列表（用于筛选）
     */
    @GetMapping("/enterprise/my-jobs")
    public Result<List<JobPost>> getMyJobs(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Enterprise enterprise = enterpriseService.getByUserId(currentUser.getId());
        if (enterprise == null) {
            return Result.success(List.of());
        }
        return Result.success(jobPostService.list(new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getEnterpriseId, enterprise.getId())));
    }

    // --- 企业与职位管理 ---

    /**
     * 获取我的企业信息
     */
    @GetMapping("/enterprise/my")
    public Result<Enterprise> getMyEnterprise(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        return Result.success(enterpriseService.getByUserId(currentUser.getId()));
    }

    /**
     * 更新企业资料
     */
    @Log("更新企业资料")
    @PostMapping("/enterprise/update")
    public Result<?> updateEnterprise(@RequestBody Enterprise enterprise, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        enterprise.setUserId(currentUser.getId());
        try {
            enterpriseService.saveOrUpdateEnterprise(enterprise);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发布新职位
     */
    @Log("发布职位")
    @PostMapping("/job/create")
    public Result<Long> createJob(@RequestBody JobPost jobPost, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        try {
            Long jobId = jobPostService.createJob(jobPost, currentUser.getId());
            return Result.success(jobId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 职位上下架
     */
    @Log("修改职位状态")
    @PutMapping("/job/status")
    public Result<?> updateJobStatus(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        try {
            jobPostService.updateJobStatus(id, status, currentUser.getId());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 我发布的职位
     */
    @GetMapping("/job/my-posted")
    public Result<List<JobPost>> getMyPostedJobs(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        try {
            return Result.success(jobPostService.getMyPostedJobs(currentUser.getId()));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // --- 招聘流程控制 ---

    /**
     * 获取收到的简历
     */
    @GetMapping("/enterprise/app-list")
    public Result<Page<ApplicationRecordVO>> getReceivedApplications(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        try {
            return Result.success(applicationRecordService.getReceivedApplications(currentUser.getId(), jobId, status, pageNum, pageSize));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改投递状态
     */
    @Log("修改投递状态")
    @PostMapping("/enterprise/app-status")
    public Result<?> updateApplicationStatus(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        try {
            applicationRecordService.updateStatus(id, status, currentUser.getId());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发起面试邀请
     */
    @Log("发起面试邀请")
    @PostMapping("/enterprise/interview")
    public Result<?> inviteInterview(@RequestBody Interview interview, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        try {
            interviewService.inviteInterview(interview, currentUser.getId());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 提交面试评价
     */
    @Log("提交面试评价")
    @PostMapping("/enterprise/interview-feedback")
    public Result<?> submitInterviewFeedback(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Long appRecordId = Long.valueOf(params.get("appRecordId").toString());
        String feedback = params.get("feedback").toString();
        Integer status = Integer.valueOf(params.get("status").toString()); // 3-通过, 4-不合适
        
        try {
            interviewService.submitFeedback(appRecordId, feedback, status, currentUser.getId());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发送录用offer
     */
    @Log("发送录用offer")
    @PostMapping("/enterprise/offer-apply")
    public Result<?> sendOffer(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Long appRecordId = Long.valueOf(params.get("appRecordId").toString());
        String offerDetails = params.containsKey("offerDetails") ? params.get("offerDetails").toString() : "";

        try {
            // 1. 更新状态为已发offer
            applicationRecordService.updateStatus(appRecordId, ApplicationStatus.OFFERED, currentUser.getId());

            // 2. 发送详细的offer通知
            // 获取投递记录和职位信息
            ApplicationRecord record = applicationRecordService.getById(appRecordId);
            if (record != null) {
                JobPost job = jobPostService.getById(record.getJobId());
                if (job != null) {
                    String details = offerDetails.isEmpty() ?
                        "恭喜您通过面试！企业已向您发出录用offer，请及时查看并确认。" :
                        offerDetails;
                    messageService.sendOfferNotification(
                        record.getApplicantId(),
                        job.getTitle(),
                        details
                    );
                }
            }

            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // --- 数据统计 ---

    /**
     * 招聘漏斗统计
     */
    @GetMapping("/stats/funnel")
    public Result<Object> getFunnelStats() {
        // TODO: 统计漏斗数据
        return Result.success(null);
    }

    /**
     * 每日投递趋势
     */
    @GetMapping("/stats/trend")
    public Result<Object> getTrendStats() {
        // TODO: 统计趋势数据
        return Result.success(null);
    }
}
