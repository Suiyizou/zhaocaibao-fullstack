package com.zdy.zhaocaibao.service;

import com.zdy.zhaocaibao.dto.LoginDTO;
import com.zdy.zhaocaibao.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户基础表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 注册用户
     * @param sysUser 用户信息
     * @return 是否成功
     */
    boolean register(SysUser sysUser);

    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return token
     */
    String login(LoginDTO loginDTO);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    SysUser getByUsername(String username);
}
