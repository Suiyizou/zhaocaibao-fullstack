package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 投递与流程记录表 前端控制器
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@RestController
@RequestMapping("/applicationRecord")
public class ApplicationRecordController {

    @Autowired
    private IApplicationRecordService applicationRecordService;

    /**
     * 分页查询投递记录
     */
    @GetMapping("/page")
    public Result<Page<ApplicationRecord>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ApplicationRecord> page = new Page<>(pageNum, pageSize);
        return Result.success(applicationRecordService.page(page));
    }

    /**
     * 根据ID查询投递记录
     */
    @GetMapping("/{id}")
    public Result<ApplicationRecord> getById(@PathVariable Long id) {
        return Result.success(applicationRecordService.getById(id));
    }

    /**
     * 新增投递记录
     */
    @PostMapping
    public Result<?> save(@RequestBody ApplicationRecord applicationRecord) {
        return applicationRecordService.save(applicationRecord) ? Result.success() : Result.error("保存失败");
    }

    /**
     * 修改投递记录
     */
    @PutMapping
    public Result<?> update(@RequestBody ApplicationRecord applicationRecord) {
        return applicationRecordService.updateById(applicationRecord) ? Result.success() : Result.error("更新失败");
    }

    /**
     * 删除投递记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return applicationRecordService.removeById(id) ? Result.success() : Result.error("删除失败");
    }

    /**
     * 根据职位ID查询投递记录
     */
    @GetMapping("/by-job/{jobId}")
    public Result<Page<ApplicationRecord>> getByJobId(@PathVariable Long jobId,
                                                      @RequestParam(defaultValue = "1") Integer pageNum,
                                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ApplicationRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ApplicationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApplicationRecord::getJobId, jobId);
        return Result.success(applicationRecordService.page(page, wrapper));
    }

    /**
     * 根据应聘者ID查询投递记录
     */
    @GetMapping("/by-applicant/{applicantId}")
    public Result<Page<ApplicationRecord>> getByApplicantId(@PathVariable Long applicantId,
                                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ApplicationRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ApplicationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApplicationRecord::getApplicantId, applicantId);
        return Result.success(applicationRecordService.page(page, wrapper));
    }
}
