package com.zdy.zhaocaibao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zdy.zhaocaibao.entity.Resume;
import com.zdy.zhaocaibao.mapper.ResumeMapper;
import com.zdy.zhaocaibao.service.IResumeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;

/**
 * <p>
 * 简历信息表 服务实现类
 * </p>
 *
 * @author zdy
 * @since 2026-01-02
 */
@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements IResumeService {

    // 中文字体路径（Windows 系统字体）
    private static final String[] CHINESE_FONTS = {
        "C:/Windows/Fonts/simsima.ttc",     // 宋体
        "C:/Windows/Fonts/simhei.ttf",      // 黑体
        "C:/Windows/Fonts/msyh.ttc",        // 微软雅黑
        "C:/Windows/Fonts/simkai.ttf",      // 楷体
        "C:/Windows/Fonts/simfang.ttf",     // 仿宋
        "C:/Windows/Fonts/simyou.ttf"       // 幼圆
    };

    @Override
    public Resume getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<Resume>().eq(Resume::getUserId, userId));
    }

    @Override
    public boolean saveOrUpdateResume(Resume resume) {
        if (resume.getUserId() == null) {
            throw new RuntimeException("用户 ID 不能为空");
        }

        // 检查该用户是否已有简历
        Resume existResume = getByUserId(resume.getUserId());
        if (existResume != null) {
            resume.setId(existResume.getId());
        }

        resume.setUpdateTime(LocalDateTime.now());
        boolean result = saveOrUpdate(resume);

        // 保存成功后，如果有 mdContent，则自动生成 PDF
        if (result && resume.getMdContent() != null && !resume.getMdContent().isEmpty()) {
            try {
                exportToPdf(resume.getUserId());
            } catch (Exception e) {
                // PDF 生成失败不影响主流程，只记录日志
                System.err.println("PDF 生成失败：" + e.getMessage());
            }
        }

        return result;
    }

    @Override
    public String exportToPdf(Long userId) {
        // 获取用户简历
        Resume resume = getByUserId(userId);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }

        try {
            // 生成 HTML 内容
            String htmlContent = generateHtmlFromMd(resume);

            // 生成 PDF 文件路径（固定文件名，不带时间戳）
            String pdfFileName = "resume_" + userId + ".pdf";
            String pdfDir = System.getProperty("user.dir") + "/static/uploads/resumes/";
            String pdfPath = "/static/uploads/resumes/" + pdfFileName;

            // 确保目录存在
            File dir = new File(pdfDir);
            if (!dir.exists() && !dir.mkdirs()) {
                throw new RuntimeException("创建目录失败：" + pdfDir);
            }

            File pdfFile = new File(pdfDir + pdfFileName);

            // 如果 PDF 已存在，先删除旧文件（确保内容最新）
            if (pdfFile.exists()) {
                pdfFile.delete();
            }

            // 使用 OpenHTMLtoPDF 生成 PDF
            try (OutputStream os = new FileOutputStream(pdfFile)) {
                PdfRendererBuilder builder = new PdfRendererBuilder();
                builder.withHtmlContent(htmlContent, null);

                // 配置中文字体
                configureChineseFonts(builder);

                builder.toStream(os);
                builder.run();
            }

            // 更新简历的 pdfUrl
            resume.setPdfUrl(pdfPath);
            updateById(resume);

            return pdfPath;
        } catch (Exception e) {
            throw new RuntimeException("导出 PDF 失败：" + e.getMessage(), e);
        }
    }

    /**
     * 配置中文字体
     */
    private void configureChineseFonts(PdfRendererBuilder builder) {
        // 加载系统中的中文字体，使用正确的字体族名称映射
        for (String fontPath : CHINESE_FONTS) {
            File fontFile = new File(fontPath);
            if (fontFile.exists()) {
                // 使用字体文件路径作为字体族名，确保 CSS 中引用的字体能找到
                String fontFamilyName = getFontFamilyName(fontPath);
                builder.useFont(fontFile, fontFamilyName);
            }
        }
    }

    /**
     * 从字体文件路径获取字体族名称
     */
    private String getFontFamilyName(String fontPath) {
        if (fontPath.contains("simsima.ttc") || fontPath.contains("SimSun")) {
            return "SimSun";
        } else if (fontPath.contains("simhei.ttf") || fontPath.contains("SimHei")) {
            return "SimHei";
        } else if (fontPath.contains("msyh.ttc") || fontPath.contains("Microsoft YaHei")) {
            return "Microsoft YaHei";
        } else if (fontPath.contains("simkai.ttf") || fontPath.contains("KaiTi")) {
            return "KaiTi";
        } else if (fontPath.contains("simfang.ttf") || fontPath.contains("FangSong")) {
            return "FangSong";
        } else if (fontPath.contains("simyou.ttf") || fontPath.contains("YouYuan")) {
            return "YouYuan";
        }
        return fontPath.substring(fontPath.lastIndexOf('/') + 1);
    }

    /**
     * 从 Markdown 生成 HTML
     */
    private String generateHtmlFromMd(Resume resume) {
        String mdContent = resume.getMdContent() != null ? resume.getMdContent() : "";

        // 使用 CommonMark 解析 Markdown
        Parser parser = Parser.builder().build();
        Node document = parser.parse(mdContent);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        String htmlBody = renderer.render(document);

        // 包裹在 HTML 模板中 - 使用 XHTML 格式（自闭合标签）
        return "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "<meta charset='UTF-8' />" +
            "<style>" +
            "@font-face { font-family: 'SimSun'; src: local('SimSun'), local('simsima'); }" +
            "@font-face { font-family: 'SimHei'; src: local('SimHei'), local('simhei'); }" +
            "@font-face { font-family: 'Microsoft YaHei'; src: local('Microsoft YaHei'), local('msyh'); }" +
            "@font-face { font-family: 'KaiTi'; src: local('KaiTi'), local('simkai'); }" +
            "@font-face { font-family: 'FangSong'; src: local('FangSong'), local('simfang'); }" +
            "@page { size: A4; margin: 2cm; }" +
            "body { font-family: 'Microsoft YaHei', 'SimSun', 'SimHei', sans-serif; line-height: 1.6; color: #333; }" +
            "h1 { color: #1677FF; border-bottom: 2px solid #1677FF; padding-bottom: 10px; font-size: 24px; margin-top: 0; font-family: 'Microsoft YaHei', 'SimSun'; }" +
            "h2 { color: #4096FF; margin-top: 24px; margin-bottom: 15px; font-size: 18px; page-break-after: avoid; font-family: 'Microsoft YaHei', 'SimSun'; }" +
            "h3 { color: #52C41A; font-size: 16px; margin-top: 16px; margin-bottom: 8px; page-break-after: avoid; font-family: 'Microsoft YaHei', 'SimSun'; }" +
            "strong { color: #666; font-weight: 600; }" +
            "p { margin: 8px 0; }" +
            "ul, ol { margin: 10px 0; padding-left: 20px; }" +
            "li { margin: 5px 0; }" +
            "hr { border: none; border-top: 1px solid #eee; margin: 20px 0; }" +
            "table { border-collapse: collapse; width: 100%; margin: 15px 0; page-break-inside: avoid; }" +
            "th, td { border: 1px solid #e5e6eb; padding: 10px 12px; text-align: left; font-family: 'Microsoft YaHei', 'SimSun'; }" +
            "th { background: #f5f5f5; font-weight: 600; }" +
            "</style>" +
            "</head>" +
            "<body>" +
            "<h1>" + escapeHtml(resume.getRealName() != null ? resume.getRealName() : "个人简历") + "</h1>" +
            htmlBody +
            "</body>" +
            "</html>";
    }

    /**
     * HTML 转义
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }
}
