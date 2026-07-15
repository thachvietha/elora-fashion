<script setup lang="ts">
import { ref } from 'vue'
import { NModal, NButton, NIcon, useMessage } from 'naive-ui'
import { xacNhanDaXemKetCa } from '@/service/api/admin/giaoca'
import type { GiaoCaResponse } from '@/service/api/admin/giaoca'
import dayjs from 'dayjs'

const props = defineProps<{
  show: boolean
  shiftData: GiaoCaResponse | null
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'acknowledged'): void
}>()

const message = useMessage()
const acknowledging = ref(false)

const fmtVND = (val: number | null | undefined) =>
  new Intl.NumberFormat('vi-VN').format(val ?? 0) + ' ₫'

const fmtDateTime = (val: string | null | undefined) => {
  if (!val) return '---'
  return dayjs(val).format('HH:mm DD/MM/YYYY')
}

const handleClose = async () => {
  if (!props.shiftData?.id) return
  acknowledging.value = true
  try {
    await xacNhanDaXemKetCa(props.shiftData.id)
    emit('acknowledged')
    emit('update:show', false)
  } catch (error) {
    message.error('Có lỗi xảy ra khi xác nhận!')
  } finally {
    acknowledging.value = false
  }
}
</script>

<template>
  <NModal
    :show="show"
    @update:show="() => {}"
    :mask-closable="false"
    :closable="false"
    :close-on-esc="false"
    transform-origin="center"
  >
    <div class="custom-modal-content">
      <!-- Header -->
      <div class="modal-header">
        <div class="icon-wrapper">
          <NIcon size="36" color="#fff">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512">
              <path fill="currentColor" d="M256 512A256 256 0 1 0 256 0a256 256 0 1 0 0 512zM369 209L241 337c-9.4 9.4-24.6 9.4-33.9 0l-64-64c-9.4-9.4-9.4-24.6 0-33.9s24.6-9.4 33.9 0l47 47L335 175c9.4-9.4 24.6-9.4 33.9 0s9.4 24.6 0 33.9z"/>
            </svg>
          </NIcon>
        </div>
        <h2 class="title">Ca Làm Việc Đã Kết Thúc</h2>
        <p class="subtitle">Hệ thống đã tự động kết ca của bạn</p>
      </div>

      <!-- Body -->
      <div class="modal-body" v-if="shiftData">
        <div class="info-grid">
          <div class="info-item">
            <span class="label">Nhân viên:</span>
            <span class="value">{{ shiftData.hoVaTenNhanVien }} <span style="opacity:0.6;font-size:12px">({{ shiftData.maNhanVien }})</span></span>
          </div>
          <div class="info-item">
            <span class="label">Ca làm:</span>
            <span class="value">{{ shiftData.tenCaLam || 'Ca Tự Do' }}</span>
          </div>
          <div class="info-item">
            <span class="label">Thời gian:</span>
            <span class="value">{{ fmtDateTime(shiftData.thoiGianNhanCa) }} - {{ fmtDateTime(shiftData.thoiGianKetThucCa) }}</span>
          </div>
        </div>

        <div class="revenue-section">
          <h3 class="revenue-title">TỔNG DOANH THU CA</h3>
          <div class="total-amount">
            {{ fmtVND(shiftData.doanhThuTamTinh) }}
          </div>
          
          <div class="revenue-details">
            <div class="detail-row">
              <span class="detail-label">Tiền mặt (Khách trả)</span>
              <span class="detail-value">{{ fmtVND(shiftData.tongTienMat) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">Chuyển khoản</span>
              <span class="detail-value">{{ fmtVND(shiftData.tongTienChuyenKhoan) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">Hoàn tiền</span>
              <span class="detail-value error">{{ fmtVND(shiftData.tongTienHoan) }}</span>
            </div>
          </div>
        </div>

        <div class="action-wrapper">
          <NButton
            type="primary"
            color="#A88148"
            size="large"
            block
            :loading="acknowledging"
            @click="handleClose"
            class="submit-btn"
          >
            Đã Xem & Đóng Lại
          </NButton>
        </div>
      </div>
    </div>
  </NModal>
</template>

<style scoped>
.custom-modal-content {
  width: 440px;
  background: #ffffff;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  animation: modalPop 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes modalPop {
  0% { transform: scale(0.85) translateY(20px); opacity: 0; }
  100% { transform: scale(1) translateY(0); opacity: 1; }
}

.modal-header {
  background: linear-gradient(135deg, #B58D54 0%, #8c6a3b 100%);
  padding: 32px 24px 24px;
  text-align: center;
  color: white;
  position: relative;
}

.icon-wrapper {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
  border: 2px solid rgba(255,255,255,0.4);
}

.title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 0.5px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  opacity: 0.9;
  font-weight: 400;
}

.modal-body {
  padding: 24px 28px 28px;
}

.info-grid {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 24px;
  background: #f8fafc;
  padding: 16px 20px;
  border-radius: 14px;
  border: 1px solid #f1f5f9;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.info-item .label {
  color: #64748b;
  font-weight: 500;
}

.info-item .value {
  color: #1e293b;
  font-weight: 600;
}

.revenue-section {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 24px;
  text-align: center;
  margin-bottom: 24px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05), 0 2px 4px -1px rgba(0,0,0,0.03);
}

.revenue-title {
  font-size: 12px;
  color: #64748b;
  letter-spacing: 1.5px;
  margin: 0 0 12px;
  font-weight: 700;
}

.total-amount {
  font-size: 34px;
  font-weight: 800;
  color: #10b981;
  margin-bottom: 24px;
  text-shadow: 0 2px 10px rgba(16, 185, 129, 0.15);
}

.revenue-details {
  border-top: 1px dashed #cbd5e1;
  padding-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  align-items: center;
}

.detail-label {
  color: #64748b;
  font-weight: 500;
}

.detail-value {
  font-weight: 700;
  color: #334155;
  font-size: 15px;
}

.detail-value.error {
  color: #ef4444;
}

.action-wrapper {
  margin-top: 10px;
}

.submit-btn {
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  height: 52px;
  box-shadow: 0 8px 20px -6px rgba(168, 129, 72, 0.5);
  transition: all 0.2s ease;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px -6px rgba(168, 129, 72, 0.6);
}
</style>
