package com.zdy.zhaocaibao.service;

import com.zdy.zhaocaibao.entity.Resume;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 简历信息表 服务类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
public interface IResumeService extends IService<Resume> {

    /**
     * 根据用户ID获取简历
     * @param userId 用户ID
     * @return 简历信息
     */
    Resume getByUserId(Long userId);

    /**
     * 保存或更新简历
     * @param resume 简历信息
     * @return 是否成功
     */
    boolean saveOrUpdateResume(Resume resume);

    /**
     * 导出 PDF 简历
     * @param userId 用户 ID
     * @return PDF 文件路径
     */
    String exportToPdf(Long userId);
}
