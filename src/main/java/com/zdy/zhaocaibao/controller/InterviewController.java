package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.entity.Interview;
import com.zdy.zhaocaibao.service.IInterviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 面试安排表 前端控制器
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@RestController
@RequestMapping("/interview")
public class InterviewController {

    @Autowired
    private IInterviewService interviewService;

    /**
     * 分页查询面试记录
     */
    @GetMapping("/page")
    public Result<Page<Interview>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Interview> page = new Page<>(pageNum, pageSize);
        return Result.success(interviewService.page(page));
    }

    /**
     * 根据ID查询面试记录
     */
    @GetMapping("/{id}")
    public Result<Interview> getById(@PathVariable Long id) {
        return Result.success(interviewService.getById(id));
    }

    /**
     * 新增面试记录
     */
    @PostMapping
    public Result<?> save(@RequestBody Interview interview) {
        return interviewService.save(interview) ? Result.success() : Result.error("保存失败");
    }

    /**
     * 修改面试记录
     */
    @PutMapping
    public Result<?> update(@RequestBody Interview interview) {
        return interviewService.updateById(interview) ? Result.success() : Result.error("更新失败");
    }

    /**
     * 删除面试记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return interviewService.removeById(id) ? Result.success() : Result.error("删除失败");
    }

    /**
     * 根据投递记录ID查询面试记录
     */
    @GetMapping("/by-app-record/{appRecordId}")
    public Result<Page<Interview>> getByAppRecordId(@PathVariable Long appRecordId,
                                                    @RequestParam(defaultValue = "1") Integer pageNum,
                                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Interview> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Interview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Interview::getAppRecordId, appRecordId);
        return Result.success(interviewService.page(page, wrapper));
    }

    /**
     * 根据状态查询面试记录
     */
    @GetMapping("/by-status/{status}")
    public Result<Page<Interview>> getByStatus(@PathVariable Integer status,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Interview> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Interview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Interview::getStatus, status);
        return Result.success(interviewService.page(page, wrapper));
    }
}
