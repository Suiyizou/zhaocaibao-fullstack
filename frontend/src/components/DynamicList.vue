<template>
  <div class="dynamic-list-section">
    <div class="section-header">
      <h4>{{ title }}</h4>
      <el-button v-if="isEdit" type="primary" link @click="addItem">+ 添加</el-button>
    </div>

    <div v-if="modelValue && modelValue.length > 0">
      <div v-for="(item, index) in modelValue" :key="index" class="list-item">
        <!-- 编辑模式 -->
        <div v-if="isEdit" class="edit-mode-wrapper">
          <div class="edit-content">
            <slot name="edit-item" :item="item" :index="index"></slot>
          </div>
          <div class="delete-btn">
            <el-button type="danger" :icon="Delete" circle size="small" @click="removeItem(index)" />
          </div>
        </div>

        <!-- 查看模式 -->
        <div v-else class="view-mode-wrapper">
          <slot name="view-item" :item="item" :index="index"></slot>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-else-if="!isEdit" :description="emptyText || '暂无数据'" :image-size="60" />
  </div>
</template>

<script setup>
import { Delete } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  title: {
    type: String,
    default: '列表'
  },
  isEdit: {
    type: Boolean,
    default: false
  },
  emptyText: {
    type: String,
    default: ''
  },
  // 用于生成新项的工厂函数或默认对象
  itemTemplate: {
    type: [Function, Object],
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue'])

const addItem = () => {
  // 深拷贝默认对象或执行工厂函数
  const newItem = typeof props.itemTemplate === 'function'
    ? props.itemTemplate()
    : JSON.parse(JSON.stringify(props.itemTemplate))

  const newList = [...props.modelValue, newItem]
  emit('update:modelValue', newList)
}

const removeItem = (index) => {
  const newList = [...props.modelValue]
  newList.splice(index, 1)
  emit('update:modelValue', newList)
}
</script>

<style scoped>
.dynamic-list-section {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h4 {
  margin: 0;
  border-left: 4px solid var(--color-primary);
  padding-left: 10px;
  font-size: 16px;
  color: var(--text-color-primary);
}

.list-item {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px dashed var(--border-color-light);
}

.list-item:last-child {
  border-bottom: none;
}

.edit-mode-wrapper {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.edit-content {
  flex: 1;
}

.delete-btn {
  margin-top: 4px;
}
</style>
