package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.common.annotation.Log;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.SysDict;
import com.zdy.zhaocaibao.entity.SysLog;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.service.ISysDictService;
import com.zdy.zhaocaibao.service.ISysLogService;
import com.zdy.zhaocaibao.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private IEnterpriseService enterpriseService;
    @Autowired
    private IJobPostService jobPostService;
    @Autowired
    private ISysLogService sysLogService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysDictService sysDictService;

    // --- 审核与监控 ---

    /**
     * 企业审核列表
     */
    @GetMapping("/audit/enterprise")
    public Result<Page<Enterprise>> getEnterpriseAuditList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                           @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(enterpriseService.getAuditList(pageNum, pageSize));
    }

    /**
     * 资质审核操作
     */
    @Log("审核企业资质")
    @PostMapping("/audit/enterprise-action")
    public Result<?> auditEnterprise(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString()); // 1-通过, 2-驳回
        
        try {
            enterpriseService.auditEnterprise(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 违规职位清理
     */
    @Log("强制下架职位")
    @DeleteMapping("/job/{id}")
    public Result<?> deleteJob(@PathVariable Long id) {
        // 强制下架：将状态改为 0
        jobPostService.updateJobStatus(id, 0, null); // 这里需要调整 Service 逻辑以支持管理员操作
        return Result.success();
    }

    // --- 基础配置与安全 ---

    /**
     * 用户账号管理
     */
    @GetMapping("/users")
    public Result<Page<SysUser>> getUserList(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(required = false) String username,
                                             @RequestParam(required = false) String role) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            queryWrapper.like(SysUser::getUsername, username);
        }
        if (role != null && !role.isEmpty()) {
            queryWrapper.eq(SysUser::getRole, role);
        }
        queryWrapper.orderByDesc(SysUser::getCreateTime);
        return Result.success(sysUserService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    /**
     * 字典管理
     */
    @Log("新增/修改字典")
    @PostMapping("/dict/save")
    public Result<?> saveDict(@RequestBody SysDict sysDict) {
        sysDictService.saveOrUpdate(sysDict);
        return Result.success();
    }

    /**
     * 操作日志查询
     */
    @GetMapping("/logs")
    public Result<Page<SysLog>> getLogs(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) String username) {
        LambdaQueryWrapper<SysLog> queryWrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            queryWrapper.like(SysLog::getUsername, username);
        }
        queryWrapper.orderByDesc(SysLog::getCreateTime);
        return Result.success(sysLogService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    /**
     * 修改用户状态
     */
    @Log("修改用户状态")
    @PutMapping("/users/status")
    public Result<?> updateUserStatus(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer status = Integer.valueOf(params.get("status").toString());
            sysUserService.updateStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
