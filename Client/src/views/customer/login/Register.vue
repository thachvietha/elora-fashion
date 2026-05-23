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
            class="text-[14px] font-bold text-gray-700 hover:text-[#C8A46A] transition-colors"
            @click="router.push('/customer/login')"
          >
            ÄÄƒng nháº­p
          </button>
          <n-button type="primary" color="#1E2A44" class="rounded-lg h-9 font-bold px-6">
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
        <!-- Banner overlay -->
        <div
          class="absolute inset-0 bg-gradient-to-br from-[#1E2A44]/80 to-[#22304A]/60 pointer-events-none"
        ></div>

        <!-- Content -->
        <div class="relative z-10 flex flex-col gap-8">
          <h1 class="text-5xl xl:text-6xl font-black text-white leading-[1.15] mb-4">
            Khá»Ÿi Ä‘áº§u cÃ¹ng<br />
            <span class="text-[#C8A46A]">Ä‘am mÃª</span><br />
            cá»§a báº¡n
          </h1>

          <p class="text-lg text-blue-50 max-w-md leading-relaxed opacity-90 font-medium">
            Tao tai khoan de mua sam ao so mi, nhan uu dai va theo doi don hang de dang.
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
          class="w-full max-w-[480px] bg-white rounded-3xl p-8 xl:p-10 shadow-[0_20px_60px_rgba(0,0,0,0.06)] border border-gray-100 flex flex-col relative z-10 my-auto"
        >
          <!-- Logo for mobile -->
          <div class="flex lg:hidden items-center justify-center mb-6">
            <img src="@/assets/logo_datn.png" class="h-[80px] w-auto object-contain" alt="Logo" />
          </div>

          <template v-if="step === 'register'">
            <!-- Form Header for Register -->
            <div class="text-center mb-8 w-full flex flex-col items-center">
              <h2 class="text-[32px] font-black text-gray-900 mb-2 tracking-tight">
                Táº¡o tÃ i khoáº£n
              </h2>
              <p class="text-gray-400 font-semibold text-[15px]">
                Vui lÃ²ng Ä‘iá»n thÃ´ng tin Ä‘á»ƒ tiáº¿p tá»¥c.
              </p>
            </div>

            <!-- Inputs -->
            <n-form ref="formRef" :model="formValue" :rules="rules" class="w-full">
              <n-grid :x-gap="12" :y-gap="0" cols="2">
                <n-form-item-grid-item span="2" path="hoVaTen" label="Há» vÃ  tÃªn">
                  <n-input
                    v-model:value="formValue.hoVaTen"
                    round
                    placeholder="Nguyá»…n VÄƒn A"
                    class="h-10 hover:bg-white focus:bg-white transition-all"
                  >
                    <template #prefix
                      ><n-icon size="18" class="text-gray-400"><PersonOutline /></n-icon
                    ></template>
                  </n-input>
                </n-form-item-grid-item>

                <n-form-item-grid-item span="1" path="taiKhoan" label="TÃ i khoáº£n">
                  <n-input
                    v-model:value="formValue.taiKhoan"
                    round
                    placeholder="nguyenvana"
                    class="h-10 hover:bg-white focus:bg-white transition-all"
                  >
                    <template #prefix
                      ><n-icon size="18" class="text-gray-400"><IdCardOutline /></n-icon
                    ></template>
                  </n-input>
                </n-form-item-grid-item>

                <n-form-item-grid-item span="1" path="soDienThoai" label="Sá»‘ Ä‘iá»‡n thoáº¡i">
                  <n-input
                    v-model:value="formValue.soDienThoai"
                    round
                    placeholder="0987654321"
                    class="h-10 hover:bg-white focus:bg-white transition-all"
                  >
                    <template #prefix
                      ><n-icon size="18" class="text-gray-400"><CallOutline /></n-icon
                    ></template>
                  </n-input>
                </n-form-item-grid-item>

                <n-form-item-grid-item span="2" path="email" label="Email">
                  <n-input
                    v-model:value="formValue.email"
                    round
                    placeholder="email@gmail.com"
                    class="h-10 hover:bg-white focus:bg-white transition-all"
                  >
                    <template #prefix
                      ><n-icon size="18" class="text-gray-400"><MailOutline /></n-icon
                    ></template>
                  </n-input>
                </n-form-item-grid-item>

                <n-form-item-grid-item span="2" path="password" label="Máº­t kháº©u">
                  <n-input
                    v-model:value="formValue.password"
                    round
                    type="password"
                    show-password-on="click"
                    placeholder="â€¢â€¢â€¢â€¢â€¢â€¢â€¢â€¢"
                    class="h-10 hover:bg-white focus:bg-white transition-all"
                  >
                    <template #prefix
                      ><n-icon size="18" class="text-gray-400"><LockClosedOutline /></n-icon
                    ></template>
                  </n-input>
                </n-form-item-grid-item>

                <n-form-item-grid-item span="2" path="confirmPassword" label="XÃ¡c nháº­n máº­t kháº©u">
                  <n-input
                    v-model:value="formValue.confirmPassword"
                    round
                    type="password"
                    show-password-on="click"
                    placeholder="â€¢â€¢â€¢â€¢â€¢â€¢â€¢â€¢"
                    class="h-10 hover:bg-white focus:bg-white transition-all"
                  >
                    <template #prefix
                      ><n-icon size="18" class="text-gray-400"><LockClosedOutline /></n-icon
                    ></template>
                  </n-input>
                </n-form-item-grid-item>
              </n-grid>

              <n-button
                type="primary"
                color="#1E2A44"
                size="large"
                class="w-full h-12 rounded-2xl font-black text-[16px] shadow-lg shadow-[#1E2A44]/20 mt-2 flex items-center justify-center gap-2 hover:-translate-y-1 transition-all"
                :loading="loading"
                @click="handleRegister"
              >
                ÄÄƒng kÃ½ ngay
                <template #icon>
                  <n-icon size="20" class="ml-1"><ArrowForwardOutline /></n-icon>
                </template>
              </n-button>
            </n-form>
          </template>

          <template v-else-if="step === 'otp'">
            <!-- OTP Form -->
            <div class="text-center mb-10 w-full flex flex-col items-center">
              <h2 class="text-[32px] font-black text-gray-900 mb-2 tracking-tight">XÃ¡c thá»±c OTP</h2>
              <p class="text-gray-400 font-semibold text-[15px]">
                MÃ£ xÃ¡c thá»±c Ä‘Ã£ Ä‘Æ°á»£c gá»­i Ä‘áº¿n
                <span class="text-[#C8A46A] font-bold">{{ formValue.email }}</span>
              </p>
            </div>

            <div class="w-full flex flex-col gap-6">
              <div class="flex flex-col gap-2">
                <label
                  class="text-[13px] font-black text-gray-500 uppercase tracking-widest ml-1 text-center"
                  >Nháº­p mÃ£ OTP</label
                >
                <div class="flex justify-center mt-2 mb-4">
                  <n-input
                    v-model:value="otpValue"
                    placeholder="Nháº­p mÃ£ 6 sá»‘"
                    size="large"
                    class="text-center tracking-[0.5em] font-bold text-xl h-14 w-3/4 rounded-xl"
                    :maxlength="6"
                  ></n-input>
                </div>
              </div>

              <n-button
                type="primary"
                color="#1E2A44"
                size="large"
                class="w-full h-14 rounded-2xl font-black text-lg shadow-lg shadow-[#1E2A44]/20 flex items-center justify-center gap-2 hover:-translate-y-1 transition-all"
                :loading="loading"
                @click="handleVerifyOtp"
              >
                XÃ¡c thá»±c & HoÃ n táº¥t
                <template #icon>
                  <n-icon size="20" class="ml-1"><CheckmarkCircleOutline /></n-icon>
                </template>
              </n-button>

              <div class="text-center mt-4">
                <button
                  class="text-[14px] font-bold text-gray-400 hover:text-[#C8A46A] transition-colors"
                  @click="step = 'register'"
                >
                  Quay láº¡i
                </button>
              </div>
            </div>
          </template>

          <!-- Divider -->
          <div v-if="step === 'register'" class="w-full h-px bg-gray-100 relative my-8">
            <span
              class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 bg-white px-6 text-[13px] font-bold text-gray-300 uppercase tracking-widest"
              >Hoáº·c</span
            >
          </div>

          <!-- Footer Link -->
          <div
            v-if="step === 'register'"
            class="mt-4 text-center font-bold text-[15px] text-gray-400 w-full"
          >
            ÄÃ£ cÃ³ tÃ i khoáº£n?
            <span
              class="text-[#C8A46A] cursor-pointer hover:underline"
              @click="router.push('/customer/login')"
              >ÄÄƒng nháº­p</span
            >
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
  PersonOutline,
  IdCardOutline,
  CallOutline,
  CheckmarkCircleOutline,
} from '@vicons/ionicons5'
import { registerCustomer, verifyRegisterOtp } from '@/api/customerAuth.api'

const router = useRouter()
const message = useMessage()

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const step = ref<'register' | 'otp'>('register')
const otpValue = ref('')

const formValue = ref({
  hoVaTen: '',
  taiKhoan: '',
  soDienThoai: '',
  email: '',
  password: '',
  confirmPassword: '',
})

const rules: FormRules = {
  hoVaTen: [{ required: true, message: 'Vui lÃ²ng nháº­p há» vÃ  tÃªn', trigger: 'blur' }],
  taiKhoan: [{ required: true, message: 'Vui lÃ²ng nháº­p tÃ i khoáº£n', trigger: 'blur' }],
  soDienThoai: [{ required: true, message: 'Vui lÃ²ng nháº­p sá»‘ Ä‘iá»‡n thoáº¡i', trigger: 'blur' }],
  email: [
    { required: true, message: 'Vui lÃ²ng nháº­p email', trigger: 'blur' },
    { type: 'email', message: 'Email khÃ´ng há»£p lá»‡', trigger: ['blur', 'input'] },
  ],
  password: [
    { required: true, message: 'Vui lÃ²ng nháº­p máº­t kháº©u', trigger: 'blur' },
    { min: 6, message: 'Máº­t kháº©u Ã­t nháº¥t 6 kÃ½ tá»±', trigger: ['blur', 'input'] },
  ],
  confirmPassword: [
    { required: true, message: 'Vui lÃ²ng xÃ¡c nháº­n máº­t kháº©u', trigger: 'blur' },
    {
      validator: (rule: FormItemRule, value: string) => {
        return value === formValue.value.password || new Error('Máº­t kháº©u khÃ´ng khá»›p')
      },
      trigger: ['blur', 'input'],
    },
  ],
}

const benefits = [
  'He thong mua sam ao so mi nhanh chong',
  'Nháº­n Æ°u Ä‘Ã£i Ä‘á»™c quyá»n',
  'Quan ly lich su don hang',
]

const handleRegister = async () => {
  formRef.value?.validate(async (errors) => {
    if (!errors) {
      loading.value = true
      try {
        const res = await registerCustomer({
          hoVaTen: formValue.value.hoVaTen,
          taiKhoan: formValue.value.taiKhoan,
          email: formValue.value.email,
          soDienThoai: formValue.value.soDienThoai,
          password: formValue.value.password,
        })
        if (res.data) {
          message.success('ÄÄƒng kÃ½ thÃ nh cÃ´ng, vui lÃ²ng kiá»ƒm tra email Ä‘á»ƒ láº¥y mÃ£ OTP')
          step.value = 'otp'
        }
      } catch (error: any) {
        message.error(error.response?.data?.message || 'CÃ³ lá»—i xáº£y ra khi Ä‘Äƒng kÃ½')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleVerifyOtp = async () => {
  if (!otpValue.value || otpValue.value.length < 6) {
    message.warning('Vui lÃ²ng nháº­p Ä‘Ãºng mÃ£ OTP')
    return
  }
  loading.value = true
  try {
    const res = await verifyRegisterOtp({
      email: formValue.value.email,
      otp: otpValue.value,
    })
    if (res.data) {
      message.success('XÃ¡c thá»±c thÃ nh cÃ´ng!')
      router.push('/customer/login')
    }
  } catch (error: any) {
    message.error(error.response?.data?.message || 'MÃ£ OTP khÃ´ng Ä‘Ãºng hoáº·c Ä‘Ã£ háº¿t háº¡n')
  } finally {
    loading.value = false
  }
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

