<template>
  <div class="fixed bottom-[84px] right-6 z-50 flex flex-col items-end">
    <!-- ChatBot Window -->
    <transition name="fade-slide">
      <div
        v-if="isOpen"
        class="w-[350px] bg-[#1e293b] rounded-2xl shadow-2xl overflow-hidden flex flex-col mb-4 border border-slate-700 font-sans"
        style="height: 500px"
      >
        <!-- Header -->
        <div
          class="bg-gradient-to-r from-indigo-500 to-purple-600 p-4 flex items-center justify-between"
        >
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 rounded-full bg-white/20 flex items-center justify-center border border-white/30 backdrop-blur-sm"
            >
              <n-icon size="24" class="text-white"><ShirtOutline /></n-icon>
            </div>
            <div class="flex flex-col">
              <span class="text-white font-bold text-[15px]">EloraBot</span>
              <div class="flex items-center gap-1.5">
                <div class="w-2 h-2 rounded-full bg-green-400"></div>
                <span class="text-green-100 text-xs font-medium">Äang hoáº¡t Ä‘á»™ng</span>
              </div>
            </div>
          </div>
          <n-icon
            size="20"
            class="text-white/80 hover:text-white cursor-pointer transition-colors"
            @click="isOpen = false"
          >
            <CloseOutline />
          </n-icon>
        </div>

        <!-- Messages Area -->
        <div class="flex-1 overflow-y-auto p-4 flex flex-col gap-4 custom-scrollbar">
          <div class="flex gap-2">
            <div
              class="w-8 h-8 rounded-full bg-indigo-500 flex items-center justify-center shrink-0 mt-1"
            >
              <n-icon size="16" class="text-white"><ShirtOutline /></n-icon>
            </div>
            <div class="flex flex-col gap-1 max-w-[85%]">
              <div
                class="bg-[#334155] text-gray-100 rounded-2xl rounded-tl-sm p-3 text-[13.5px] leading-relaxed shadow-sm"
              >
                Xin chao!<br /><br />
                Elora Fashion dang ho tro tu van ao so mi, ma giam gia va trang thai don hang.
                Ban co the xem them san pham tai /customer/home.
              </div>
              <span class="text-slate-500 text-[11px] ml-1">10:17</span>
            </div>
          </div>

          <div class="flex gap-2 flex-row-reverse">
            <div
              class="w-8 h-8 rounded-full bg-purple-500 flex items-center justify-center shrink-0 mt-1 text-white text-xs font-bold"
            >
              1
            </div>
            <div class="flex flex-col gap-1 items-end max-w-[85%]">
              <div
                class="bg-indigo-600 text-white rounded-2xl rounded-tr-sm p-3 text-[14px] shadow-sm"
              >
                1
              </div>
              <span class="text-slate-500 text-[11px] mr-1">10:24</span>
            </div>
          </div>

          <div class="flex gap-2">
            <div
              class="w-8 h-8 rounded-full bg-indigo-500 flex items-center justify-center shrink-0 mt-1"
            >
              <n-icon size="16" class="text-white"><ShirtOutline /></n-icon>
            </div>
            <div class="flex flex-col gap-1 max-w-[85%]">
              <div
                class="bg-[#334155] text-gray-100 rounded-2xl rounded-tl-sm p-3 text-[13.5px] leading-relaxed shadow-sm"
              >
                Xin chao! Chao mung den voi EloraBot. Ban can ho tro ve ao so mi,
                phieu giam gia hay don hang? Hay vao /customer/home de xem san pham.
              </div>
              <span class="text-slate-500 text-[11px] ml-1">10:24</span>
            </div>
          </div>
        </div>

        <!-- Input Area -->
        <div class="p-4 bg-[#1e293b] border-t border-slate-700">
          <div
            class="flex items-center gap-2 bg-[#0f172a] rounded-full p-1 border border-slate-700 shadow-inner"
          >
            <input
              type="text"
              placeholder="Nháº­p cÃ¢u tráº£ lá»i cá»§a báº¡n..."
              class="flex-1 bg-transparent border-none text-sm text-gray-200 px-4 h-9 outline-none placeholder-slate-500"
            />
            <div
              class="w-9 h-9 rounded-full bg-indigo-500/20 hover:bg-indigo-500/40 cursor-pointer flex items-center justify-center transition-colors border border-indigo-500/30 shrink-0 mr-0.5"
            >
              <n-icon size="16" class="text-indigo-400"><SendOutline class="ml-0.5" /></n-icon>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- Bot Chat Button -->
    <div
      @click="isOpen = !isOpen"
      class="flex items-center justify-center w-[54px] h-[54px] bg-indigo-500 text-white rounded-full shadow-[0_8px_20px_rgba(99,102,241,0.3)] cursor-pointer hover:-translate-y-1 hover:scale-105 transition-all relative border-2"
      :class="isOpen ? 'border-indigo-300' : 'border-transparent'"
      title="EloraBot"
    >
      <n-icon
        size="26"
        class="absolute transition-all duration-300 transform"
        :class="isOpen ? 'rotate-90 scale-0 opacity-0' : 'rotate-0 scale-100 opacity-100'"
        ><ShirtOutline
      /></n-icon>
      <n-icon
        size="26"
        class="absolute transition-all duration-300 transform"
        :class="isOpen ? 'rotate-0 scale-100 opacity-100' : '-rotate-90 scale-0 opacity-0'"
        ><CloseOutline
      /></n-icon>
      <div
        v-show="!isOpen"
        class="absolute top-0 right-0 w-3.5 h-3.5 bg-green-400 rounded-full border-2 border-indigo-500"
      ></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ShirtOutline, CloseOutline, SendOutline } from '@vicons/ionicons5'

const isOpen = ref(false)
</script>

<style scoped>
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  transform-origin: bottom right;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: scale(0.9) translateY(20px);
}

.custom-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #475569;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #64748b;
}
</style>

