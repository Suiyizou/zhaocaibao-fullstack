package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.zdy.zhaocaibao.mapper.EnterpriseMapper;
import com.zdy.zhaocaibao.service.IEnterpriseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 企业信息表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class EnterpriseServiceImpl extends ServiceImpl<EnterpriseMapper, Enterprise> implements IEnterpriseService {

    @Override
    public Enterprise getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
    }

    @Override
    public boolean saveOrUpdateEnterprise(Enterprise enterprise) {
        if (enterprise.getUserId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        // 检查该用户是否已有企业信息
        Enterprise existEnterprise = getByUserId(enterprise.getUserId());
        if (existEnterprise != null) {
            enterprise.setId(existEnterprise.getId());
            // 如果修改了关键信息（企业名称、行业），重置审核状态为待审核
            boolean nameChanged = !existEnterprise.getName().equals(enterprise.getName());
            boolean industryChanged = !existEnterprise.getIndustry().equals(enterprise.getIndustry());
            if (nameChanged || industryChanged) {
                enterprise.setAuditStatus(0);
            } else {
                // 保持原有审核状态
                enterprise.setAuditStatus(existEnterprise.getAuditStatus());
            }
        } else {
            // 新增企业默认待审核
            enterprise.setAuditStatus(0);
        }

        return saveOrUpdate(enterprise);
    }

    @Override
    public Page<Enterprise> getAuditList(Integer pageNum, Integer pageSize) {
        // 修改为查询所有企业，按创建时间倒序
        return page(new Page<>(pageNum, pageSize), new LambdaQueryWrapper<Enterprise>()
                .orderByDesc(Enterprise::getCreateTime));
    }

    @Override
    public boolean auditEnterprise(Long id, Integer status) {
        Enterprise enterprise = getById(id);
        if (enterprise == null) {
            throw new RuntimeException("企业不存在");
        }
        enterprise.setAuditStatus(status);
        return updateById(enterprise);
    }
}
