<script setup lang="ts">
import { useAuthStore } from '@/store'
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

onMounted(async () => {
  console.log('Redirecting...', window.location.href)
  
  // Check if this is a customer login
  const isCustomer = document.cookie.includes('screen_for_role=CUSTOMER')
  
  // Clear the cookie immediately to prevent cross-contamination
  document.cookie = 'screen_for_role=; path=/; max-age=0; samesite=lax'
  
  if (isCustomer) {
    const { useCustomerAuthStore } = await import('@/store/customerAuth')
    const customerAuthStore = useCustomerAuthStore()
    const result = await customerAuthStore.handleOAuthCallback()
    console.log('OAuth Result (Customer):', result)
    
    const returnUrl = localStorage.getItem('customer_redirect_after_login') || '/customer/home'
    localStorage.removeItem('customer_redirect_after_login')
    
    if (result.success) {
      router.replace(returnUrl)
    } else {
      router.replace('/customer/home') // or some error page
    }
  } else {
    const result = await authStore.handleOAuthCallback()
    console.log('OAuth Result (Admin):', result)
    
    const returnUrl = localStorage.getItem('admin_redirect_after_login') || import.meta.env.VITE_HOME_PATH || '/'
    localStorage.removeItem('admin_redirect_after_login')
    
    const { success } = result
    if (success) {
      router.replace(returnUrl)
    } else {
      router.replace('/login')
    }
  }
})
</script>

<template>
  <div class="wh-full flex-center">
    <n-spin size="large" />
  </div>
</template>
