<script setup lang="ts">
import CustomerHeader from './CustomerHeader.vue'
import CustomerFooter from './CustomerFooter.vue'
</script>

<template>
  <div class="customer-layout">
    <CustomerHeader />
    <main class="customer-main">
      <slot />
    </main>
    <CustomerFooter />
  </div>
</template>

<style scoped>
.customer-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fafafa;
}

.customer-main {
  flex: 1;
}
</style>
