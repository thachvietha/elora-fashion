# 🎨 Customer UI - Elora Fashion Shop

## 📋 Tổng quan

Giao diện khách hàng cho shop bán áo sơ mi Elora Fashion với thiết kế hiện đại, màu sắc đồng bộ với màn admin (#A88148 - màu vàng nâu/gold).

✨ **ĐÃ CẬP NHẬT:** Sử dụng ảnh thực từ Unsplash thay vì emoji/icon AI

## 🎯 Các trang đã tạo

### 1. **HomePage.vue** - Trang chủ
- ✨ Hero Banner với animation floating cards
- 📦 Danh mục sản phẩm (4 categories)
- 🏆 Sản phẩm nổi bật (8 sản phẩm)
- 🚚 Các tính năng nổi bật (Features)
- 📧 Newsletter subscription
- 📊 Thống kê (5000+ khách hàng, 500+ sản phẩm, 4.9★ đánh giá)

**Route:** `/customer/home`

### 2. **ProductsPage.vue** - Danh sách sản phẩm
- 🔍 Bộ lọc sidebar (Category, Price, Size, Color)
- 📊 Sắp xếp sản phẩm (Popular, Newest, Price, Name)
- 🛍️ Grid 3 cột responsive
- ❤️ Thêm vào yêu thích & giỏ hàng
- 🏷️ Hiển thị discount, tag, rating
- 📄 Breadcrumb navigation

**Route:** `/customer/products`

## 🎨 Components

### **CustomerLayout.vue**
Layout chính bao gồm Header, Main content, Footer

### **CustomerHeader.vue**
- 📱 Top bar: Hotline, Email, Thông báo
- 🏠 Logo Elora Fashion
- 🧭 Navigation menu (Trang chủ, Sản phẩm, Về chúng tôi, Liên hệ)
- 🔍 Search box
- 🛒 Shopping cart với badge số lượng
- 👤 User menu dropdown
- 📱 Mobile responsive menu

### **CustomerFooter.vue**
- ℹ️ Thông tin công ty
- 📖 4 cột thông tin (Về Elora, Hỗ trợ, Danh mục, Liên hệ)
- 📱 Social media links (Facebook, Instagram, Twitter, YouTube)
- 💳 Payment methods
- © Copyright info

## 🎨 Màu sắc chính

```css
Primary Color: #A88148 (Vàng nâu/Gold)
Secondary: #c9a366
Light: #f5ecd9
Text: #1a1a1a
Gray: #666, #999
```

## 🚀 Cách sử dụng

### 1. Truy cập trang chủ khách hàng
```
http://localhost:5173/customer/home
```

### 2. Xem danh sách sản phẩm
```
http://localhost:5173/customer/products
```

### 3. Các tính năng
- ✅ Header sticky khi scroll
- ✅ Responsive design (Desktop, Tablet, Mobile)
- ✅ Hover effects trên products
- ✅ Filter & Sort sản phẩm
- ✅ Add to cart/wishlist
- ✅ Rating display
- ✅ Discount badges

## 📦 Cấu trúc thư mục

```
Client/src/
├── components/customer/
│   ├── CustomerLayout.vue      # Layout chính
│   ├── CustomerHeader.vue      # Header component
│   └── CustomerFooter.vue      # Footer component
└── views/customer/
    ├── HomePage.vue            # Trang chủ
    ├── ProductsPage.vue        # Danh sách sản phẩm
    └── README.md               # File này
```

## 🔧 TODO - Các tính năng có thể mở rộng

- [ ] Chi tiết sản phẩm (ProductDetail.vue)
- [ ] Giỏ hàng (CartPage.vue)
- [ ] Checkout (CheckoutPage.vue)
- [ ] Tài khoản người dùng (ProfilePage.vue)
- [ ] Đơn hàng của tôi (OrdersPage.vue)
- [ ] Yêu thích (WishlistPage.vue)
- [ ] Về chúng tôi (AboutPage.vue)
- [ ] Liên hệ (ContactPage.vue)
- [ ] Đăng nhập/Đăng ký (Auth pages)

## 💡 Tips

1. **Màu sắc:** Luôn sử dụng #A88148 làm màu primary để đồng bộ với admin
2. **Font:** Giữ nguyên font của dự án (đã được config sẵn)
3. **Icons:** Sử dụng @vicons/carbon hoặc icon-park-outline
4. **Components:** Sử dụng Naive UI components (NButton, NIcon, NCard, etc.)
5. **Responsive:** Luôn test trên mobile (breakpoint: 640px, 1024px)

## 🎯 Đặc điểm nổi bật

✨ **Design hiện đại:** Gradient backgrounds, smooth animations
🎨 **Màu sắc đồng bộ:** Theo style admin (#A88148)
📱 **Fully responsive:** Mobile, Tablet, Desktop
⚡ **Performance:** Lightweight components
🎭 **Animations:** Floating cards, hover effects
🛍️ **UX friendly:** Intuitive navigation, clear CTAs

---

Made with ❤️ for Elora Fashion
