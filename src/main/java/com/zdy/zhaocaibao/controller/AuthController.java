package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.dto.LoginDTO;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IResumeService;
import com.zdy.zhaocaibao.service.ISysUserService;
import com.zdy.zhaocaibao.vo.LoginVO;
import com.zdy.zhaocaibao.vo.UserCenterVO;
import com.zdy.zhaocaibao.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IEnterpriseService enterpriseService;
    @Autowired
    private IResumeService resumeService;

    /**
     * 用户登录
     */
    @PostMapping("/auth/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = sysUserService.login(loginDTO);
        return Result.success(loginVO);
    }

    /**
     * 用户注册
     */
    @PostMapping("/auth/register")
    public Result<?> register(@RequestBody SysUser sysUser) {
        sysUserService.register(sysUser);
        return Result.success();
    }

    /**
     * 用户登出
     */
    @PostMapping("/user/logout")
    public Result<?> logout() {
        // 由于是JWT无状态认证，后端其实不需要做特殊处理
        // 前端直接清除本地Token即可
        return Result.success();
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user/info")
    public Result<UserInfoVO> getUserInfo(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(currentUser, userInfoVO);
        userInfoVO.setPassword(null); // 隐藏密码

        // 根据角色补充额外信息
        if ("ENTERPRISE".equals(currentUser.getRole())) {
            Enterprise enterprise = enterpriseService.getByUserId(currentUser.getId());
            if (enterprise != null) {
                userInfoVO.setEnterpriseName(enterprise.getName());
                userInfoVO.setEnterpriseAuditStatus(enterprise.getAuditStatus());
            }
        } else if ("APPLICANT".equals(currentUser.getRole())) {
            Resume resume = resumeService.getByUserId(currentUser.getId());
            if (resume != null) {
                userInfoVO.setRealName(resume.getRealName());
                userInfoVO.setEduLevel(resume.getEduLevel());
                userInfoVO.setExperienceYear(resume.getExperienceYear());
                userInfoVO.setResumeAttachmentUrl(resume.getAttachmentUrl());
            }
        }

        return Result.success(userInfoVO);
    }

    /**
     * 获取个人中心聚合信息
     */
    @GetMapping("/user/center")
    public Result<UserCenterVO> getUserCenter(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        return Result.success(sysUserService.getUserCenter(currentUser.getId()));
    }

    /**
     * 更新个人基础资料
     */
    @PutMapping("/user/profile")
    public Result<?> updateProfile(@RequestBody UserCenterVO userCenterVO, HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        userCenterVO.setId(currentUser.getId()); // 强制绑定当前用户ID
        try {
            sysUserService.updateProfile(userCenterVO);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取菜单列表 (动态路由)
     */
    @PostMapping("/user/menu")
    public Result<List<Map<String, Object>>> getMenuList(HttpServletRequest request) {
        SysUser currentUser = (SysUser) request.getAttribute("currentUser");
        String role = currentUser.getRole();
        
        List<Map<String, Object>> menuList = new ArrayList<>();

        // 根据角色构建菜单
        if ("ADMIN".equals(role)) {
            menuList.add(createMenu("dashboard", "仪表盘", "dashboard", "icon-dashboard", "/dashboard/workplace"));
            menuList.add(createMenu("audit", "审核管理", "audit", "icon-check-circle", "/admin/audit"));
            menuList.add(createMenu("user", "用户管理", "user", "icon-user", "/admin/users"));
            menuList.add(createMenu("log", "系统日志", "log", "icon-file", "/admin/logs"));
        } else if ("ENTERPRISE".equals(role)) {
            menuList.add(createMenu("dashboard", "工作台", "dashboard", "icon-dashboard", "/dashboard/workplace"));
            menuList.add(createMenu("enterprise", "企业信息", "enterprise", "icon-settings", "/enterprise/profile"));
            menuList.add(createMenu("job", "职位管理", "job", "icon-apps", "/enterprise/job-manage"));
            menuList.add(createMenu("resume", "简历处理", "resume", "icon-user-group", "/enterprise/resume-process"));
        } else if ("APPLICANT".equals(role)) {
            menuList.add(createMenu("job", "职位大厅", "job", "icon-apps", "/applicant/jobs"));
            menuList.add(createMenu("resume", "编辑简历", "resume", "icon-file", "/applicant/resume-editor"));
            menuList.add(createMenu("application", "投递记录", "application", "icon-list", "/applicant/applications"));
        }

        return Result.success(menuList);
    }

    /**
     * 获取用户基本信息（用于聊天）
     */
    @GetMapping("/user/basic/{userId}")
    public Result<Map<String, Object>> getUserBasicInfo(@PathVariable Long userId) {
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("nickname", user.getNickname());
        info.put("avatar", user.getAvatar());
        info.put("role", user.getRole());

        return Result.success(info);
    }

    private Map<String, Object> createMenu(String name, String title, String path, String icon, String component) {
        Map<String, Object> menu = new HashMap<>();
        menu.put("name", name);
        menu.put("path", path);
        menu.put("component", component);
        
        Map<String, Object> meta = new HashMap<>();
        meta.put("locale", title); // 这里简单用title代替locale key，实际Arco需要对应i18n key
        meta.put("icon", icon);
        meta.put("requiresAuth", true);
        meta.put("order", 0);
        
        menu.put("meta", meta);
        return menu;
    }
}
