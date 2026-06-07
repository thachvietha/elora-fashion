<script setup lang="ts">
import AppMain from './AppMain.vue'

import AppLoading from './components/common/AppLoading.vue'
</script>

<template>
  <Suspense>
    <AppMain />

    <template #fallback>
      <AppLoading />
    </template>
  </Suspense>
</template>

<style>
/* Global rules for read-only shift mode */
body.is-read-only .shift-guard-mutate,
body.is-read-only .shift-guard-mutate.n-button,
body.is-read-only .shift-guard-mutate .n-button,
body.is-read-only .shift-guard-mutate.n-switch,
body.is-read-only .shift-guard-mutate .n-switch {
  /* Hide mutating controls when user is outside an active shift */
  display: none !important;
}

/* Cho phép một số nút ngoại lệ nếu cần thiết (ví dụ: nút Xem chi tiết, Phân trang) */
body.is-read-only .n-button.always-show {
  display: inline-flex !important;
}

/* Các trường input/select form có thể chặn sự kiện (tùy chọn) */
body.is-read-only .n-input,
body.is-read-only .n-select {
  pointer-events: none;
  opacity: 0.8;
}
</style>
