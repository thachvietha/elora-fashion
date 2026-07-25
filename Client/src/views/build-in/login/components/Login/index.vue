<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import type { FormInst } from 'naive-ui'
import { useAuthStore } from '@/store'
import { local } from '@/utils'

const emit = defineEmits(['update:modelValue'])

const router = useRouter()
const authStore = useAuthStore()
const { t } = useI18n()

function toOtherForm(type: any) {
  emit('update:modelValue', type)
}

const rules = computed(() => ({
  account: { required: true, trigger: 'blur', message: t('login.accountRuleTip') },
  pwd: { required: true, trigger: 'blur', message: t('login.passwordRuleTip') },
}))

const formValue = ref({ account: '', pwd: '' })
const isRemember = ref(false)
const isLoading = ref(false)
const formRef = ref<FormInst | null>(null)

// ===============================
// LOGIN BẰNG TÀI KHOẢN & MẬT KHẨU
// ===============================
async function handleLogin() {
  formRef.value?.validate(async (errors) => {
    if (errors) return

    isLoading.value = true
    const { account, pwd } = formValue.value

    try {
      if (isRemember.value) {
        local.set('loginAccount', { account, pwd })
      } else {
        local.remove('loginAccount')
      }

      const result = await authStore.login(account, pwd)

      if (result.success) {
        window.$message?.success('Đăng nhập thành công')

        if (result.firstLogin) {
          emit('update:modelValue', 'forceChangePwd')
          return
        }

        const redirect = router.currentRoute.value.query.redirect as string
        const role = authStore.userRole

        if (redirect) {
          router.push(redirect)
        } else {
          if (role.toUpperCase() === 'ADMIN') {
            router.push('/ban-hang')
          } else if (role.toUpperCase() === 'STAFF') {
            router.push('/ban-hang')
          } else {
            router.push('/')
          }
        }
      } else {
        window.$message?.error(result.message || 'Tài khoản hoặc mật khẩu không chính xác')
      }
    } catch (error) {
      console.error('Lỗi tại component Login:', error)
      window.$message?.error('Có lỗi xảy ra, vui lòng thử lại sau')
    } finally {
      isLoading.value = false
    }
  })
}

onMounted(() => {
  checkUserAccount()
})

function checkUserAccount() {
  const loginAccount = local.get('loginAccount')
  if (!loginAccount) return
  formValue.value = loginAccount
  isRemember.value = true
}
</script>

<template>
  <div>
    <n-h2 depth="3" class="text-center">
      {{ $t('login.signInTitle') }}
    </n-h2>

    <n-form ref="formRef" :rules="rules" :model="formValue" :show-label="false" size="large">
      <n-form-item path="account">
        <n-input
          v-model:value="formValue.account"
          clearable
          :placeholder="$t('login.accountPlaceholder')"
        />
      </n-form-item>

      <n-form-item path="pwd">
        <n-input
          v-model:value="formValue.pwd"
          type="password"
          :placeholder="$t('login.passwordPlaceholder')"
          clearable
          show-password-on="click"
        />
      </n-form-item>

      <n-space vertical :size="20">
        <div class="flex-y-center justify-between">
          <n-checkbox v-model:checked="isRemember">
            {{ $t('login.rememberMe') }}
          </n-checkbox>
          <n-button type="primary" text @click="toOtherForm('resetPwd')">
            {{ $t('login.forgotPassword') }}
          </n-button>
        </div>

        <n-button
          block
          type="primary"
          size="large"
          :loading="isLoading || authStore.isLoading"
          @click="handleLogin"
        >
          {{ $t('login.signIn') }}
        </n-button>

      </n-space>
    </n-form>
  </div>
</template>
