<template>
  <div class="min-h-screen flex flex-col bg-white overflow-hidden">
    <!-- Header -->
    <header class="bg-white border-b border-gray-100 h-20 sticky top-0 z-50">
      <div class="max-w-[1400px] mx-auto px-6 h-full flex items-center justify-between gap-8">
        <!-- Logo -->
        <div
          class="relative cursor-pointer shrink-0"
          @click="router.push('/customer/home')"
          style="width: 140px; height: 100%"
        >
          <img
            src="@/assets/logo_datn.png"
            class="absolute top-1/2 -translate-y-1/2 h-[120px] w-auto object-contain z-10"
            alt="Logo"
          />
        </div>

        <!-- Search Bar -->
        <div class="flex-1 max-w-[600px]">
          <n-input
            round
            placeholder="Tim kiem ao so mi theo ten, mau sac, kich co..."
            class="bg-gray-50 border-none h-10 shadow-sm"
          >
            <template #prefix>
              <n-icon size="20" class="text-gray-400"><SearchIcon /></n-icon>
            </template>
          </n-input>
        </div>

        <!-- Auth Actions -->
        <div class="flex items-center gap-4 shrink-0">
          <button
            class="text-[14px] font-bold text-[#C8A46A] hover:text-[#D4AF37] transition-colors"
            @click="router.push('/customer/login')"
          >
            ÄÄƒng nháº­p
          </button>
          <n-button
            type="primary"
            color="#1E2A44"
            class="rounded-lg h-9 font-bold px-6"
            @click="router.push('/customer/register')"
          >
            ÄÄƒng kÃ½
          </n-button>
        </div>
      </div>
    </header>

    <!-- Main Content Split -->
    <main class="flex-1 flex overflow-hidden">
      <!-- Left Banner (Hero) -->
      <section
        class="hidden lg:flex w-[48%] relative overflow-hidden flex-col justify-center px-16 xl:px-24"
      >
        <!-- Background Image -->
        <img src="@/assets/Banner_Login_Fashion.png" class="absolute inset-0 w-full h-full object-cover" />
        <!-- Field Image Overlay (Faded) -->
        <div
          class="absolute inset-0 bg-gradient-to-br from-[#1E2A44]/80 to-[#22304A]/60 pointer-events-none"
        ></div>

        <!-- Content -->
        <div class="relative z-10 flex flex-col gap-8">
          <h1 class="text-5xl xl:text-6xl font-black text-white leading-[1.15] mb-4">
            KhÃ´i phá»¥c<br />
            <span class="text-[#C8A46A]">máº­t kháº©u</span><br />
            dá»… dÃ ng
          </h1>

          <p class="text-lg text-blue-50 max-w-md leading-relaxed opacity-90 font-medium">
            Äá»«ng lo láº¯ng! Chá»‰ vÃ i bÆ°á»›c Ä‘Æ¡n giáº£n Ä‘á»ƒ láº¥y láº¡i quyá»n truy cáº­p vÃ o tÃ i khoáº£n cá»§a báº¡n.
          </p>

          <div class="flex flex-col gap-5 mt-10">
            <div
              v-for="(item, index) in benefits"
              :key="index"
              class="flex items-center gap-4 group"
            >
              <div
                class="w-7 h-7 bg-[#1E2A44]/20 border border-[#C8A46A]/30 rounded-full flex items-center justify-center shrink-0 group-hover:scale-110 group-hover:bg-[#1E2A44] transition-all"
              >
                <n-icon size="16" class="text-white"><CheckmarkOutline /></n-icon>
              </div>
              <span class="text-white font-bold text-base tracking-wide">{{ item }}</span>
            </div>
          </div>
        </div>
      </section>

      <!-- Right Column (Form) -->
      <section
        class="flex-1 flex flex-col items-center justify-center p-8 bg-gray-50/30 relative overflow-y-auto"
      >
        <div
          class="w-full max-w-[480px] bg-white rounded-3xl p-10 xl:p-14 shadow-[0_20px_60px_rgba(0,0,0,0.06)] border border-gray-100 flex flex-col items-center relative z-10 my-auto"
        >
          <!-- Logo for mobile -->
          <div class="flex lg:hidden items-center justify-center mb-10">
            <img src="@/assets/logo_datn.png" class="h-[100px] w-auto object-contain" alt="Logo" />
          </div>

          <template v-if="step === 'email'">
            <div class="text-center mb-10 w-full flex flex-col items-center">
              <h2 class="text-[32px] font-black text-gray-900 mb-2 tracking-tight">
                QuÃªn máº­t kháº©u
              </h2>
              <p class="text-gray-400 font-semibold text-[15px]">
                Nháº­p email Ä‘Ã£ Ä‘Äƒng kÃ½ Ä‘á»ƒ nháº­n mÃ£ khÃ´i phá»¥c.
              </p>
            </div>

            <div class="w-full flex flex-col gap-6">
              <div class="flex flex-col gap-2">
                <label class="text-[13px] font-black text-gray-500 uppercase tracking-widest ml-1"
                  >Email cá»§a báº¡n</label
                >
                <n-input
                  v-model:value="email"
                  round
                  placeholder="email@gmail.com"
                  class="h-12 border-gray-100 bg-gray-50/50 hover:bg-white focus:bg-white transition-all"
                >
                  <template #prefix>
                    <n-icon size="20" class="text-gray-400"><MailOutline /></n-icon>
                  </template>
                </n-input>
              </div>

              <n-button
                type="primary"
                color="#1E2A44"
                size="large"
                class="w-full h-14 rounded-2xl font-black text-lg shadow-lg shadow-[#1E2A44]/20 mt-4 flex items-center justify-center gap-2 hover:-translate-y-1 transition-all"
                :loading="loading"
                @click="handleSendOtp"
              >
                Gá»­i mÃ£ xÃ¡c nháº­n
                <template #icon>
                  <n-icon size="20" class="ml-1"><ArrowForwardOutline /></n-icon>
                </template>
              </n-button>
            </div>
          </template>

          <template v-else-if="step === 'reset'">
            <div class="text-center mb-10 w-full flex flex-col items-center">
              <h2 class="text-[32px] font-black text-gray-900 mb-2 tracking-tight">KhÃ´i phá»¥c</h2>
              <p class="text-gray-400 font-semibold text-[15px]">
                Nháº­p mÃ£ OTP Ä‘Ã£ Ä‘Æ°á»£c gá»­i vÃ  máº­t kháº©u má»›i.
              </p>
            </div>

            <n-form ref="formRef" :model="formValue" :rules="rules" class="w-full">
              <div class="flex flex-col gap-2 mb-4">
                <label
                  class="text-[13px] font-black text-gray-500 uppercase tracking-widest ml-1 text-center mb-1"
                  >MÃ£ OTP</label
                >
                <n-input
                  v-model:value="formValue.otp"
                  placeholder="Nháº­p mÃ£ 6 sá»‘"
                  size="large"
                  class="text-center tracking-[0.3em] font-bold text-xl h-12 rounded-xl"
                  :maxlength="6"
                ></n-input>
              </div>

              <n-form-item path="newPassword" label="Máº­t kháº©u má»›i">
                <n-input
                  v-model:value="formValue.newPassword"
                  round
                  type="password"
                  show-password-on="click"
                  placeholder="Máº­t kháº©u má»›i"
                  class="h-12 hover:bg-white focus:bg-white transition-all"
                >
                  <template #prefix
                    ><n-icon size="20" class="text-gray-400"><LockClosedOutline /></n-icon
                  ></template>
                </n-input>
              </n-form-item>

              <n-form-item path="confirmPassword" label="XÃ¡c nháº­n máº­t kháº©u má»›i">
                <n-input
                  v-model:value="formValue.confirmPassword"
                  round
                  type="password"
                  show-password-on="click"
                  placeholder="XÃ¡c nháº­n máº­t kháº©u"
                  class="h-12 hover:bg-white focus:bg-white transition-all"
                >
                  <template #prefix
                    ><n-icon size="20" class="text-gray-400"><LockClosedOutline /></n-icon
                  ></template>
                </n-input>
              </n-form-item>

              <n-button
                type="primary"
                color="#1E2A44"
                size="large"
                class="w-full h-14 rounded-2xl font-black text-lg shadow-lg shadow-[#1E2A44]/20 flex items-center justify-center gap-2 hover:-translate-y-1 transition-all mt-2"
                :loading="loading"
                @click="handleResetPassword"
              >
                Äá»•i máº­t kháº©u
                <template #icon>
                  <n-icon size="20" class="ml-1"><CheckmarkCircleOutline /></n-icon>
                </template>
              </n-button>
            </n-form>
          </template>

          <div class="mt-8 font-bold text-[15px] text-gray-400 w-full text-center">
            <button
              class="hover:text-[#C8A46A] transition-colors"
              @click="step === 'email' ? router.push('/customer/login') : (step = 'email')"
            >
              Quay láº¡i
            </button>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage, type FormInst, type FormRules, type FormItemRule } from 'naive-ui'
import {
  SearchOutline as SearchIcon,
  CheckmarkOutline,
  MailOutline,
  LockClosedOutline,
  ArrowForwardOutline,
  CheckmarkCircleOutline,
} from '@vicons/ionicons5'
import { forgotPassword, resetPassword } from '@/api/customerAuth.api'

const router = useRouter()
const message = useMessage()

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const step = ref<'email' | 'reset'>('email')
const email = ref('')

const formValue = ref({
  otp: '',
  newPassword: '',
  confirmPassword: '',
})

const rules: FormRules = {
  newPassword: [
    { required: true, message: 'Vui lÃ²ng nháº­p máº­t kháº©u má»›i', trigger: 'blur' },
    { min: 6, message: 'Máº­t kháº©u Ã­t nháº¥t 6 kÃ½ tá»±', trigger: ['blur', 'input'] },
  ],
  confirmPassword: [
    { required: true, message: 'Vui lÃ²ng xÃ¡c nháº­n máº­t kháº©u má»›i', trigger: 'blur' },
    {
      validator: (rule: FormItemRule, value: string) => {
        return value === formValue.value.newPassword || new Error('Máº­t kháº©u khÃ´ng khá»›p')
      },
      trigger: ['blur', 'input'],
    },
  ],
}

const benefits = ['Báº£o máº­t tuyá»‡t Ä‘á»‘i', 'Nháº­n mÃ£ cá»±c nhanh', 'Há»— trá»£ 24/7']

const handleSendOtp = async () => {
  if (!email.value) {
    message.warning('Vui lÃ²ng nháº­p email')
    return
  }
  loading.value = true
  try {
    const res = await forgotPassword(email.value)
    if (res.data) {
      message.success('MÃ£ OTP Ä‘Ã£ Ä‘Æ°á»£c gá»­i Ä‘áº¿n email cá»§a báº¡n')
      step.value = 'reset'
    }
  } catch (error: any) {
    message.error(error.response?.data?.message || 'Email khÃ´ng tá»“n táº¡i hoáº·c cÃ³ lá»—i xáº£y ra')
  } finally {
    loading.value = false
  }
}

const handleResetPassword = async () => {
  if (!formValue.value.otp) {
    message.warning('Vui lÃ²ng nháº­p mÃ£ OTP')
    return
  }

  formRef.value?.validate(async (errors) => {
    if (!errors) {
      loading.value = true
      try {
        const res = await resetPassword({
          email: email.value,
          otp: formValue.value.otp,
          newPassword: formValue.value.newPassword,
        })
        if (res.data) {
          message.success('Äá»•i máº­t kháº©u thÃ nh cÃ´ng. Vui lÃ²ng Ä‘Äƒng nháº­p láº¡i.')
          router.push('/customer/login')
        }
      } catch (error: any) {
        message.error(error.response?.data?.message || 'CÃ³ lá»—i xáº£y ra hoáº·c mÃ£ OTP khÃ´ng Ä‘Ãºng')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
:deep(.n-input) {
  --n-border-radius: 12px;
}
:deep(.n-form-item .n-form-item-label) {
  font-weight: 900;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  font-size: 12px;
}
</style>

