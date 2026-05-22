<template>
  <div class="logo-container">
    <div class="v-shape"></div>
  </div>
</template>

<script setup>
// 仅作为Logo展示组件
</script>

<style scoped>
.logo-container {
  width: 80px;
  height: 80px;
  margin: 0 auto;
  background: #f0f7ff;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}
.v-shape {
  width: 0;
  height: 0;
  border-left: 20px solid transparent;
  border-right: 20px solid transparent;
  border-bottom: 35px solid #ffb6c1; /* V形颜色 */
  transform: rotate(180deg); /* 倒V形 */
}
</style>