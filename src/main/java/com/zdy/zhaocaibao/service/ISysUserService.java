package com.zdy.zhaocaibao.service;

import com.zdy.zhaocaibao.dto.LoginDTO;
import com.zdy.zhaocaibao.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zdy.zhaocaibao.vo.LoginVO;
import com.zdy.zhaocaibao.vo.UserCenterVO;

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
     * @return 登录结果(token + role)
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    SysUser getByUsername(String username);

    /**
     * 获取个人中心聚合信息
     * @param userId 用户ID
     * @return 聚合VO
     */
    UserCenterVO getUserCenter(Long userId);

    /**
     * 更新个人资料 (聚合更新)
     * @param userCenterVO 包含基础信息和扩展信息的VO
     */
    void updateProfile(UserCenterVO userCenterVO);

    /**
     * 更新用户状态
     * @param id 用户 ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);
}
