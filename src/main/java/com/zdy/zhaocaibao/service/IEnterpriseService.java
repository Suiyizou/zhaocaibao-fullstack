package com.zdy.zhaocaibao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zdy.zhaocaibao.entity.Enterprise;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 企业信息表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface IEnterpriseService extends IService<Enterprise> {

    /**
     * 根据用户ID获取企业信息
     * @param userId 用户ID
     * @return 企业信息
     */
    Enterprise getByUserId(Long userId);

    /**
     * 保存或更新企业信息
     * @param enterprise 企业信息
     * @return 是否成功
     */
    boolean saveOrUpdateEnterprise(Enterprise enterprise);

    /**
     * 分页查询待审核企业
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 待审核企业列表
     */
    Page<Enterprise> getAuditList(Integer pageNum, Integer pageSize);

    /**
     * 审核企业
     * @param id 企业ID
     * @param status 状态: 1-通过, 2-驳回
     * @return 是否成功
     */
    boolean auditEnterprise(Long id, Integer status);
}
