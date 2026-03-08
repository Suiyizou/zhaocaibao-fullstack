package com.zdy.zhaocaibao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.dto.LoginDTO;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.ISysUserService;
import com.zdy.zhaocaibao.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * 用户基础表 前端控制器
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@RestController
@RequestMapping("/sysUser")
public class SysUserController {

    @Autowired
    private ISysUserService sysUserService;

    /**
     * 注册用户
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser sysUser) {
        try {
            sysUserService.register(sysUser);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        try {
            LoginVO loginVO = sysUserService.login(loginDTO);
            return Result.success(loginVO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增用户 (管理员用)
     */
    @PostMapping
    public Result<?> save(@RequestBody SysUser sysUser) {
        try {
            sysUserService.register(sysUser);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改用户
     */
    @PutMapping
    public Result<?> update(@RequestBody SysUser sysUser) {
        sysUserService.updateById(sysUser);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.getById(id));
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<Page<SysUser>> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String username) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            queryWrapper.like(SysUser::getUsername, username);
        }
        queryWrapper.orderByDesc(SysUser::getCreateTime);
        return Result.success(sysUserService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}
