package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zdy.zhaocaibao.dto.LoginDTO;
import com.zdy.zhaocaibao.entity.ApplicationRecord;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.entity.JobPost;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.mapper.SysUserMapper;
import com.zdy.zhaocaibao.service.IApplicationRecordService;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.zdy.zhaocaibao.service.IJobPostService;
import com.zdy.zhaocaibao.service.IResumeService;
import com.zdy.zhaocaibao.service.ISysUserService;
import com.zdy.zhaocaibao.utils.JwtUtils;
import com.zdy.zhaocaibao.vo.LoginVO;
import com.zdy.zhaocaibao.vo.UserCenterVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Autowired
    private IEnterpriseService enterpriseService;
    @Autowired
    private IResumeService resumeService;
    @Autowired
    private IApplicationRecordService applicationRecordService;
    @Autowired
    private IJobPostService jobPostService;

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
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 校验参数
        if (!StringUtils.hasText(loginDTO.getUsername()) || !StringUtils.hasText(loginDTO.getPassword())) {
            throw new RuntimeException("用户名或密码不能为空");
        }

        // 2. 查询用户
        SysUser user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 4. 校验状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 5. 生成Token
        String token = JwtUtils.generateToken(user.getId());
        
        // 6. 返回 Token 和 Role
        return new LoginVO(token, user.getRole());
    }

    @Override
    public SysUser getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
    }

    @Override
    public UserCenterVO getUserCenter(Long userId) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        UserCenterVO vo = new UserCenterVO();
        BeanUtils.copyProperties(user, vo);

        if ("APPLICANT".equals(user.getRole())) {
            Resume resume = resumeService.getByUserId(userId);
            if (resume != null) {
                vo.setRealName(resume.getRealName());
                vo.setPhone(resume.getPhone());
                vo.setEduLevel(resume.getEduLevel());
            }
            // 统计已投递数量
            long count = applicationRecordService.count(new LambdaQueryWrapper<ApplicationRecord>()
                    .eq(ApplicationRecord::getApplicantId, userId));
            vo.setAppliedCount(count);

        } else if ("ENTERPRISE".equals(user.getRole())) {
            Enterprise enterprise = enterpriseService.getByUserId(userId);
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
                vo.setIndustry(enterprise.getIndustry());
                vo.setAuditStatus(enterprise.getAuditStatus());
                // 统计在招职位数
                long activeJobs = jobPostService.count(new LambdaQueryWrapper<JobPost>()
                        .eq(JobPost::getEnterpriseId, enterprise.getId())
                        .eq(JobPost::getStatus, 1));
                vo.setActiveJobsCount((int) activeJobs);
                // 统计待处理简历数 (状态为 1-已投递或 2-初筛通过)
                long pendingResumes = applicationRecordService.count(new LambdaQueryWrapper<ApplicationRecord>()
                        .eq(ApplicationRecord::getEnterpriseId, enterprise.getId())
                        .in(ApplicationRecord::getStatus, 1, 2));
                vo.setPendingResumeCount((int) pendingResumes);
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UserCenterVO userCenterVO) {
        Long userId = userCenterVO.getId();
        SysUser existUser = getById(userId);
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 1. 更新主表 (sys_user)
        SysUser sysUserUpdate = new SysUser();
        sysUserUpdate.setId(userId);
        if (StringUtils.hasText(userCenterVO.getNickname())) {
            sysUserUpdate.setNickname(userCenterVO.getNickname());
        }
        if (StringUtils.hasText(userCenterVO.getAvatar())) {
            sysUserUpdate.setAvatar(userCenterVO.getAvatar());
        }
        if (StringUtils.hasText(userCenterVO.getEmail())) {
            sysUserUpdate.setEmail(userCenterVO.getEmail());
        }
        updateById(sysUserUpdate);

        // 2. 分角色更新子表
        if ("APPLICANT".equals(existUser.getRole())) {
            // 更新 resume 表
            Resume resume = resumeService.getByUserId(userId);
            if (resume == null) {
                resume = new Resume();
                resume.setUserId(userId);
            }
            
            boolean needUpdate = false;
            if (StringUtils.hasText(userCenterVO.getRealName())) {
                resume.setRealName(userCenterVO.getRealName());
                needUpdate = true;
            }
            if (StringUtils.hasText(userCenterVO.getPhone())) {
                resume.setPhone(userCenterVO.getPhone());
                needUpdate = true;
            }
            if (StringUtils.hasText(userCenterVO.getEduLevel())) {
                resume.setEduLevel(userCenterVO.getEduLevel());
                needUpdate = true;
            }
            
            if (needUpdate) {
                resumeService.saveOrUpdateResume(resume);
            }

        } else if ("ENTERPRISE".equals(existUser.getRole())) {
            // 更新 enterprise 表
            Enterprise enterprise = enterpriseService.getByUserId(userId);
            if (enterprise == null) {
                enterprise = new Enterprise();
                enterprise.setUserId(userId);
            }
            
            boolean needUpdate = false;
            if (StringUtils.hasText(userCenterVO.getEnterpriseName())) {
                enterprise.setName(userCenterVO.getEnterpriseName());
                needUpdate = true;
            }
            if (StringUtils.hasText(userCenterVO.getIndustry())) {
                enterprise.setIndustry(userCenterVO.getIndustry());
                needUpdate = true;
            }
            
            if (needUpdate) {
                enterpriseService.saveOrUpdateEnterprise(enterprise);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        SysUser user = getById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            throw new RuntimeException("不能修改管理员状态");
        }
        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getId, id)
                    .set(SysUser::getStatus, status);
        update(updateWrapper);
    }
}
