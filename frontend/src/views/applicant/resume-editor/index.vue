<template>
  <div class="resume-editor-container">
    <div class="editor-header">
      <div class="header-left">
        <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
        <h2>在线简历编辑</h2>
      </div>
      <div class="header-actions">
        <el-button @click="togglePreview" :icon="isPreview ? 'Edit' : 'View'">
          {{ isPreview ? '编辑模式' : '预览模式' }}
        </el-button>
        <el-button type="primary" @click="saveResume" :loading="saving" icon="Check">
          保存简历
        </el-button>
        <el-button type="success" @click="exportPdf" :loading="exporting" icon="Download">
          导出 PDF
        </el-button>
      </div>
    </div>

    <el-row :gutter="20" class="editor-content">
      <!-- 左侧编辑区 -->
      <el-col :span="isPreview ? 0 : 12" v-show="!isPreview">
        <el-card shadow="never" class="editor-card">
          <template #header>
            <div class="card-header">
              <span>编辑内容</span>
              <el-tooltip content="支持 Markdown 语法" placement="top">
                <el-icon><QuestionFilled /></el-icon>
              </el-tooltip>
            </div>
          </template>
          <div class="editor-wrapper">
            <quill-editor
              v-model:content="markdownContent"
              contentType="html"
              :options="editorOptions"
              style="height: calc(100vh - 220px);"
            />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧预览区 / 全屏预览 -->
      <el-col :span="isPreview ? 24 : 12" v-show="isPreview || !isPreview">
        <el-card shadow="never" class="preview-card">
          <template #header>
            <div class="card-header">
              <span>实时预览</span>
              <el-button size="small" @click="insertTemplate" icon="DocumentAdd">
                插入模板
              </el-button>
            </div>
          </template>
          <div class="preview-wrapper" v-html="previewHtml"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 插入模板弹窗 -->
    <el-dialog v-model="templateDialogVisible" title="插入简历模板" width="600px">
      <el-radio-group v-model="selectedTemplate" class="template-options">
        <el-card
          v-for="template in templates"
          :key="template.id"
          :class="['template-card', selectedTemplate === template.id ? 'selected' : '']"
          @click="selectedTemplate = template.id"
        >
          <h4>{{ template.name }}</h4>
          <p>{{ template.desc }}</p>
        </el-card>
      </el-radio-group>
      <template #footer>
        <el-button @click="templateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmInsertTemplate">插入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Check,
  Download,
  View,
  Edit,
  QuestionFilled,
  DocumentAdd
} from '@element-plus/icons-vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { getMyResume, saveResume as saveResumeApi, exportPdfResume } from '@/api/applicant'
import { marked } from 'marked'

const router = useRouter()
const saving = ref(false)
const exporting = ref(false)
const isPreview = ref(false)
const templateDialogVisible = ref(false)
const selectedTemplate = ref(1)

// 编辑器内容
const markdownContent = ref('')

// 编辑器配置
const editorOptions = reactive({
  theme: 'snow',
  placeholder: '请输入简历内容，支持 Markdown 语法...',
  modules: {
    toolbar: [
      [{ 'header': [1, 2, 3, false] }],
      ['bold', 'italic', 'underline', 'strike'],
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
      [{ 'color': [] }, { 'background': [] }],
      ['clean']
    ]
  }
})

// 简历模板
const templates = [
  {
    id: 1,
    name: '标准模板',
    desc: '适合大多数求职者，结构清晰',
    content: `# 张三

## 基本信息
- **手机：** 13800138000
- **邮箱：** zhangsan@example.com
- **学历：** 本科
- **工作年限：** 3 年

## 求职意向
- **期望职位：** Java 开发工程师
- **期望城市：** 北京
- **期望薪资：** 15-25K

## 专业技能
- 熟练掌握 Java 基础知识，熟悉 JVM 原理
- 熟悉 Spring Boot、Spring Cloud 等框架
- 熟悉 MySQL 数据库，有 SQL 优化经验
- 熟悉 Redis、RabbitMQ 等中间件

## 工作经历

### 某某科技有限公司 | Java 开发工程师 | 2022.07 - 至今
- 负责公司核心业务系统的开发与维护
- 参与系统架构设计和技术选型
- 优化系统性能，提升响应速度 30%

### 某某网络公司 | 初级开发工程师 | 2020.07 - 2022.06
- 参与电商平台的功能开发
- 负责数据库设计和 API 开发

## 项目经验

### 电商平台重构项目
**项目描述：** 对原有电商系统进行架构重构，提升系统性能和可扩展性
**技术栈：** Spring Cloud, MySQL, Redis, RabbitMQ
**个人贡献：**
- 负责订单模块的重构和优化
- 引入缓存机制，降低数据库压力
- 使用消息队列实现异步解耦

### 大数据分析平台
**项目描述：** 构建实时数据分析平台，支持业务决策
**技术栈：** Spark, Kafka, Elasticsearch, Vue
**个人贡献：**
- 负责数据采集和清洗模块
- 实现实时数据可视化展示

## 教育经历
- **某某大学** | 计算机科学与技术 | 本科 | 2016.09 - 2020.06

## 自我评价
工作认真负责，学习能力强，有良好的团队协作精神。对技术充满热情，持续关注行业新技术。`
  },
  {
    id: 2,
    name: '简洁模板',
    desc: '简约风格，突出重点信息',
    content: `# 张三 | Java 开发工程师

---

## 联系方式
手机：13800138000 | 邮箱：zhangsan@example.com | 城市：北京

---

## 个人优势
- 5 年 Java 开发经验，有大型项目架构经验
- 熟悉微服务架构，有从 0 到 1 项目经验
- 良好的沟通能力和团队协作精神

---

## 工作经历
**某某科技有限公司** (2022 - 至今)
Java 技术专家

**某某网络公司** (2020 - 2022)
高级开发工程师

---

## 项目亮点
主导完成电商平台重构，日活用户从 10 万提升至 100 万

---

## 教育背景
某某大学 | 计算机科学与技术 | 本科`
  },
  {
    id: 3,
    name: '技术岗模板',
    desc: '突出技术栈和项目经验',
    content: `# 张三

## 基本信息
| 项目 | 内容 |
|------|------|
| 手机 | 13800138000 |
| 邮箱 | zhangsan@example.com |
| 学历 | 本科 |
| 工作年限 | 5 年 |

## 技术栈

### 后端技术
- **语言：** Java, Python
- **框架：** Spring Boot, Spring Cloud, Django
- **数据库：** MySQL, PostgreSQL, MongoDB
- **中间件：** Redis, RabbitMQ, Kafka

### 前端技术
- Vue.js, React
- HTML5, CSS3, JavaScript/TypeScript

### DevOps
- Docker, Kubernetes
- Jenkins, GitLab CI
- AWS, 阿里云

## 项目经验

### 项目名称：分布式电商平台
**技术架构：** Spring Cloud + Vue + MySQL + Redis
**项目描述：** B2C 电商平台，支持百万级日活用户
**核心职责：**
1. 负责微服务架构设计和核心模块开发
2. 设计并实现分布式事务解决方案
3. 优化系统性能，QPS 从 1000 提升至 5000

### 项目名称：智能推荐系统
**技术架构：** Python + TensorFlow + Elasticsearch
**项目描述：** 基于用户行为的个性化推荐系统
**核心职责：**
1. 负责推荐算法的实现和调优
2. 构建实时特征工程管道
3. 推荐准确率提升 25%

## 工作经历
- **某某科技有限公司** | 技术专家 | 2022.07 - 至今
- **某某网络公司** | 高级开发工程师 | 2020.07 - 2022.06
- **某某创业公司** | Java 开发工程师 | 2018.07 - 2020.06

## 教育经历
**某某大学** | 计算机科学与技术 | 本科 | 2014.09 - 2018.06`
  }
]

// 预览 HTML
const previewHtml = computed(() => {
  try {
    return marked(markdownContent.value)
  } catch (e) {
    return markdownContent.value.replace(/\n/g, '<br/>')
  }
})

// 获取简历数据
const fetchData = async () => {
  try {
    const res = await getMyResume()
    if (res.data && res.data.mdContent) {
      markdownContent.value = res.data.mdContent
    } else {
      // 如果没有内容，使用默认模板
      markdownContent.value = templates[0].content
    }
  } catch (error) {
    console.error('获取简历失败:', error)
  }
}

// 保存简历
const saveResume = async () => {
  saving.value = true
  try {
    await saveResumeApi({
      mdContent: markdownContent.value
    })
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 导出 PDF
const exportPdf = async () => {
  exporting.value = true
  try {
    // 先保存再导出
    await saveResumeApi({
      mdContent: markdownContent.value
    })

    const res = await exportPdfResume()
    if (res.data && res.data.pdfUrl) {
      // 打开新窗口预览 PDF
      const pdfUrl = import.meta.env.VITE_RESOURCE_URL + res.data.pdfUrl
      window.open(pdfUrl, '_blank')
      ElMessage.success('PDF 导出成功')
    }
  } catch (error) {
    console.error('导出 PDF 失败:', error)
    ElMessage.error('导出 PDF 失败，请重试')
  } finally {
    exporting.value = false
  }
}

// 切换预览模式
const togglePreview = () => {
  isPreview.value = !isPreview.value
}

// 插入模板
const insertTemplate = () => {
  templateDialogVisible.value = true
}

// 确认插入模板
const confirmInsertTemplate = () => {
  const template = templates.find(t => t.id === selectedTemplate.value)
  if (template) {
    markdownContent.value = template.content
    templateDialogVisible.value = false
    ElMessage.success('模板已插入')
  }
}

// 返回
const goBack = () => {
  router.push('/applicant/jobs')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.resume-editor-container {
  padding: 20px;
  background: var(--bg-gradient);
  min-height: calc(100vh - 84px);
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: var(--bg-color-container);
  border-radius: var(--border-radius-large);
  box-shadow: var(--box-shadow-small);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
  color: var(--text-color-primary);
}

.header-actions {
  display: flex;
  gap: 12px;
}

.editor-content {
  height: calc(100vh - 180px);
}

.editor-card, .preview-card {
  height: 100%;
  border: none;
  border-radius: var(--border-radius-large);
  background: var(--bg-color-container);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  font-weight: 600;
  color: var(--text-color-primary);
}

.editor-wrapper {
  height: calc(100vh - 280px);
  overflow: hidden;
}

.editor-wrapper :deep(.ql-container) {
  font-size: 14px;
  height: calc(100vh - 340px) !important;
}

.editor-wrapper :deep(.ql-editor) {
  font-size: 14px;
  line-height: 1.8;
  min-height: calc(100vh - 340px);
}

.editor-wrapper :deep(.ql-toolbar) {
  border: none;
  border-bottom: 1px solid var(--border-color-light);
}

.editor-wrapper :deep(.ql-container) {
  border: none;
}

.preview-wrapper {
  padding: 20px;
  height: calc(100vh - 180px);
  overflow-y: auto;
  background: #fff;
  border-radius: var(--border-radius-medium);
}

.preview-wrapper :deep(h1) {
  color: #1677FF;
  border-bottom: 2px solid #1677FF;
  padding-bottom: 10px;
  font-size: 24px;
}

.preview-wrapper :deep(h2) {
  color: #4096FF;
  margin-top: 30px;
  margin-bottom: 15px;
  font-size: 18px;
}

.preview-wrapper :deep(h3) {
  color: #52C41A;
  font-size: 16px;
}

.preview-wrapper :deep(strong) {
  color: #666;
  font-weight: 600;
}

.preview-wrapper :deep(p) {
  margin: 8px 0;
  line-height: 1.8;
}

.preview-wrapper :deep(ul),
.preview-wrapper :deep(ol) {
  margin: 10px 0;
  padding-left: 20px;
}

.preview-wrapper :deep(li) {
  margin: 5px 0;
}

.preview-wrapper :deep(hr) {
  border: none;
  border-top: 1px solid #eee;
  margin: 20px 0;
}

.preview-wrapper :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 15px 0;
}

.preview-wrapper :deep(th),
.preview-wrapper :deep(td) {
  border: 1px solid #e5e6eb;
  padding: 10px 12px;
  text-align: left;
}

.preview-wrapper :deep(th) {
  background: #f5f5f5;
  font-weight: 600;
}

.template-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.template-card {
  cursor: pointer;
  transition: all 0.2s;
}

.template-card:hover {
  border-color: var(--color-primary);
  box-shadow: 0 2px 8px rgba(22, 119, 255, 0.15);
}

.template-card.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light-9);
}

.template-card h4 {
  margin: 0 0 8px;
  color: var(--text-color-primary);
}

.template-card p {
  margin: 0;
  font-size: 13px;
  color: var(--text-color-secondary);
}
</style>
