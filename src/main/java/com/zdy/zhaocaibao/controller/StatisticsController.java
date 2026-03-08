package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
public class StatisticsController {

    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IJobPostService jobPostService;
    @Autowired
    private IApplicationRecordService applicationRecordService;
    @Autowired
    private IEnterpriseService enterpriseService;

    /**
     * 管理员-平台概览数据
     */
    @GetMapping("/admin/dashboard")
    public Result<Map<String, Object>> getAdminDashboard() {
        Map<String, Object> data = new HashMap<>();

        // 1. 总用户数
        data.put("userCount", sysUserService.count());

        // 2. 企业总数
        data.put("enterpriseCount", enterpriseService.count());

        // 3. 招聘职位数
        data.put("jobCount", jobPostService.count());

        // 4. 累计投递数
        data.put("applyCount", applicationRecordService.count());

        // 5. 近 7 天投递趋势
        LocalDate today = LocalDate.now();
        List<String> dates = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            // 前端期望格式：M/DD
            dates.add((date.getMonthValue()) + "/" + date.getDayOfMonth());
        }
        Map<String, Object> trend = new HashMap<>();
        trend.put("dates", dates);
        trend.put("values", new ArrayList<>());
        data.put("trend", trend);

        return Result.success(data);
    }

    /**
     * 企业-招聘漏斗统计
     */
    @GetMapping("/enterprise/funnel")
    public Result<Map<String, Object>> getEnterpriseFunnel(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Enterprise enterprise = enterpriseService.getByUserId(currentUser.getId());
        if (enterprise == null) {
            return Result.success(new HashMap<>());
        }

        // 查询该企业所有投递记录
        List<ApplicationRecord> records = applicationRecordService.list(new LambdaQueryWrapper<ApplicationRecord>()
                .eq(ApplicationRecord::getEnterpriseId, enterprise.getId()));

        Map<String, Object> result = new HashMap<>();

        // 今日收到简历数
        LocalDate today = LocalDate.now();
        long todayCount = records.stream()
                .filter(r -> r.getApplyTime().toLocalDate().equals(today))
                .count();
        result.put("todayResumeCount", todayCount);

        // 待处理面试数 (状态为 3-待面试、4-面试中)
        long pendingInterview = records.stream()
                .filter(r -> r.getStatus() == 3 || r.getStatus() == 4)
                .count();
        result.put("pendingInterviewCount", pendingInterview);

        // 已录用人数 (状态为 6-已录用)
        long hired = records.stream()
                .filter(r -> r.getStatus() == 6)
                .count();
        result.put("hiredCount", hired);

        // 漏斗数据
        Map<String, Long> funnel = new HashMap<>();
        // 投递总数
        funnel.put("applied", (long) records.size());
        // 初筛通过 (状态 >= 2)
        funnel.put("passed", records.stream().filter(r -> r.getStatus() >= 2).count());
        // 面试中 (状态 3, 4, 5)
        funnel.put("interviewing", records.stream().filter(r -> r.getStatus() >= 3 && r.getStatus() <= 5).count());
        // 拟录用/录用 (状态 >= 6)
        funnel.put("hired", records.stream().filter(r -> r.getStatus() >= 6).count());

        result.put("funnel", funnel);

        return Result.success(result);
    }

    /**
     * 企业-每日投递趋势 (近7天)
     */
    @GetMapping("/enterprise/trend")
    public Result<Map<String, Object>> getEnterpriseTrend(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        Enterprise enterprise = enterpriseService.getByUserId(currentUser.getId());
        if (enterprise == null) {
            return Result.success(new HashMap<>());
        }

        // 获取近7天日期
        List<String> dates = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            dates.add(today.minusDays(i).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }

        // 查询近7天数据
        // 这里为了简单，直接查出所有记录在内存中分组，数据量大时建议用 SQL GROUP BY
        List<ApplicationRecord> records = applicationRecordService.list(new LambdaQueryWrapper<ApplicationRecord>()
                .eq(ApplicationRecord::getEnterpriseId, enterprise.getId())
                .ge(ApplicationRecord::getApplyTime, today.minusDays(6).atStartOfDay()));

        Map<String, Long> countMap = records.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getApplyTime().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ));

        List<Long> values = new ArrayList<>();
        for (String date : dates) {
            values.add(countMap.getOrDefault(date, 0L));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("values", values);

        return Result.success(result);
    }
}
