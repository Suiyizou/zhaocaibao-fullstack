<template>
  <div class="system-logo" :style="{ fontSize: size + 'px' }">
    <!-- 简洁的公文包/招聘相关 SVG 图标 -->
    <svg
      class="logo-icon"
      viewBox="0 0 1024 1024"
      xmlns="http://www.w3.org/2000/svg"
      :width="size"
      :height="size"
    >
      <path
        d="M256 384V256a128 128 0 1 1 256 0v128h256a64 64 0 0 1 64 64v384a64 64 0 0 1-64 64H256a64 64 0 0 1-64-64V448a64 64 0 0 1 64-64h256zm64 0h192V256a64 64 0 1 0-128 0v128z"
        fill="var(--color-primary)"
      />
      <path
        d="M192 448h640v448H192z"
        fill="var(--color-primary)"
        opacity="0.2"
      />
    </svg>

    <span class="logo-text">
      <span class="text-blue">招才</span><span class="text-green">宝</span>
    </span>
  </div>
</template>

<script setup>
defineProps({
  size: {
    type: [Number, String],
    default: 24
  }
})
</script>

<style scoped>
.system-logo {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  line-height: 1;
  user-select: none;
}

.logo-icon {
  flex-shrink: 0;
}

.logo-text {
  letter-spacing: 1px;
}

.text-blue {
  color: var(--color-primary);
}

.text-green {
  color: var(--color-success);
}
</style>
