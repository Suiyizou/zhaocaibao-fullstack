package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.mapper.SysUserMapper;
import com.zdy.zhaocaibao.service.ISysUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * <p>
 * 用户基础表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public boolean register(SysUser sysUser) {
        // 1. 校验参数
        if (!StringUtils.hasText(sysUser.getUsername())) {
            throw new RuntimeException("用户名不能为空");
        }
        if (!StringUtils.hasText(sysUser.getPassword())) {
            throw new RuntimeException("密码不能为空");
        }

        // 2. 检查用户名是否存在
        SysUser existUser = getByUsername(sysUser.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 3. 密码加密 (使用 BCrypt)
        String encodedPassword = passwordEncoder.encode(sysUser.getPassword());
        sysUser.setPassword(encodedPassword);

        // 4. 设置默认值
        if (sysUser.getNickname() == null) {
            sysUser.setNickname("用户" + System.currentTimeMillis());
        }

        return save(sysUser);
    }

    @Override
    public SysUser getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
    }
}
