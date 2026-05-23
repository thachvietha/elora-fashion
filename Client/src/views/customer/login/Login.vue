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
        <!-- Banner overlay -->
        <div
          class="absolute inset-0 bg-gradient-to-br from-[#1E2A44]/80 to-[#22304A]/60 pointer-events-none"
        ></div>

        <!-- Content -->
        <div class="relative z-10 flex flex-col gap-8">
          <!-- Logo removed from banner per user request -->

          <h1 class="text-5xl xl:text-6xl font-black text-white leading-[1.15] mb-4">
            Mua ao so mi<br />
            <span class="text-[#C8A46A]">nhanh chong</span><br />
            & tien loi
          </h1>

          <p class="text-lg text-blue-50 max-w-md leading-relaxed opacity-90 font-medium">
            Tham gia cÃ¹ng hÆ¡n
            <span
              class="text-white font-black underline decoration-2 underline-offset-4 decoration-[#C8A46A]"
              >50,000+</span
            >
            khach hang. Tim ao so mi, chon kich co va thanh toan chi trong vai giay.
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
      <section class="flex-1 flex flex-col items-center justify-center p-8 bg-gray-50/30 relative">
        <div
          class="w-full max-w-[480px] bg-white rounded-3xl p-10 xl:p-14 shadow-[0_20px_60px_rgba(0,0,0,0.06)] border border-gray-100 flex flex-col items-center relative z-10"
        >
          <!-- Logo for mobile -->
          <div class="flex lg:hidden items-center mb-10">
            <img src="@/assets/logo_datn.png" class="h-[100px] w-auto object-contain" alt="Logo" />
          </div>

          <!-- Form Header -->
          <div class="text-center mb-10 w-full flex flex-col items-center">
            <h2 class="text-[32px] font-black text-gray-900 mb-2 tracking-tight">ÄÄƒng nháº­p</h2>
            <p class="text-gray-400 font-semibold text-[15px]">
              ChÃ o má»«ng báº¡n trá»Ÿ láº¡i! Vui lÃ²ng Ä‘Äƒng nháº­p.
            </p>
          </div>

          <!-- Inputs -->
          <div class="w-full flex flex-col gap-6">
            <div class="flex flex-col gap-2">
              <label class="text-[13px] font-black text-gray-500 uppercase tracking-widest ml-1"
                >Email</label
              >
              <n-input
                v-model:value="email"
                round
                placeholder="viehoang2006@gmail.com"
                class="h-12 border-gray-100 bg-gray-50/50 hover:bg-white focus:bg-white transition-all"
              >
                <template #prefix>
                  <n-icon size="20" class="text-gray-400"><MailOutline /></n-icon>
                </template>
              </n-input>
            </div>

            <div class="flex flex-col gap-2">
              <label class="text-[13px] font-black text-gray-500 uppercase tracking-widest ml-1"
                >Máº­t kháº©u</label
              >
              <n-input
                v-model:value="password"
                round
                type="password"
                show-password-on="click"
                placeholder="â€¢â€¢â€¢â€¢â€¢â€¢â€¢â€¢"
                class="h-12 border-gray-100 bg-gray-50/50 hover:bg-white focus:bg-white transition-all"
              >
                <template #prefix>
                  <n-icon size="20" class="text-gray-400"><LockClosedOutline /></n-icon>
                </template>
              </n-input>
            </div>

            <div class="flex items-center justify-between w-full px-1">
              <n-checkbox label="Ghi nhá»› Ä‘Äƒng nháº­p" class="font-bold text-gray-500 text-[14px]" />
              <button
                class="text-[14px] font-bold text-[#C8A46A] hover:underline"
                @click="router.push('/customer/forgot-password')"
              >
                QuÃªn máº­t kháº©u?
              </button>
            </div>

            <n-button
              type="primary"
              color="#1E2A44"
              size="large"
              class="w-full h-14 rounded-2xl font-black text-lg shadow-lg shadow-[#1E2A44]/20 mt-4 flex items-center justify-center gap-2 hover:-translate-y-1 transition-all"
              :loading="loading"
              @click="handleLogin"
            >
              ÄÄƒng nháº­p
              <template #icon>
                <n-icon size="20" class="ml-1"><ArrowForwardOutline /></n-icon>
              </template>
            </n-button>
          </div>

          <!-- Divider -->
          <div class="w-full h-px bg-gray-100 relative my-10">
            <span
              class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 bg-white px-6 text-[13px] font-bold text-gray-300 uppercase tracking-widest"
              >Hoáº·c</span
            >
          </div>

          <!-- Social Login Google Button -->
          <div id="google-signin-btn" class="w-full flex justify-center mb-2"></div>

          <!-- Footer Link -->
          <div class="mt-10 font-bold text-[15px] text-gray-400">
            ChÆ°a cÃ³ tÃ i khoáº£n?
            <span
              class="text-[#C8A46A] cursor-pointer hover:underline"
              @click="router.push('/customer/register')"
              >ÄÄƒng kÃ½ ngay</span
            >
          </div>
        </div>

        <!-- Footer terms -->
        <div class="absolute bottom-6 w-full text-center px-8">
          <p class="text-[12px] font-bold text-gray-300 leading-relaxed max-w-[400px] mx-auto">
            Báº±ng viá»‡c Ä‘Äƒng nháº­p, báº¡n Ä‘á»“ng Ã½ vá»›i
            <a href="#" class="text-gray-400 underline hover:text-gray-600 transition-colors"
              >Äiá»u khoáº£n dá»‹ch vá»¥</a
            >
            vÃ 
            <a href="#" class="text-gray-400 underline hover:text-gray-600 transition-colors"
              >ChÃ­nh sÃ¡ch báº£o máº­t</a
            >
          </p>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import {
  SearchOutline as SearchIcon,
  CheckmarkOutline,
  MailOutline,
  LockClosedOutline,
  ArrowForwardOutline,
} from '@vicons/ionicons5'
import { loginGoogle, loginCustomer } from '@/api/customerAuth.api'
import { local } from '@/utils/storage'

const router = useRouter()
const message = useMessage()

const email = ref('')
const password = ref('')
const loading = ref(false)

const benefits = [
  'Mua sam 24/7, moi luc moi noi',
  'Thanh toÃ¡n an toÃ n, báº£o máº­t',
  'Há»— trá»£ khÃ¡ch hÃ ng táº­n tÃ¬nh',
]

const handleLogin = async () => {
  if (!email.value || !password.value) {
    message.warning('Vui lÃ²ng nháº­p email vÃ  máº­t kháº©u!')
    return
  }

  loading.value = true
  try {
    const res = await loginCustomer({
      taiKhoan: email.value,
      password: password.value,
    })

    const responseData = res?.data
    const data = responseData?.data

    if (data?.token) {
      local.setAccessToken(data.token)
      if (data.refreshToken) {
        local.setRefreshToken(data.refreshToken)
      }
      message.success('ÄÄƒng nháº­p thÃ nh cÃ´ng!')
      router.push('/customer/home')
    } else {
      message.error(responseData?.message || 'ÄÄƒng nháº­p tháº¥t báº¡i!')
    }
  } catch (error: any) {
    console.error('Lá»—i Ä‘Äƒng nháº­p:', error)
    const errorMsg = error?.response?.data?.message || 'TÃ i khoáº£n hoáº·c máº­t kháº©u khÃ´ng chÃ­nh xÃ¡c'
    message.error(errorMsg)
  } finally {
    loading.value = false
  }
}

// HÃ m khá»Ÿi táº¡o Google SDK vÃ  render button
const initGoogleLogin = () => {
  const script = document.createElement('script')
  script.src = 'https://accounts.google.com/gsi/client'
  script.async = true
  script.defer = true
  document.head.appendChild(script)

  script.onload = () => {
    // @ts-ignore
    window.google?.accounts.id.initialize({
      client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
      callback: handleCredentialResponse,
    })
    window.google?.accounts.id.renderButton(document.getElementById('google-signin-btn'), {
      theme: 'outline',
      size: 'large',
      width: '100%',
    })
  }
}

// Xá»­ lÃ½ sau khi ngÆ°á»i dÃ¹ng chá»n tÃ i khoáº£n Google thÃ nh cÃ´ng
const handleCredentialResponse = async (response: any) => {
  try {
    loading.value = true
    // Decode JWT token tá»« Google Ä‘á»ƒ láº¥y thÃ´ng tin user
    const base64Url = response.credential.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(function (c) {
          return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
        })
        .join('')
    )
    const payload = JSON.parse(jsonPayload)

    // Gá»i API cá»§a báº¡n
    const res = await loginGoogle({
      email: payload.email,
      googleId: payload.sub,
      name: payload.name,
      picture: payload.picture,
    })

    loading.value = false
    if (res && res.data) {
      // TÃ¹y thuá»™c vÃ o model response cá»§a báº¡n
      // LÆ°u token vÃ o localStorage Ä‘á»ƒ sá»­ dá»¥ng á»Ÿ cÃ¡c request tiáº¿p theo
      const token = res.data.data?.token
      const refreshToken = res.data.data?.refreshToken
      if (token) {
        local.setAccessToken(token)
      }
      if (refreshToken) {
        local.setRefreshToken(refreshToken)
      }
      message.success('ÄÄƒng nháº­p Google thÃ nh cÃ´ng!')
      router.push('/customer/home')
    } else {
      loading.value = false
      message.error('ÄÄƒng nháº­p Google tháº¥t báº¡i!')
    }
  } catch (error) {
    loading.value = false
    console.error(error)
    message.error('CÃ³ lá»—i xáº£y ra khi xá»­ lÃ½ xÃ¡c thá»±c Google.')
  }
}

onMounted(() => {
  initGoogleLogin()
})
</script>

<style scoped>
:deep(.n-input) {
  --n-border-radius: 12px;
}
:deep(.n-checkbox .n-checkbox__label) {
  font-weight: 700;
  color: #6b7280;
}
:deep(.n-checkbox:hover .n-checkbox__label) {
  color: #C8A46A;
}
</style>

