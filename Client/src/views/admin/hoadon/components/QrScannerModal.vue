<script setup lang="ts">
import { ref, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { NModal, NCard, NButton, NIcon, useMessage } from 'naive-ui'
import { CloseOutline, QrCodeOutline, CameraReverseOutline } from '@vicons/ionicons5'
import jsQR from 'jsqr'
import { getHoaDonById } from '@/service/api/admin/hoadon'

const router = useRouter()
const message = useMessage()

const show = ref(false)
const errorMsg = ref('')
const facingMode = ref<'environment' | 'user'>('environment')

const videoRef = ref<HTMLVideoElement | null>(null)
const canvasRef = ref<HTMLCanvasElement | null>(null)

let stream: MediaStream | null = null
let animFrame: number | null = null

// ─── Mở modal ──────────────────────────────────────────────────────────────
function openModal() {
  show.value = true
  errorMsg.value = ''
}

// Gọi sau khi NModal mở xong animation → DOM đã sẵn sàng
async function handleAfterEnter() {
  await nextTick()
  startCamera()
}

// ─── Khởi động camera ──────────────────────────────────────────────────────
async function startCamera() {
  stopStream()
  errorMsg.value = ''

  try {
    stream = await navigator.mediaDevices.getUserMedia({
      video: {
        facingMode: facingMode.value,
        width: { ideal: 1280 },
        height: { ideal: 720 },
      },
      audio: false,
    })

    await nextTick()
    if (!videoRef.value) return

    videoRef.value.srcObject = stream
    await videoRef.value.play()
    tick()
  } catch {
    errorMsg.value = 'Không thể truy cập camera. Vui lòng cấp quyền camera và thử lại.'
  }
}

// ─── Vòng lặp decode ────────────────────────────────────────────────────────
function tick() {
  const video = videoRef.value
  const canvas = canvasRef.value
  if (!video || !canvas) return

  if (video.readyState !== video.HAVE_ENOUGH_DATA) {
    animFrame = requestAnimationFrame(tick)
    return
  }

  const ctx = canvas.getContext('2d')
  if (!ctx) return

  canvas.width = video.videoWidth
  canvas.height = video.videoHeight
  ctx.drawImage(video, 0, 0, canvas.width, canvas.height)

  const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height)
  const code = jsQR(imageData.data, imageData.width, imageData.height, {
    inversionAttempts: 'dontInvert',
  })

  if (code?.data) {
    handleResult(code.data)
    return
  }

  animFrame = requestAnimationFrame(tick)
}

// ─── Xử lý kết quả QR ──────────────────────────────────────────────────────
async function handleResult(rawData: string) {
  stopStream()

  const uuidRegex = /[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/i
  const matched = rawData.match(uuidRegex)
  const idToCheck = matched ? matched[0] : rawData.trim()

  if (!idToCheck) {
    message.error('Không đọc được thông tin hóa đơn từ mã QR này.')
    errorMsg.value = 'Không đọc được thông tin hóa đơn từ mã QR này.'
    return
  }

  try {
    await getHoaDonById(idToCheck)
    message.success('Quét thành công! Đang chuyển hướng...')
    closeModal()
    router.push(`/hoa-don/${idToCheck}`)
  } catch (error: any) {
    message.error(error.message || 'Hóa đơn không tồn tại hoặc đã bị xóa.')
    errorMsg.value = error.message || 'Hóa đơn không tồn tại hoặc đã bị xóa.'
  }
}

// ─── Đổi camera ─────────────────────────────────────────────────────────────
function toggleCamera() {
  facingMode.value = facingMode.value === 'environment' ? 'user' : 'environment'
  startCamera()
}

// ─── Dọn dẹp ────────────────────────────────────────────────────────────────
function stopStream() {
  if (animFrame !== null) {
    cancelAnimationFrame(animFrame)
    animFrame = null
  }
  if (stream) {
    stream.getTracks().forEach((t) => t.stop())
    stream = null
  }
}

function closeModal() {
  stopStream()
  show.value = false
  errorMsg.value = ''
}

onUnmounted(() => stopStream())
defineExpose({ openModal })
</script>

<template>
  <NModal
    v-model:show="show"
    preset="card"
    :mask-closable="true"
    :closable="true"
    title="Quét mã QR hóa đơn"
    style="width: 460px; border-radius: 16px;"
    @after-enter="handleAfterEnter"
    @after-leave="stopStream"
    @close="closeModal"
  >
    <!-- Icon tiêu đề slot -->
    <template #header-extra>
      <NIcon size="20" color="#A88148" style="margin-right:4px"><QrCodeOutline /></NIcon>
    </template>

    <!-- ── Vùng camera ─────────────────────────────────── -->
    <div class="qr-viewport">
      <video ref="videoRef" class="qr-video" muted playsinline />
      <canvas ref="canvasRef" style="display:none" />

      <!-- Overlay khung quét -->
      <div class="qr-overlay">
        <div class="qr-frame">
          <span class="corner tl" />
          <span class="corner tr" />
          <span class="corner bl" />
          <span class="corner br" />
          <div class="scan-line" />
        </div>
      </div>

      <!-- Lỗi camera -->
      <div v-if="errorMsg" class="qr-error">
        <NIcon size="36" color="#ef4444"><CloseOutline /></NIcon>
        <p>{{ errorMsg }}</p>
        <NButton color="#A88148" style="border-radius: 6px; height: 34px; padding: 0 14px; margin-top: 10px;" @click="startCamera">Thử lại</NButton>
      </div>
    </div>

    <!-- ── Gợi ý & nút bấm ─────────────────────────────── -->
    <p class="qr-hint">Hướng camera vào mã QR trên hóa đơn để tự động nhận diện</p>

    <div class="qr-actions">
      <NButton color="#A88148" ghost style="border-radius: 6px; height: 34px; padding: 0 14px;" @click="toggleCamera">
        <template #icon><NIcon><CameraReverseOutline /></NIcon></template>
        Đổi camera
      </NButton>
      <NButton color="#A88148" style="border-radius: 6px; height: 34px; padding: 0 14px;" @click="closeModal">Đóng</NButton>
    </div>
  </NModal>
</template>

<style scoped>
/* ── Viewport ─────────────────────────────────── */
.qr-viewport {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 3;
  background: #111;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 14px;
}

.qr-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* ── Overlay ──────────────────────────────────── */
.qr-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    linear-gradient(to right,
      rgba(0,0,0,.5) 0 calc(50% - 110px),
      transparent    calc(50% - 110px) calc(50% + 110px),
      rgba(0,0,0,.5) calc(50% + 110px) 100%),
    linear-gradient(to bottom,
      rgba(0,0,0,.5) 0 calc(50% - 110px),
      transparent    calc(50% - 110px) calc(50% + 110px),
      rgba(0,0,0,.5) calc(50% + 110px) 100%);
}

.qr-frame {
  position: relative;
  width: 220px;
  height: 220px;
}

/* 4 góc khung */
.corner {
  position: absolute;
  width: 30px;
  height: 30px;
  border-color: #A88148;
  border-style: solid;
}
.corner.tl { top: 0;    left: 0;   border-width: 3px 0 0 3px; border-radius: 5px 0 0 0; }
.corner.tr { top: 0;    right: 0;  border-width: 3px 3px 0 0; border-radius: 0 5px 0 0; }
.corner.bl { bottom: 0; left: 0;   border-width: 0 0 3px 3px; border-radius: 0 0 0 5px; }
.corner.br { bottom: 0; right: 0;  border-width: 0 3px 3px 0; border-radius: 0 0 5px 0; }

/* Dòng quét chạy */
.scan-line {
  position: absolute;
  left: 4px;
  right: 4px;
  height: 2px;
  background: linear-gradient(90deg, transparent, #A88148cc, #A88148, #A88148cc, transparent);
  box-shadow: 0 0 8px #A88148;
  animation: scan 2s ease-in-out infinite;
}
@keyframes scan {
  0%   { top: 4px; }
  50%  { top: calc(100% - 6px); }
  100% { top: 4px; }
}

/* ── Lỗi ──────────────────────────────────────── */
.qr-error {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,.78);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 24px;
  text-align: center;
}
.qr-error p { color: #fca5a5; font-size: 13px; margin: 0; }

/* ── Footer ───────────────────────────────────── */
.qr-hint {
  text-align: center;
  font-size: 13px;
  color: #6b7280;
  margin: 0 0 14px;
}

.qr-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
}
</style>
