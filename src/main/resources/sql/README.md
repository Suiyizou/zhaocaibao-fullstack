# 简历 Markdown 编辑功能 - 部署说明

## 1. 数据库更新

请在 MySQL 中执行以下 SQL 语句：

```sql
USE `employer-recruitment`;

-- 添加 Markdown 内容字段
ALTER TABLE `resume`
ADD COLUMN `md_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'Markdown 格式的简历内容'
AFTER `content_json`;

-- 添加 PDF 文件路径字段
ALTER TABLE `resume`
ADD COLUMN `pdf_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '生成的 PDF 简历地址'
AFTER `attachment_url`;
```

## 2. 后端依赖

已在 `pom.xml` 中添加以下依赖：

```xml
<!-- OpenHTMLtoPDF for PDF generation -->
<dependency>
    <groupId>com.openhtmltopdf</groupId>
    <artifactId>openhtmltopdf-core</artifactId>
    <version>1.0.10</version>
</dependency>
<dependency>
    <groupId>com.openhtmltopdf</groupId>
    <artifactId>openhtmltopdf-pdfbox</artifactId>
    <version>1.0.10</version>
</dependency>

<!-- CommonMark for Markdown parsing -->
<dependency>
    <groupId>org.commonmark</groupId>
    <artifactId>commonmark</artifactId>
    <version>0.21.0</version>
</dependency>
```

## 3. 前端依赖

已安装以下 npm 包：

```bash
npm install @vueup/vue-quill --save
npm install marked --save
```

## 4. 目录创建

确保创建以下目录并设置写入权限：

```
项目根目录/static/uploads/resumes/
```

在服务器上执行：

```bash
mkdir -p static/uploads/resumes
chmod 755 static/uploads/resumes
```

## 5. 功能说明

### 求职者端

1. **编辑简历页面**: `/applicant/resume-editor`
   - 左右分栏：左侧编辑，右侧预览
   - 支持编辑模式/预览模式切换
   - 内置 3 个简历模板
   - 支持保存和导出 PDF

2. **访问入口**:
   - 个人中心 -> 业务概览 -> 编辑简历卡片
   - 侧边栏菜单 -> 编辑简历

### 企业端

1. **查看简历**: 在简历处理页面点击"查看简历"
   - 支持显示 Markdown 格式渲染
   - 支持查看 PDF 简历（如果有）

## 6. 接口说明

| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/resume/my | GET | 获取当前用户简历 | 求职者 |
| /api/resume/save | POST | 保存/更新简历 | 求职者 |
| /api/resume/export-pdf | POST | 导出 PDF 简历 | 求职者 |
| /api/resume/{id} | GET | 根据 ID 获取简历 | 企业端 |

## 7. 注意事项

1. 首次使用建议先保存一次简历内容，再点击导出 PDF
2. PDF 文件存储在 `static/uploads/resumes/` 目录
3. 确保 resourceBaseUrl 配置正确，以便访问 PDF 文件
