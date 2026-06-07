<script setup lang="ts">
import { NIcon } from 'naive-ui'
import { LogoFacebook, LogoInstagram, LogoTwitter, LogoYoutube } from '@vicons/ionicons5'
import logoImage from '@/assets/logo_datn.png'

const footerSections = [
  {
    title: 'VỀ ELORA FASHION',
    links: [
      { label: 'Giới thiệu', url: '#' },
      { label: 'Câu chuyện thương hiệu', url: '#' },
      { label: 'Tuyển dụng', url: '#' },
      { label: 'Liên hệ', url: '#' },
    ],
  },
  {
    title: 'HỖ TRỢ KHÁCH HÀNG',
    links: [
      { label: 'Hướng dẫn mua hàng', url: '#' },
      { label: 'Chính sách đổi trả', url: '#' },
      { label: 'Chính sách bảo mật', url: '#' },
      { label: 'Câu hỏi thường gặp', url: '#' },
    ],
  },
  {
    title: 'DANH MỤC',
    links: [
      { label: 'Áo sơ mi nam', url: '#' },
      { label: 'Áo sơ mi nữ', url: '#' },
      { label: 'Áo sơ mi công sở', url: '#' },
      { label: 'Bộ sưu tập mới', url: '#' },
    ],
  },
]

const socialLinks = [
  { icon: LogoFacebook, url: '#', color: '#1877f2' },
  { icon: LogoInstagram, url: '#', color: '#e4405f' },
  { icon: LogoTwitter, url: '#', color: '#1da1f2' },
  { icon: LogoYoutube, url: '#', color: '#ff0000' },
]
</script>

<template>
  <footer class="customer-footer">
    <div class="footer-main">
      <div class="container">
        <div class="footer-grid">
          <!-- Company Info -->
          <div class="footer-col company-info">
            <div class="footer-logo">
              <img :src="logoImage" alt="Elora Fashion" class="footer-logo-img" />
            </div>
            <p class="company-desc">
              Thời trang áo sơ mi cao cấp, phong cách hiện đại, 
              chất liệu tốt nhất cho người Việt.
            </p>
            <div class="social-links">
              <a
                v-for="(social, index) in socialLinks"
                :key="index"
                :href="social.url"
                class="social-link"
                target="_blank"
              >
                <NIcon :component="social.icon" :size="20" />
              </a>
            </div>
          </div>

          <!-- Footer Sections -->
          <div
            v-for="(section, index) in footerSections"
            :key="index"
            class="footer-col"
          >
            <h3 class="footer-title">{{ section.title }}</h3>
            <ul class="footer-links">
              <li v-for="(link, linkIndex) in section.links" :key="linkIndex">
                <a :href="link.url" class="footer-link">{{ link.label }}</a>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>

    <!-- Footer Bottom -->
    <div class="footer-bottom">
      <div class="container">
        <div class="footer-bottom-content">
          <p class="copyright">
            © 2026 Elora Fashion. Tất cả quyền được bảo lưu.
          </p>
        </div>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.customer-footer {
  background: linear-gradient(135deg, #A88148 0%, #8a6a3a 100%);
  color: white;
}

.footer-main {
  padding: 64px 0 48px;
}

.container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.footer-grid {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 48px;
}

.footer-col {
  display: flex;
  flex-direction: column;
}

.company-info {
  max-width: 320px;
}

.footer-logo {
  margin-bottom: 16px;
}

.footer-logo-img {
  height: 60px;
  width: auto;
  /* Remove white filter to show original gold logo */
  transition: transform 0.3s;
}

.footer-logo:hover .footer-logo-img {
  transform: scale(1.05);
}

.company-desc {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
}

.social-links {
  display: flex;
  gap: 12px;
}

.social-link {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  transition: all 0.3s;
}

.social-link:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-3px);
}

.footer-title {
  font-size: 15px;
  font-weight: 700;
  color: white;
  margin-bottom: 20px;
  letter-spacing: 0.5px;
  position: relative;
  padding-bottom: 12px;
}

.footer-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 40px;
  height: 2px;
  background: white;
  transition: width 0.3s;
}

.footer-col:hover .footer-title::after {
  width: 60px;
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.footer-link {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  transition: all 0.2s;
  display: inline-block;
}

.footer-link:hover {
  color: white;
  padding-left: 4px;
}

.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding: 24px 0;
}

.footer-bottom-content {
  display: flex;
  justify-content: center;
  align-items: center;
}

.copyright {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  margin: 0;
}

@media (max-width: 1024px) {
  .footer-grid {
    grid-template-columns: 1fr 1fr;
    gap: 32px;
  }

  .company-info {
    max-width: 100%;
  }
}

@media (max-width: 640px) {
  .footer-main {
    padding: 48px 0 32px;
  }

  .footer-grid {
    grid-template-columns: 1fr;
    gap: 32px;
  }

  .footer-bottom-content {
    text-align: center;
  }
}
</style>
