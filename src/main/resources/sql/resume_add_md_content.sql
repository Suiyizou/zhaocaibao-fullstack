-- 添加 Markdown 内容字段到 resume 表
ALTER TABLE `resume` ADD COLUMN `md_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'Markdown 格式的简历内容' AFTER `content_json`;

-- 添加 PDF 文件路径字段
ALTER TABLE `resume` ADD COLUMN `pdf_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '生成的 PDF 简历地址' AFTER `attachment_url`;
