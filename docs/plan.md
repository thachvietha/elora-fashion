# 📋 KẾ HOẠCH BÁN HÀNG ONLINE - ELORA FASHION

> **Đồ án tốt nghiệp** | Tech Stack: Vue 3 + Vite + Naive UI + Spring Boot + MySQL
> Ngày tạo: 2026-06-20

---

## 📊 PHẦN 1: PHÂN TÍCH BÁN HÀNG TẠI QUẦY (POS) HIỆN TẠI

### 1.1 Kiến trúc hiện tại

| Layer | Công nghệ | Ghi chú |
|-------|-----------|---------|
| Frontend | Vue 3.5 + Naive UI 2.42 + UnoCSS + TypeScript | Template nova-admin |
| Backend | Spring Boot + JPA/Hibernate | Layered architecture |
| Database | MySQL | Entity-based ORM |
| Thanh toán | Tiền mặt / VNPay / Chuyển khoản | Đã tích hợp |
| Vận chuyển | GHN API | Tính phí tự động |
| QR Code | @zxing/browser + vue-qrcode-reader | Quét mã SP |

### 1.2 Tính năng POS đã có

| # | Tính năng | File chính | Trạng thái |
|---|-----------|-----------|------------|
| 1 | Quản lý hóa đơn chờ (tối đa nhiều tab) | `BanHang.vue` | ✅ Hoàn thành |
| 2 | Chọn/Thêm sản phẩm vào giỏ hàng | `SelectProductModal.vue` | ✅ Hoàn thành |
| 3 | Quét QR thêm sản phẩm | `QrScannerModal.vue` | ✅ Hoàn thành |
| 4 | Tăng/Giảm/Sửa số lượng SP | `BanHang.vue` | ✅ Hoàn thành |
| 5 | Xóa 1 hoặc nhiều SP khỏi giỏ | `BanHang.vue` | ✅ Hoàn thành |
| 6 | Chọn/Thêm mới khách hàng | `SelectCustomerModal.vue`, `AddCustomerModal.vue` | ✅ Hoàn thành |
| 7 | Khách vãng lai | `BanHang.vue` | ✅ Hoàn thành |
| 8 | Gợi ý phiếu giảm giá tốt nhất | API `goi-y-pgg` | ✅ Hoàn thành |
| 9 | Check phiếu/đợt giảm giá trước thanh toán | `BetterVoucherModal.vue`, `InvalidDggModal.vue` | ✅ Hoàn thành |
| 10 | Hỗ trợ giao hàng + tính phí GHN | `EditRecipientModal.vue` | ✅ Hoàn thành |
| 11 | Thanh toán (Tiền mặt / VNPay) | `VNPayModal.vue` | ✅ Hoàn thành |
| 12 | Phân trang giỏ hàng | `BanHang.vue` | ✅ Hoàn thành |

### 1.3 Luồng nghiệp vụ POS

```
Tạo HĐ chờ → Chọn SP (hoặc Quét QR) → Chọn KH (hoặc vãng lai)
→ Áp dụng voucher tự động → Chọn PTTT → Xác nhận thanh toán
→ Check PGG/DGG hợp lệ → Thanh toán thành công → Reset
```

### 1.4 Điểm mạnh cần tái sử dụng cho Online

- ✅ Hệ thống voucher/đợt giảm giá phức tạp → **Tái sử dụng logic backend**
- ✅ Tích hợp GHN vận chuyển → **Tái sử dụng API phí ship**
- ✅ VNPay thanh toán → **Tái sử dụng cho online**
- ✅ Entity đầy đủ (HoaDon, HoaDonChiTiet, KhachHang, DiaChi, PhieuGiamGia...) → **Dùng chung**

---

## 🛒 PHẦN 2: KẾ HOẠCH BÁN HÀNG ONLINE

### 2.1 Tổng quan Header & Menu

```
┌─────────────────────────────────────────────────────┐
│ [Logo]  Trang chủ | Sản phẩm | Tài khoản | 🛒 | 📋 │
└─────────────────────────────────────────────────────┘
```

| Menu | Route | Mô tả |
|------|-------|-------|
| Trang chủ | `/customer/home` | Landing page, banner, SP mới |
| Sản phẩm | `/customer/products` | Danh sách + bộ lọc + tìm kiếm |
| Tài khoản | `/customer/account` | Thông tin cá nhân, địa chỉ |
| Giỏ hàng | `/customer/cart` | Giỏ hàng + checkout |
| Lịch sử đơn | `/customer/orders` | Danh sách + chi tiết đơn |

### 2.2 Công nghệ áp dụng (điểm nhấn ĐATN)

| Công nghệ | Mục đích | Điểm nổi bật |
|-----------|---------|-------------|
| **WebSocket (STOMP)** | Real-time thông báo đơn hàng | Đã có `@stomp/stompjs` trong package.json |
| **Google OAuth 2.0** | Đăng nhập nhanh | Đã có API `login-google` |
| **JWT + Refresh Token** | Xác thực khách hàng | Entity `RefreshToken` đã có |
| **GHN API** | Tính phí + theo dõi vận chuyển | Đã tích hợp sẵn |
| **VNPay** | Thanh toán online | Đã có module `vnpay` |
| **Intersection Observer** | Lazy loading + scroll animation | Đã dùng ở HomePage |
| **Debounce Search** | Tìm kiếm real-time | `@vueuse/core` đã cài |
| **ECharts** | Biểu đồ thống kê đơn hàng | Đã cài `echarts` |
| **Pinia Persisted** | Giỏ hàng persist localStorage | Đã cài `pinia-plugin-persistedstate` |
| **Email OTP** | Xác thực đăng ký/quên MK | Đã có API verify-otp |

---

## 📐 PHẦN 3: CHI TIẾT TỪNG MODULE

### 3.1 Module: Authentication (Đăng nhập/Đăng ký)

**Đã có sẵn backend API** (`/api/customer/auth/*`):
- `POST /register` + `POST /verify-register-otp`
- `POST /login` + `POST /login-google`
- `POST /forgot-password` + `POST /reset-password`

**Cần làm Frontend:**

| # | Task | Component | Ưu tiên |
|---|------|-----------|---------|
| 1 | Trang đăng nhập (email/password + Google) | `Login.vue` | 🔴 Cao |
| 2 | Trang đăng ký + xác thực OTP | `Register.vue` | 🔴 Cao |
| 3 | Quên mật khẩu + reset | `ForgotPassword.vue` | 🟡 TB |
| 4 | Store quản lý auth state | `useCustomerAuth.ts` | 🔴 Cao |
| 5 | Route guard cho trang cần login | `guard.ts` cập nhật | 🔴 Cao |

---

### 3.2 Module: Trang chủ (Cải tiến)

**Đã có:** `HomePage.vue` với hero slideshow, parallax, sản phẩm mới nhất.

**Cần bổ sung:**

| # | Task | Mô tả |
|---|------|-------|
| 1 | Banner khuyến mãi động | Lấy từ đợt giảm giá đang diễn ra |
| 2 | Section "Sản phẩm bán chạy" | API mới: top SP theo số lượng bán |
| 3 | Section "Đợt giảm giá" | Countdown timer cho DGG sắp hết |
| 4 | Section "Voucher nổi bật" | Hiển thị PGG công khai |

---

### 3.3 Module: Sản phẩm

**Đã có:** `ProductsPage.vue` (data hardcode), cần chuyển sang gọi API thực.

| # | Task | Chi tiết | Backend |
|---|------|---------|---------|
| 1 | Danh sách SP từ API | Phân trang, lọc, sắp xếp | API mới `/customer/san-pham` |
| 2 | Bộ lọc nâng cao | Màu sắc, kích cỡ, chất liệu, giá, thương hiệu | Query params |
| 3 | Chi tiết sản phẩm | Gallery ảnh, chọn màu/size, tồn kho, mô tả | API `/customer/san-pham/{id}` |
| 4 | Sản phẩm liên quan | Gợi ý SP cùng danh mục | API mới |
| 5 | Đánh giá sản phẩm | Hiển thị đánh giá từ người mua | Entity mới `DanhGia` |

**API Backend cần tạo:**

```java
// CustomerSanPhamController.java
GET  /api/v1/customer/san-pham              // Danh sách + filter
GET  /api/v1/customer/san-pham/{id}         // Chi tiết SP
GET  /api/v1/customer/san-pham/{id}/reviews // Đánh giá
GET  /api/v1/customer/san-pham/best-seller  // Bán chạy
GET  /api/v1/customer/san-pham/related/{id} // SP liên quan
```

---

### 3.4 Module: Giỏ hàng & Thanh toán

**Tái sử dụng logic từ POS**, nhưng flow khác (khách tự thao tác).

| # | Task | Chi tiết |
|---|------|---------|
| 1 | Giỏ hàng (Pinia store + persist) | Thêm/Xóa/Sửa SL, sync server khi login |
| 2 | Trang giỏ hàng | Bảng SP, tổng tiền, nút thanh toán |
| 3 | Trang thanh toán | Form thông tin, chọn địa chỉ, voucher, PTTT |
| 4 | Chọn/Thêm địa chỉ giao hàng | Tỉnh/Huyện/Xã từ GHN API |
| 5 | Áp dụng mã giảm giá | Input mã + gợi ý voucher tốt nhất |
| 6 | Chọn phương thức vận chuyển | GHN tiêu chuẩn / nhanh |
| 7 | Thanh toán VNPay / COD | Redirect VNPay hoặc COD |
| 8 | Xác nhận đơn hàng | Trang cảm ơn + mã đơn |

**API Backend cần tạo:**

```java
// CustomerGioHangController.java
POST   /api/v1/customer/gio-hang              // Thêm SP
GET    /api/v1/customer/gio-hang              // Lấy giỏ hàng
PATCH  /api/v1/customer/gio-hang/{id}         // Cập nhật SL
DELETE /api/v1/customer/gio-hang/{id}         // Xóa SP

// CustomerCheckoutController.java
POST   /api/v1/customer/checkout              // Đặt hàng
POST   /api/v1/customer/checkout/vnpay        // Tạo URL VNPay
GET    /api/v1/customer/checkout/vnpay-return  // Callback VNPay
POST   /api/v1/customer/voucher/apply         // Áp dụng mã
GET    /api/v1/customer/voucher/suggest        // Gợi ý voucher
```

---

### 3.5 Module: Tài khoản khách hàng

| # | Task | Chi tiết |
|---|------|---------|
| 1 | Thông tin cá nhân | Xem/Sửa họ tên, SĐT, email, avatar |
| 2 | Đổi mật khẩu | Form mật khẩu cũ → mới |
| 3 | Quản lý địa chỉ | CRUD địa chỉ, đặt mặc định |

**API Backend:**

```java
// CustomerAccountController.java
GET    /api/v1/customer/account               // Thông tin cá nhân
PUT    /api/v1/customer/account               // Cập nhật
PATCH  /api/v1/customer/account/password      // Đổi MK
GET    /api/v1/customer/account/addresses     // DS địa chỉ
POST   /api/v1/customer/account/addresses     // Thêm
PUT    /api/v1/customer/account/addresses/{id}// Sửa
DELETE /api/v1/customer/account/addresses/{id}// Xóa
```

---

### 3.6 Module: Lịch sử đơn hàng

| # | Task | Chi tiết |
|---|------|---------|
| 1 | Danh sách đơn hàng | Filter theo trạng thái, phân trang |
| 2 | Chi tiết đơn hàng | Thông tin SP, timeline trạng thái |
| 3 | Hủy đơn hàng | Chỉ khi chưa xác nhận |
| 4 | Đánh giá sau mua | Rating + comment cho từng SP |
| 5 | Theo dõi vận chuyển | Tích hợp tracking GHN |

**Trạng thái đơn hàng (đã có entity):**

```
TAO_MOI → CHO_XAC_NHAN → DA_XAC_NHAN → DANG_GIAO_HANG → DA_GIAO_HANG → DA_HOAN_THANH
                                                                         → DA_HUY
```

**API Backend:**

```java
// CustomerOrderController.java
GET    /api/v1/customer/orders                // DS đơn hàng
GET    /api/v1/customer/orders/{id}           // Chi tiết
PATCH  /api/v1/customer/orders/{id}/cancel    // Hủy đơn
POST   /api/v1/customer/orders/{id}/review    // Đánh giá
GET    /api/v1/customer/orders/{id}/tracking  // Tracking GHN
```

---

### 3.7 Module: Thông báo Real-time (WebSocket)

| # | Task | Chi tiết |
|---|------|---------|
| 1 | WebSocket connection | STOMP client kết nối khi login |
| 2 | Thông báo đơn hàng | Cập nhật trạng thái real-time |
| 3 | Thông báo khuyến mãi | Push voucher mới |
| 4 | Badge thông báo | Số chưa đọc trên header |

---

## 📁 PHẦN 4: CẤU TRÚC THƯ MỤC

### Frontend (Atomic Design)

```
Client/src/
├── components/customer/          # Atoms & Molecules
│   ├── CustomerLayout.vue        # ✅ Đã có
│   ├── CustomerHeader.vue        # ✅ Cần cập nhật menu
│   ├── CustomerFooter.vue        # ✅ Đã có
│   ├── ProductCard.vue           # 🆕 Card sản phẩm tái sử dụng
│   ├── CartDrawer.vue            # 🆕 Mini cart drawer
│   ├── VoucherCard.vue           # 🆕 Card voucher
│   └── OrderStatusBadge.vue      # 🆕 Badge trạng thái
│
├── views/customer/               # Pages (Organisms + Templates)
│   ├── trangchu/HomePage.vue     # ✅ Cần cải tiến
│   ├── sanpham/
│   │   ├── ProductsPage.vue      # 🔄 Cần refactor (gọi API thực)
│   │   └── ProductDetail.vue     # 🆕 Chi tiết SP
│   ├── giohang/
│   │   ├── CartPage.vue          # 🆕 Trang giỏ hàng
│   │   └── CheckoutPage.vue      # 🆕 Trang thanh toán
│   ├── taikhoan/
│   │   ├── AccountLayout.vue     # 🆕 Layout sidebar tài khoản
│   │   ├── Profile.vue           # 🆕 Thông tin cá nhân
│   │   ├── Addresses.vue         # 🆕 Quản lý địa chỉ
│   │   └── ChangePassword.vue    # 🆕 Đổi mật khẩu
│   ├── donhang/
│   │   ├── OrdersPage.vue        # 🆕 Danh sách đơn hàng
│   │   └── OrderDetail.vue       # 🆕 Chi tiết đơn
│   └── auth/
│       ├── Login.vue             # 🆕 Đăng nhập
│       ├── Register.vue          # 🆕 Đăng ký
│       └── ForgotPassword.vue    # 🆕 Quên MK
│
├── store/customer/               # Pinia stores
│   ├── useCustomerAuth.ts        # 🆕 Auth state
│   ├── useCart.ts                # 🆕 Giỏ hàng (persisted)
│   └── useNotification.ts       # 🆕 Thông báo
│
└── service/api/customer/         # API services
    ├── trangchu.ts               # ✅ Đã có
    ├── sanpham.ts                # 🆕 API sản phẩm
    ├── giohang.ts                # 🆕 API giỏ hàng
    ├── checkout.ts               # 🆕 API thanh toán
    ├── account.ts                # 🆕 API tài khoản
    └── orders.ts                 # 🆕 API đơn hàng
```

### Backend

```
Server/src/.../core/customer/
├── controller/
│   ├── CustomerBanHangController.java    # ✅ Đã có (cần mở rộng)
│   ├── CustomerSanPhamController.java    # 🆕
│   ├── CustomerGioHangController.java    # 🆕
│   ├── CustomerCheckoutController.java   # 🆕
│   ├── CustomerAccountController.java    # 🆕
│   └── CustomerOrderController.java      # 🆕
├── dto/
│   ├── request/                          # 🆕 Request DTOs
│   └── response/                         # 🆕 Response DTOs
├── repository/                           # 🆕 JPA Repositories
├── service/
│   ├── impl/                             # 🆕 Service implementations
│   └── ...Service.java                   # 🆕 Service interfaces
└── mapper/                               # 🆕 Entity ↔ DTO mappers
```

---

## 📅 PHẦN 5: LỘ TRÌNH THỰC HIỆN

### Phase 1: Nền tảng (Tuần 1-2) 🔴

| # | Task | Thời gian |
|---|------|-----------|
| 1 | Auth: Login/Register/Google OAuth + JWT | 3 ngày |
| 2 | Cập nhật Header với menu mới | 1 ngày |
| 3 | Route guard cho customer pages | 1 ngày |
| 4 | Pinia stores (auth + cart) | 2 ngày |
| 5 | Cập nhật `MappingConstants.java` | 0.5 ngày |

### Phase 2: Sản phẩm (Tuần 2-3) 🟡

| # | Task | Thời gian |
|---|------|-----------|
| 1 | Backend API sản phẩm (list + detail + filter) | 3 ngày |
| 2 | Refactor `ProductsPage.vue` gọi API thực | 2 ngày |
| 3 | Trang chi tiết sản phẩm | 2 ngày |
| 4 | Component `ProductCard.vue` tái sử dụng | 1 ngày |
| 5 | Cải tiến trang chủ (bán chạy, DGG, voucher) | 2 ngày |

### Phase 3: Giỏ hàng & Thanh toán (Tuần 3-4) 🔴

| # | Task | Thời gian |
|---|------|-----------|
| 1 | Backend API giỏ hàng | 2 ngày |
| 2 | Trang giỏ hàng | 2 ngày |
| 3 | Backend API checkout | 3 ngày |
| 4 | Trang thanh toán (địa chỉ, voucher, PTTT) | 3 ngày |
| 5 | Tích hợp VNPay cho online | 1 ngày |
| 6 | Trang xác nhận đơn hàng | 1 ngày |

### Phase 4: Tài khoản & Đơn hàng (Tuần 4-5) 🟡

| # | Task | Thời gian |
|---|------|-----------|
| 1 | Backend API tài khoản + địa chỉ | 2 ngày |
| 2 | Trang thông tin cá nhân | 1 ngày |
| 3 | Quản lý địa chỉ | 1 ngày |
| 4 | Backend API đơn hàng | 2 ngày |
| 5 | Trang lịch sử đơn hàng | 2 ngày |
| 6 | Trang chi tiết đơn + timeline | 2 ngày |

### Phase 5: Nâng cao (Tuần 5-6) 🟢

| # | Task | Thời gian |
|---|------|-----------|
| 1 | WebSocket thông báo real-time | 2 ngày |
| 2 | Đánh giá sản phẩm sau mua | 2 ngày |
| 3 | Tracking đơn hàng GHN | 1 ngày |
| 4 | Responsive mobile hoàn chỉnh | 2 ngày |
| 5 | SEO + Performance optimization | 1 ngày |
| 6 | Testing + Bug fix | 2 ngày |

---

## 🎯 PHẦN 6: TỔNG KẾT

### Thống kê công việc

| Hạng mục | Số file mới | Số file sửa |
|----------|------------|-------------|
| Frontend Views | ~12 | ~3 |
| Frontend Components | ~5 | ~1 |
| Frontend Stores | ~3 | 0 |
| Frontend API Services | ~5 | ~1 |
| Frontend Router | 0 | ~2 |
| Backend Controllers | ~5 | ~1 |
| Backend Services | ~5 | 0 |
| Backend Repositories | ~5 | 0 |
| Backend DTOs | ~15 | 0 |
| **Tổng** | **~55** | **~8** |

### Tổng thời gian ước tính: **5-6 tuần**

### Điểm nhấn công nghệ cho ĐATN

1. **Real-time WebSocket** - Thông báo đơn hàng tức thì
2. **Google OAuth 2.0** - Đăng nhập tiện lợi
3. **VNPay Payment Gateway** - Thanh toán trực tuyến
4. **GHN Shipping API** - Tính phí + tracking tự động
5. **JWT + Refresh Token** - Bảo mật xác thực
6. **Pinia Persisted State** - Giỏ hàng không mất khi F5
7. **Intersection Observer** - Lazy load + scroll animation
8. **Email OTP Verification** - Xác thực đăng ký
9. **QR Code Scanner** - Quét mã sản phẩm (POS)
10. **SonarQube** - Kiểm tra chất lượng code
