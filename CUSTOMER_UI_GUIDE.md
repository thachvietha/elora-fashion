# 🎨 Hướng Dẫn Sử Dụng Customer UI - Elora Fashion

## 🚀 Cách Truy Cập

### 1. Khởi động dự án
```bash
cd Client
npm install
npm run dev
```

### 2. Truy cập các trang

#### 🏠 **Trang chủ khách hàng**
```
http://localhost:5173/customer/home
```

#### 🛍️ **Trang sản phẩm**
```
http://localhost:5173/customer/products
```

## 🎨 Thiết Kế & Màu Sắc

### Màu chủ đạo (đồng bộ với Admin):
- **Primary:** `#A88148` (Vàng nâu/Gold)
- **Secondary:** `#c9a366`
- **Light Background:** `#f5ecd9`
- **White:** `#ffffff`
- **Text Dark:** `#1a1a1a`
- **Text Gray:** `#666`, `#999`

### Typography:
- **Hero Title:** 56px, Font-weight: 800
- **Section Title:** 42px, Font-weight: 800
- **Product Name:** 16px, Font-weight: 600
- **Body Text:** 14-18px

## 📦 Các Component Đã Tạo

### 1. **CustomerLayout.vue**
Layout wrapper bao gồm Header, Main Content, và Footer

**Vị trí:** `/src/components/customer/CustomerLayout.vue`

**Sử dụng:**
```vue
<template>
  <CustomerLayout>
    <div>Nội dung trang của bạn</div>
  </CustomerLayout>
</template>

<script setup lang="ts">
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
</script>
```

---

### 2. **CustomerHeader.vue**
Header với logo, menu, search, cart, user menu

**Đặc điểm:**
- ✅ Sticky header khi scroll
- ✅ Top bar thông báo
- ✅ Logo Elora Fashion với animation
- ✅ Navigation menu (Desktop & Mobile)
- ✅ Search box
- ✅ Shopping cart badge
- ✅ User dropdown menu
- ✅ Responsive hamburger menu

**Vị trí:** `/src/components/customer/CustomerHeader.vue`

---

### 3. **CustomerFooter.vue**
Footer đầy đủ thông tin

**Bao gồm:**
- ✅ Logo & giới thiệu công ty
- ✅ 4 cột thông tin (Về Elora, Hỗ trợ, Danh mục, Liên hệ)
- ✅ Social media links
- ✅ Payment methods
- ✅ Copyright

**Vị trí:** `/src/components/customer/CustomerFooter.vue`

---

### 4. **HomePage.vue**
Trang chủ với đầy đủ sections

**Sections:**
1. **Hero Banner**
   - Animation floating cards
   - Call-to-action buttons
   - Thống kê (5000+ khách hàng, 500+ sản phẩm, 4.9★)

2. **Categories Section**
   - 4 danh mục sản phẩm
   - Hover effects
   - Icon lớn đẹp mắt

3. **Featured Products**
   - Grid 4 cột (responsive)
   - 8 sản phẩm nổi bật
   - Discount badges
   - Rating stars
   - Quick actions (Add to cart, Wishlist)

4. **Features Section**
   - 4 tính năng nổi bật
   - Icon emoji lớn
   - Giao hàng, Đổi trả, Thanh toán, Chất lượng

5. **Newsletter Section**
   - Email subscription
   - Gradient background

**Vị trí:** `/src/views/customer/HomePage.vue`

---

### 5. **ProductsPage.vue**
Trang danh sách sản phẩm với filter

**Tính năng:**
1. **Breadcrumb Navigation**
   - Trang chủ / Sản phẩm

2. **Sidebar Filters**
   - Danh mục (Checkbox)
   - Khoảng giá (Slider)
   - Kích cỡ (S, M, L, XL, XXL)
   - Màu sắc (Color swatches)
   - Reset filters button

3. **Toolbar**
   - Số lượng kết quả
   - Sort dropdown (Popular, Newest, Price, Name)

4. **Products Grid**
   - Grid 3 cột (responsive)
   - 12 sản phẩm mẫu
   - Hover animations
   - Quick actions

5. **Empty State**
   - Hiển thị khi không có kết quả

**Vị trí:** `/src/views/customer/ProductsPage.vue`

---

## 🎯 Tính Năng Nổi Bật

### ✨ **Animations**
- Floating cards animation (`@keyframes float`)
- Hover lift effect (translateY)
- Scale transform on hover
- Smooth transitions (0.2s - 0.3s)

### 📱 **Responsive Design**
```css
/* Breakpoints */
@media (max-width: 1024px) { /* Tablet */ }
@media (max-width: 640px)  { /* Mobile */ }
```

- Desktop: Full layout
- Tablet: 2 columns grid
- Mobile: 1 column, hamburger menu

### 🎨 **Gradient Effects**
```css
background: linear-gradient(135deg, #A88148 0%, #c9a366 100%)
```

### 🖱️ **Interactive Elements**
- Hover effects trên products
- Active states trên filters
- Button animations
- Icon transitions

---

## 📊 Dữ Liệu Mẫu

### Products Data Structure:
```typescript
{
  id: number
  name: string
  price: number
  originalPrice: number
  image: string (emoji)
  rating: number (0-5)
  reviews: number
  discount: string (e.g., "-25%")
  tag: string ("Hot", "Mới", "Bán chạy", "Yêu thích")
  category: string ("men", "women", "office", "casual")
}
```

---

## 🛠️ Customization

### Thay đổi màu sắc:
Tìm và thay thế `#A88148` bằng màu mới trong tất cả các file

### Thêm sản phẩm:
Cập nhật array `products` trong `HomePage.vue` hoặc `ProductsPage.vue`

### Thêm category:
Cập nhật array `categories` với structure:
```typescript
{
  name: string
  image: string (emoji)
  count: number
  color: string (hex color)
}
```

---

## 🚧 TODO - Các Trang Cần Phát Triển

- [ ] **ProductDetail.vue** - Chi tiết sản phẩm
  - Image gallery
  - Size/Color selector
  - Add to cart form
  - Reviews & Rating
  - Related products

- [ ] **CartPage.vue** - Giỏ hàng
  - Product list
  - Quantity controls
  - Coupon input
  - Price summary
  - Checkout button

- [ ] **CheckoutPage.vue** - Thanh toán
  - Shipping form
  - Payment method
  - Order summary
  - Place order

- [ ] **ProfilePage.vue** - Tài khoản
  - Personal info
  - Address book
  - Change password

- [ ] **OrdersPage.vue** - Đơn hàng
  - Order history
  - Order status
  - Order details

- [ ] **WishlistPage.vue** - Yêu thích
  - Saved products
  - Move to cart

- [ ] **AboutPage.vue** - Về chúng tôi
- [ ] **ContactPage.vue** - Liên hệ

---

## 🎓 Best Practices

### 1. **Sử dụng Naive UI Components**
```vue
import { NButton, NIcon, NCard, NTag } from 'naive-ui'
```

### 2. **Icons từ @vicons**
```vue
import { ShoppingCart, Heart, Search } from '@vicons/carbon'
```

### 3. **Format giá VNĐ**
```typescript
function formatPrice(price: number) {
  return price.toLocaleString('vi-VN') + 'đ'
}
```

### 4. **Thông báo**
```typescript
window.$message.success('Đã thêm vào giỏ hàng')
window.$message.error('Có lỗi xảy ra')
```

### 5. **Navigation**
```typescript
import { useRouter } from 'vue-router'
const router = useRouter()
router.push('/customer/products')
```

---

## 🎨 Style Guidelines

### Spacing:
- **Section padding:** `80px 0` (desktop), `48px 0` (mobile)
- **Card padding:** `20px - 32px`
- **Gap between items:** `24px - 32px`

### Border Radius:
- **Cards:** `12px - 20px`
- **Buttons:** `8px - 12px`
- **Badges:** `24px` (rounded-full)

### Shadows:
```css
/* Light shadow */
box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

/* Medium shadow */
box-shadow: 0 8px 24px rgba(168, 129, 72, 0.3);

/* Hover shadow */
box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
```

---

## 📸 Screenshots Mô Tả

### 🏠 Trang Chủ
- Hero banner với floating cards animation
- 4 categories grid với icon lớn
- 8 featured products grid
- 4 features section
- Newsletter section với gradient background

### 🛍️ Trang Sản Phẩm
- Sidebar filters (Category, Price, Size, Color)
- Toolbar với sort options
- Products grid 3 cột
- Breadcrumb navigation

---

## 💡 Tips & Tricks

1. **Performance:**
   - Sử dụng `computed` cho filtered data
   - Lazy load images (nếu có ảnh thật)
   - Debounce search input

2. **UX:**
   - Hiển thị loading state
   - Empty state messages
   - Success/Error notifications
   - Smooth transitions

3. **SEO:**
   - Sử dụng semantic HTML
   - Alt text cho images
   - Meta tags cho mỗi page

4. **Accessibility:**
   - Keyboard navigation
   - ARIA labels
   - Color contrast
   - Focus states

---

## 📞 Support

Nếu cần hỗ trợ hoặc có câu hỏi, vui lòng liên hệ team dev.

---

Made with ❤️ by Kiro AI for **Elora Fashion**

🎨 **Design:** Modern, Clean, Professional  
⚡ **Tech Stack:** Vue 3 + TypeScript + Naive UI  
🎯 **Color Theme:** #A88148 (Gold/Tan)  
📱 **Responsive:** Mobile, Tablet, Desktop
