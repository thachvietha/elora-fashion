<script setup lang="ts">
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NIcon } from 'naive-ui'
import { NewspaperOutline, TimeOutline } from '@vicons/ionicons5'

const news = [
  {
    title: 'Elora Fashion ra mắt bộ sưu tập Thu Đông 2026',
    date: '10/07/2026',
    desc: 'Bộ sưu tập mới nhất với những thiết kế hiện đại, sang trọng, phù hợp cho mọi phong cách thời trang.',
    image: 'https://placehold.co/800x400/f5ecd9/A88148?text=Thu+Dong+2026',
  },
  {
    title: 'Mẹo phối đồ công sở thanh lịch cùng Elora',
    date: '05/07/2026',
    desc: 'Chia sẻ những bí quyết phối đồ công sở tinh tế, giúp bạn tự tin tỏa sáng mỗi ngày.',
    image: 'https://placehold.co/800x400/f5ecd9/A88148?text=Phoi+Do+Cong+So',
  },
  {
    title: 'Ưu đãi đặc biệt - Giảm đến 30% cho hội viên thân thiết',
    date: '28/06/2026',
    desc: 'Tri ân khách hàng thân thiết với chương trình ưu đãi đặc biệt. Cơ hội sắm đồ hiệu với giá tốt nhất.',
    image: 'https://placehold.co/800x400/f5ecd9/A88148?text=Uu+Dai+Hoi+Vien',
  },
  {
    title: 'Xu hướng thời trang nam nữ mới nhất năm 2026',
    date: '20/06/2026',
    desc: 'Cập nhật những xu hướng thời trang đang được giới trẻ yêu thích trong năm nay.',
    image: 'https://placehold.co/800x400/f5ecd9/A88148?text=Xuan+Huong+2026',
  },
]
</script>

<template>
  <CustomerLayout>
    <div class="news-page">
      <div class="page-header">
        <p class="eyebrow">Elora Fashion</p>
        <h1 class="page-title">Tin tức</h1>
        <div class="title-rule">
          <span class="diamond"></span>
          <span class="line"></span>
          <span class="diamond"></span>
        </div>
      </div>

      <div class="news-grid">
        <div v-for="(item, i) in news" :key="i" class="news-card">
          <div class="card-image">
            <img :src="item.image" :alt="item.title" />
          </div>
          <div class="card-body">
            <div class="card-date">
              <NIcon :component="TimeOutline" />
              <span>{{ item.date }}</span>
            </div>
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-desc">{{ item.desc }}</p>
            <a class="card-link">
              <NIcon :component="NewspaperOutline" />
              Đọc thêm
            </a>
          </div>
        </div>
      </div>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.news-page {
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

.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 28px;
}

.news-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  transition: transform 0.3s, box-shadow 0.3s;
}

.news-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(168,129,72,0.12);
}

.card-image img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
}

.card-body {
  padding: 20px 24px 24px;
}

.card-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 10px;
  line-height: 1.4;
}

.card-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 16px;
}

.card-link {
  color: #A88148;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: gap 0.2s;
}

.card-link:hover {
  gap: 10px;
}
</style>
