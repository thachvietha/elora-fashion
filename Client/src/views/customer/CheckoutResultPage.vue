<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NCard, NIcon, NResult } from 'naive-ui'
import { CheckmarkCircle, CloseCircle, ArrowBack, List } from '@vicons/ionicons5'

const route = useRoute()
const router = useRouter()

const isSuccess = computed(() => {
  return route.query.code === '00'
})

const orderCode = computed(() => {
  return route.query.txnRef || ''
})

const amount = computed(() => {
  const amt = Number(route.query.amount || 0)
  return amt
})

function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val)
}

function goToProducts() {
  router.push('/customer/products')
}

function goToOrders() {
  router.push('/customer/orders')
}
</script>

<template>
  <CustomerLayout>
    <div class="result-container">
      <NCard class="result-card">
        <div v-if="isSuccess" class="result-content">
          <NResult
            status="success"
            title="ĐẶT HÀNG THÀNH CÔNG"
            description="Cảm ơn bạn đã tin tưởng mua sắm tại Elora Fashion. Đơn hàng của bạn đang được chờ xác nhận bởi đội ngũ nhân viên."
          >
            <template #icon>
              <NIcon class="success-icon" :size="72" color="#27ae60">
                <CheckmarkCircle />
              </NIcon>
            </template>
          </NResult>

          <div class="order-details-box">
            <div class="detail-row">
              <span class="label">Mã hóa đơn/Giao dịch:</span>
              <span class="val highlight">{{ orderCode }}</span>
            </div>
            <div class="detail-row" v-if="amount > 0">
              <span class="label">Tổng số tiền thanh toán:</span>
              <span class="val price">{{ formatPrice(amount) }}</span>
            </div>
            <div class="detail-row">
              <span class="label">Trạng thái đơn hàng:</span>
              <span class="val status-pending">Chờ xác nhận</span>
            </div>
          </div>
        </div>

        <div v-else class="result-content">
          <NResult
            status="error"
            title="THANH TOÁN THẤT BẠI"
            description="Giao dịch thanh toán trực tuyến qua cổng VNPay đã bị hủy hoặc gặp lỗi trong quá trình xử lý."
          >
            <template #icon>
              <NIcon class="error-icon" :size="72" color="#e74c3c">
                <CloseCircle />
              </NIcon>
            </template>
          </NResult>

          <div class="order-details-box failed">
            <p>Nếu bạn muốn tiếp tục thanh toán hoặc thay đổi phương thức giao hàng sang COD, xin vui lòng kiểm tra lại giỏ hàng hoặc lịch sử đơn hàng của mình.</p>
          </div>
        </div>

        <div class="result-actions">
          <NButton class="btn-outline" size="medium" @click="goToProducts">
            <template #icon>
              <NIcon><ArrowBack /></NIcon>
            </template>
            Tiếp tục mua sắm
          </NButton>

          <NButton class="btn-primary" size="medium" @click="goToOrders">
            <template #icon>
              <NIcon><List /></NIcon>
            </template>
            Xem lịch sử đơn hàng
          </NButton>
        </div>
      </NCard>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.result-container {
  max-width: 650px;
  margin: 60px auto;
  padding: 0 20px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.result-card {
  border-radius: 16px;
  border: 1px solid #eaeaea;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.05);
  padding: 20px;
}

.result-content {
  text-align: center;
}

.success-icon,
.error-icon {
  margin-bottom: 10px;
  filter: drop-shadow(0 4px 10px rgba(39, 174, 96, 0.15));
}

.error-icon {
  filter: drop-shadow(0 4px 10px rgba(231, 76, 60, 0.15));
}

.order-details-box {
  background: #fcfcfc;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 20px;
  margin: 30px 0;
  text-align: left;
}

.order-details-box.failed {
  text-align: center;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  color: #555;
  border-bottom: 1px dashed #eaeaea;
  padding-bottom: 8px;
}

.detail-row:last-child {
  margin-bottom: 0;
  border-bottom: none;
  padding-bottom: 0;
}

.detail-row .label {
  font-weight: 500;
}

.detail-row .val {
  font-weight: 600;
  color: #1a1a1a;
}

.detail-row .val.highlight {
  color: #A98248;
}

.detail-row .val.price {
  font-size: 16px;
  color: #A98248;
  font-weight: 700;
}

.detail-row .val.status-pending {
  color: #e6a23c;
  background: #fdf6ec;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 10px;
}

@media (max-width: 500px) {
  .result-actions {
    flex-direction: column;
  }
}

.btn-primary {
  background-color: #A98248;
  color: #fff;
  border: none;
  font-weight: 600;
}

.btn-primary:hover {
  background-color: #8f6c38;
}

.btn-outline {
  border: 1.5px solid #A98248;
  color: #A98248;
  background: transparent;
  font-weight: 600;
}

.btn-outline:hover {
  background: #fdfbf7;
}
</style>
