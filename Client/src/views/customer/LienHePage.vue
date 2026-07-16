<script setup lang="ts">
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NIcon, NButton, NInput } from 'naive-ui'
import {
  MapOutline,
  CallOutline,
  MailOutline,
  TimeOutline,
  SendOutline,
} from '@vicons/ionicons5'
</script>

<template>
  <CustomerLayout>
    <div class="contact-page">
      <div class="page-header">
        <p class="eyebrow">Liên hệ</p>
        <h1 class="page-title">Elora Fashion</h1>
        <div class="title-rule">
          <span class="diamond"></span>
          <span class="line"></span>
          <span class="diamond"></span>
        </div>
      </div>

      <div class="contact-grid">
        <div class="contact-info">
          <h3 class="info-title">Thông tin liên hệ</h3>

          <div class="info-item">
            <div class="info-icon"><NIcon :component="MapOutline" /></div>
            <div>
              <div class="info-label">Địa chỉ</div>
              <div class="info-value">123 Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh</div>
            </div>
          </div>

          <div class="info-item">
            <div class="info-icon"><NIcon :component="CallOutline" /></div>
            <div>
              <div class="info-label">Điện thoại</div>
              <div class="info-value">1900 1234 56</div>
            </div>
          </div>

          <div class="info-item">
            <div class="info-icon"><NIcon :component="MailOutline" /></div>
            <div>
              <div class="info-label">Email</div>
              <div class="info-value">info@elora-fashion.com</div>
            </div>
          </div>

          <div class="info-item">
            <div class="info-icon"><NIcon :component="TimeOutline" /></div>
            <div>
              <div class="info-label">Giờ làm việc</div>
              <div class="info-value">Thứ 2 - Thứ 7: 08:00 - 21:00</div>
            </div>
          </div>
        </div>

        <div class="contact-form">
          <h3 class="form-title">Gửi tin nhắn cho chúng tôi</h3>
          <div class="form-group">
            <label>Họ và tên</label>
            <NInput placeholder="Nhập họ tên của bạn" size="large" />
          </div>
          <div class="form-group">
            <label>Email</label>
            <NInput placeholder="Nhập email của bạn" size="large" />
          </div>
          <div class="form-group">
            <label>Nội dung</label>
            <NInput type="textarea" placeholder="Nhập nội dung tin nhắn..." size="large" :rows="5" />
          </div>
          <NButton class="submit-btn" size="large">
            <template #icon><NIcon :component="SendOutline" /></template>
            Gửi tin nhắn
          </NButton>
        </div>
      </div>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.contact-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 48px 20px 80px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.page-header {
  text-align: center;
  margin-bottom: 48px;
}

.eyebrow {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 3px;
  text-transform: uppercase;
  color: #A88148;
  margin-bottom: 12px;
}

.page-title {
  font-size: 32px;
  font-weight: 300;
  letter-spacing: 1px;
  color: #1a1a1a;
}

.title-rule {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
}

.diamond {
  width: 6px;
  height: 6px;
  background: #A88148;
  transform: rotate(45deg);
}

.line {
  width: 60px;
  height: 1px;
  background: #e5e7eb;
}

.contact-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 48px;
  align-items: start;
}

.contact-info {
  background: #faf8f5;
  border-radius: 16px;
  padding: 32px;
}

.info-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 28px;
}

.info-item {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.info-icon {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: #f5ecd9;
  color: #A88148;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.info-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.info-value {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.contact-form {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.form-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #555;
  margin-bottom: 6px;
}

.submit-btn {
  width: 100%;
  background: #A88148 !important;
  color: #fff !important;
  border: none !important;
  border-radius: 8px;
}

.submit-btn:hover {
  background: #8f6d3a !important;
}
</style>
