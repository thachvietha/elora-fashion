# 📸 Hướng Dẫn Thay Ảnh Sản Phẩm

## 🎯 Cấu trúc thư mục ảnh

```
Client/
└── public/
    └── images/
        ├── hero.jpg (1920x900px)
        ├── category-men.jpg (800x600px)
        ├── category-women.jpg (800x600px)
        └── products/
            ├── product-1-main.jpg (400x500px)
            ├── product-1-hover.jpg (400x500px)
            ├── product-2-main.jpg
            ├── product-2-hover.jpg
            └── ...
```

## 📝 Cách thay ảnh trong code

### 1. Hero Banner
**File:** `Client/src/views/customer/HomePage.vue`  
**Dòng:** ~72

```vue
<img src="/images/hero.jpg" alt="Hero" />
```

### 2. Collection Banners
**Dòng:** ~82-92

```vue
<!-- Áo Sơ Mi Nam -->
<img src="/images/category-men.jpg" alt="Áo Sơ Mi Nam" />

<!-- Áo Sơ Mi Nữ -->
<img src="/images/category-women.jpg" alt="Áo Sơ Mi Nữ" />
```

### 3. Products
**Dòng:** ~11-90

```javascript
const products = ref([
  {
    id: 1,
    name: 'Áo Sơ Mi Oxford Trắng',
    price: 450000,
    originalPrice: 600000,
    images: [
      '/images/products/product-1-main.jpg',  // Ảnh chính
      '/images/products/product-1-hover.jpg', // Ảnh hover
    ],
  },
  // Tiếp tục cho các sản phẩm khác...
])
```

## 📏 Kích thước ảnh khuyến nghị

| Vị trí | Kích thước | Tỷ lệ | Ghi chú |
|--------|-----------|-------|---------|
| Hero Banner | 1920x900px | 16:9 | Fullscreen, nên dùng ảnh chất lượng cao |
| Collection Banner | 800x600px | 4:3 | Ảnh ngang, rõ nét |
| Product Main/Hover | 400x500px | 4:5 | Ảnh dọc, focus vào sản phẩm |

## 🎨 Tips chụp/chọn ảnh

### Hero Banner
- Chụp fullbody hoặc lifestyle
- Nền sáng, thoáng
- Người mẫu mặc áo sơ mi đẹp
- Ánh sáng tự nhiên

### Product Images
- Nền trắng hoặc xám nhạt
- Chụp thẳng, không nghiêng
- 2 ảnh: 1 mặt trước, 1 góc nghiêng/detail
- Focus sharp, không mờ

## 🚀 Cách upload ảnh

### Bước 1: Tạo thư mục
```bash
mkdir Client\public\images
mkdir Client\public\images\products
```

### Bước 2: Copy ảnh vào
- Copy file ảnh vào `Client/public/images/`
- Đặt tên theo qui ước: `product-1-main.jpg`, `product-1-hover.jpg`

### Bước 3: Update code
Sửa trong file `HomePage.vue` như hướng dẫn ở trên

### Bước 4: Test
Refresh trang để kiểm tra

## 🌐 Hoặc dùng CDN/Cloud

Nếu có nhiều ảnh, nên upload lên:
- **Cloudinary** (free 25GB)
- **ImgBB** (free unlimited)
- **AWS S3** (trả phí)

Rồi dùng URL:
```javascript
images: [
  'https://res.cloudinary.com/your-account/image/upload/product-1.jpg',
  'https://res.cloudinary.com/your-account/image/upload/product-1-alt.jpg',
]
```

## ✅ Checklist

- [ ] Tạo thư mục `public/images/` và `public/images/products/`
- [ ] Chụp/tìm 1 ảnh hero (1920x900px)
- [ ] Chụp/tìm 2 ảnh category banners (800x600px mỗi ảnh)
- [ ] Chụp/tìm 16 ảnh products (8 products x 2 ảnh = 16 ảnh)
- [ ] Copy tất cả ảnh vào thư mục tương ứng
- [ ] Update paths trong `HomePage.vue`
- [ ] Test trên browser

---

**Lưu ý:** Placeholder hiện tại chỉ để xem layout và hiệu ứng. Thay bằng ảnh thật để có UI đẹp hoàn chỉnh!
