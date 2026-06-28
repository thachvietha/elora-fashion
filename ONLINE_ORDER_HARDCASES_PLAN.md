# Plan: Xử lý Case Khó — Bán Hàng Online

> Phiên bản: 1.0 — 2026-06-26  
> Dự án: Elora Fashion DATN

---

## 0. Kết quả kiểm tra hiện trạng

| # | Case khó | Trạng thái | Ghi chú |
|---|----------|-----------|---------|
| 1 | Hủy đơn hàng (kiểm tra trạng thái CHỜ XÁC NHẬN) | ✅ EXISTS | Có rồi, hoạt động đúng |
| 2 | Minimum 1 sản phẩm trong đơn | ✅ EXISTS | Enforced cả UI + backend |
| 3 | Gợi ý voucher tốt nhất | ✅ EXISTS | Auto-apply tại checkout |
| 4 | Validate voucher + promotion trước checkout | ✅ EXISTS | Re-validate real-time |
| 5 | Hủy đơn — ghi lịch sử AI làm gì | ✅ DONE | `tenNguoiThucHien` + `loaiNguoiThucHien` — timeline hiện đúng actor |
| 6 | Phân biệt COD vs chuyển khoản | ✅ DONE | `kiemTraQuyenSua()` guard — chỉ COD + CHỜ XÁC NHẬN mới sửa được |
| 7 | VNPay thất bại → thanh toán lại | ✅ DONE | Endpoint + nút retry ở `CheckoutResultPage` + `OrderDetailPage` |
| 8 | Hoàn tiền khi hủy đơn chuyển khoản | ⚠️ PARTIAL | Admin đánh dấu được nhưng **không gọi API hoàn tiền VNPay** |
| 9 | Giá sản phẩm thay đổi trong giỏ hàng | ✅ DONE | `giaBanKhiThem` snapshot + cảnh báo vàng ở `CartPage` + `CheckoutPage` |
| 10 | Sửa thông tin giao hàng sau khi đặt | ✅ DONE | Endpoint + inline edit form trong `OrderDetailPage` (COD + CHỜ XÁC NHẬN) |
| 11 | Sửa số lượng sản phẩm trong đơn đã đặt | ✅ DONE | Endpoint + editable qty + xóa dòng + recalc tổng tiền (COD + CHỜ XÁC NHẬN) |
| 12 | Audit trail thay đổi giá (bản ghi mới + dòng vàng) | ❌ MISSING | Mutation trực tiếp, không lưu lịch sử |

---

## 1. FIX: LichSuHoaDon — Thêm actor (ai làm gì)

### Vấn đề
`LichSuHoaDon` chỉ lưu `hanhDong` + `ghiChu` + `thoiGianHanhDong`. Không biết **admin nào** hay **khách hàng nào** thực hiện hành động.

### Thay đổi

#### 1.1 Entity `LichSuHoaDon.java` — thêm 2 cột nullable

```java
@Column(name = "khach_hang_id")
private String khachHangId;   // null nếu admin làm

@Column(name = "nhan_vien_id")
private String nhanVienId;    // null nếu khách làm

@Column(name = "ten_nguoi_thuc_hien")
private String tenNguoiThucHien;  // tên hiển thị, denormalized
```

> Dùng String thay vì FK để tránh vỡ cascade khi xóa user. Denormalize tên để query nhanh.

#### 1.2 DB (Hibernate tự tạo qua ddl-auto=update)

```sql
ALTER TABLE lich_su_hoa_don
  ADD COLUMN khach_hang_id     VARCHAR(36),
  ADD COLUMN nhan_vien_id      VARCHAR(36),
  ADD COLUMN ten_nguoi_thuc_hien VARCHAR(200);
```

#### 1.3 Helper builder — dùng ở mọi nơi ghi lịch sử

```java
// File mới: LichSuHoaDonBuilder.java
public class LichSuHoaDonBuilder {
    public static LichSuHoaDon byKhachHang(HoaDon hd, KhachHang kh, String hanhDong, String ghiChu) { ... }
    public static LichSuHoaDon byNhanVien(HoaDon hd, NhanVien nv, String hanhDong, String ghiChu) { ... }
    public static LichSuHoaDon bySystem(HoaDon hd, String hanhDong, String ghiChu) { ... }
}
```

#### 1.4 Cập nhật tất cả nơi ghi lịch sử

| File | Method | Thay đổi |
|------|--------|---------|
| `CustomerHoaDonServiceImpl.huyDonHang()` | Ghi "Khách hàng hủy đơn" | Thêm `khachHangId` + `tenNguoiThucHien` |
| `CustomerCheckoutServiceImpl.checkout()` | Ghi "Đặt hàng thành công" | Thêm `khachHangId` |
| `HoaDonServiceImpl` (admin) | Mọi chỗ đổi trạng thái | Thêm `nhanVienId` + tên |
| `HoaDonServiceImpl.hoanTien()` | Ghi "Hoàn tiền" | Thêm `nhanVienId` |

#### 1.5 Frontend — hiển thị actor trong lịch sử

```
Timeline lịch sử đơn hàng:
  ✅ 12/06 14:32  Đặt hàng trực tuyến thành công
                  👤 Nguyễn Văn An (khách hàng)

  ✅ 12/06 15:01  Đã xác nhận đơn hàng
                  🧑‍💼 Trần Thị B (nhân viên)

  ❌ 13/06 09:15  Khách hàng hủy đơn — "Đặt nhầm size"
                  👤 Nguyễn Văn An (khách hàng)

  💰 13/06 09:20  Xác nhận hoàn tiền
                  🧑‍💼 Admin Lê Văn C (nhân viên)
```

---

## 2. FIX: Phân biệt quyền hạn COD vs Chuyển khoản

### Vấn đề
Hiện tại checkout phân biệt 2 phương thức nhưng **sau khi đặt** không có rule khác nhau về quyền sửa đơn.

### Logic cần thêm

```
Đơn COD (tiền mặt):
  Trạng thái CHỜ XÁC NHẬN:
    ✅ Được sửa thông tin giao hàng
    ✅ Được sửa số lượng sản phẩm (min 1)
    ✅ Được hủy

  Trạng thái khác:
    ❌ Không được sửa gì

Đơn chuyển khoản / VNPay:
  Mọi trạng thái:
    ❌ Không được sửa sản phẩm
    ❌ Không được sửa thông tin giao hàng
    ✅ CHỜ XÁC NHẬN: được hủy (→ trigger hoàn tiền)
```

### Thay đổi

#### 2.1 Xác định phương thức thanh toán của đơn

Entity `HoaDon` cần thêm (hoặc đã có qua `HinhThucThanhToan`):

```java
// Kiểm tra phương thức thanh toán
private boolean isCOD(HoaDon hoaDon) {
    return hoaDon.getHinhThucThanhToanList().stream()
        .anyMatch(h -> "TIEN_MAT".equals(h.getPhuongThucThanhToan()));
}
```

> Nếu `HoaDon` không có field `phuongThuc` trực tiếp, query từ `HinhThucThanhToan`.

#### 2.2 Guard method — dùng trong mọi edit endpoint

```java
private void kiemTraQuyenSuaDon(HoaDon hd, boolean suaSanPham, boolean suaGiaoHang) {
    boolean isCOD = isCOD(hd);
    boolean isChoXacNhan = hd.getTrangThaiHoaDon() == CHO_XAC_NHAN;

    if (suaSanPham) {
        if (!isCOD) throw new AppException(BAD_REQUEST,
            "Đơn thanh toán chuyển khoản không thể chỉnh sửa sản phẩm");
        if (!isChoXacNhan) throw new AppException(BAD_REQUEST,
            "Chỉ có thể chỉnh sửa đơn đang chờ xác nhận");
    }

    if (suaGiaoHang) {
        if (!isCOD) throw new AppException(BAD_REQUEST,
            "Đơn thanh toán chuyển khoản không thể chỉnh sửa thông tin giao hàng");
        if (!isChoXacNhan) throw new AppException(BAD_REQUEST,
            "Chỉ có thể chỉnh sửa đơn đang chờ xác nhận");
    }
}
```

---

## 3. NEW: Sửa thông tin giao hàng sau khi đặt

### Scope
Chỉ áp dụng cho đơn **COD + trạng thái CHỜ XÁC NHẬN**.

### Backend

#### 3.1 Request DTO

```java
// CustomerSuaThongTinGiaoHangRequest.java
public class CustomerSuaThongTinGiaoHangRequest {
    private String hoVaTen;       // nullable → không đổi nếu null
    private String soDienThoai;
    private String diaChi;
    private String ghiChu;
}
```

#### 3.2 Service method

```java
// CustomerHoaDonService + impl
public ResponseObject<?> suaThongTinGiaoHang(String id, CustomerSuaThongTinGiaoHangRequest req,
                                              String email, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);
    kiemTraQuyenSuaDon(hd, false, true);  // kiểm tra COD + CHO_XAC_NHAN

    String oldInfo = String.format("Tên: %s | SĐT: %s | Địa chỉ: %s",
        hd.getHoVaTenKhachHang(), hd.getSoDienThoaiKhachHang(), hd.getDiaChiKhachHang());

    if (req.getHoVaTen() != null)    hd.setHoVaTenKhachHang(req.getHoVaTen());
    if (req.getSoDienThoai() != null) hd.setSoDienThoaiKhachHang(req.getSoDienThoai());
    if (req.getDiaChi() != null)     hd.setDiaChiKhachHang(req.getDiaChi());
    if (req.getGhiChu() != null)     hd.setGhiChu(req.getGhiChu());

    hoaDonRepository.save(hd);

    // Ghi lịch sử
    String newInfo = String.format("Tên: %s | SĐT: %s | Địa chỉ: %s",
        hd.getHoVaTenKhachHang(), hd.getSoDienThoaiKhachHang(), hd.getDiaChiKhachHang());
    lichSuRepo.save(LichSuHoaDonBuilder.byKhachHang(hd, khachHang,
        "Cập nhật thông tin giao hàng",
        "Trước: " + oldInfo + "\nSau: " + newInfo));

    return new ResponseObject<>(null, OK, "Cập nhật thành công");
}
```

#### 3.3 Endpoint

```
PATCH /api/v1/customer/hoa-don/{id}/thong-tin-giao-hang
Body: { hoVaTen, soDienThoai, diaChi, ghiChu }
Auth: Customer JWT
```

#### 3.4 Frontend — `OrderDetailPage.vue`

Thêm nút **"Sửa thông tin giao hàng"** hiển thị khi:
```typescript
const canEditDelivery = computed(() =>
  detail.value?.trangThaiHoaDon === 'CHO_XAC_NHAN' &&
  detail.value?.phuongThucThanhToan === 'TIEN_MAT'
)
```

UI: Inline edit fields (không mở trang mới) → Save → hiện toast success.

---

## 4. NEW: Sửa số lượng sản phẩm trong đơn đã đặt

### Scope
Chỉ áp dụng cho đơn **COD + trạng thái CHỜ XÁC NHẬN**.

### Business rules
- Không được để đơn rỗng (phải còn ít nhất 1 biến thể với SL ≥ 1)
- Khi xóa 1 dòng → stock của variant đó được trả lại
- Khi tăng SL → check stock còn đủ không
- Khi giảm SL → trả phần stock chênh lệch

### Backend

#### 4.1 Request DTO

```java
// CustomerSuaSanPhamDonHangRequest.java
public class CustomerSuaSanPhamDonHangRequest {
    // Danh sách biến thể MỚI — những gì không có trong list = xóa
    private List<ChiTietItem> items;

    public static class ChiTietItem {
        private String hoaDonChiTietId;
        private Integer soLuongMoi;   // nếu = 0 → xóa dòng này
    }
}
```

#### 4.2 Service method

```java
@Transactional
public ResponseObject<?> suaSanPhamDonHang(String id, CustomerSuaSanPhamDonHangRequest req,
                                            String email, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);
    kiemTraQuyenSuaDon(hd, true, false);

    // Validate: phải có ít nhất 1 item SL >= 1
    long soItemHopLe = req.getItems().stream()
        .filter(i -> i.getSoLuongMoi() != null && i.getSoLuongMoi() >= 1).count();
    if (soItemHopLe < 1) throw new AppException(BAD_REQUEST,
        "Đơn hàng phải có ít nhất 1 sản phẩm");

    List<String> logLines = new ArrayList<>();

    for (ChiTietItem item : req.getItems()) {
        HoaDonChiTiet ct = hoaDonChiTietRepo.findById(item.getHoaDonChiTietId())
            .orElseThrow(() -> new AppException(NOT_FOUND, "Không tìm thấy sản phẩm trong đơn"));
        if (!ct.getHoaDon().getId().equals(id)) throw new AppException(FORBIDDEN, "...");

        int slCu = ct.getSoLuong();
        int slMoi = item.getSoLuongMoi();

        if (slMoi <= 0) {
            // Xóa dòng → trả stock
            SanPhamChiTiet spct = ct.getSanPhamChiTiet();
            spct.setSoLuong(spct.getSoLuong() + slCu);
            sanPhamChiTietRepo.save(spct);
            hoaDonChiTietRepo.delete(ct);
            logLines.add("Xóa: " + spct.getMaSanPhamChiTiet() + " (SL cũ: " + slCu + ")");
        } else if (slMoi != slCu) {
            // Validate stock
            SanPhamChiTiet spct = ct.getSanPhamChiTiet();
            int diff = slMoi - slCu;  // dương = cần thêm, âm = trả về
            if (diff > 0 && spct.getSoLuong() < diff)
                throw new AppException(BAD_REQUEST, "Sản phẩm " + spct.getMaSanPhamChiTiet() + " không đủ tồn kho");

            ct.setSoLuong(slMoi);
            // Tính lại thành tiền theo giá TẠI THỜI ĐIỂM ĐẶT (donGia gốc, không đổi)
            ct.setThanhTien(ct.getDonGia().multiply(BigDecimal.valueOf(slMoi)));
            spct.setSoLuong(spct.getSoLuong() - diff);
            sanPhamChiTietRepo.save(spct);
            hoaDonChiTietRepo.save(ct);
            logLines.add("Đổi SL: " + spct.getMaSanPhamChiTiet() + " → " + slCu + " thành " + slMoi);
        }
    }

    // Recalculate tổng tiền đơn hàng
    recalculateTongTien(hd);

    lichSuRepo.save(LichSuHoaDonBuilder.byKhachHang(hd, khachHang,
        "Chỉnh sửa sản phẩm trong đơn",
        String.join("\n", logLines)));

    return new ResponseObject<>(null, OK, "Cập nhật thành công");
}
```

#### 4.3 Endpoint

```
PATCH /api/v1/customer/hoa-don/{id}/san-pham
Body: { items: [{ hoaDonChiTietId, soLuongMoi }] }
Auth: Customer JWT
```

#### 4.4 Frontend — `OrderDetailPage.vue`

Thêm nút **"Chỉnh sửa đơn hàng"** (chỉ khi COD + CHỜ XÁC NHẬN):
- Inline editable số lượng (input number, min=0, max=stock)
- Số lượng = 0 → dòng đó bị xóa (hiện dòng gạch ngang)
- Realtime tính lại tổng tiền
- Nút "Lưu thay đổi" + "Hủy"

---

## 5. NEW: Audit trail thay đổi giá sản phẩm (dòng vàng)

### Vấn đề
Hiện tại khi giá `SanPhamChiTiet.giaBan` thay đổi, dữ liệu cũ mất luôn. Đơn hàng vẫn giữ `donGia` gốc (đúng), nhưng không có thông báo "giá đã đổi".

### Scope
Theo spec: khi giá của sản phẩm đang ở trong **giỏ hàng** thay đổi → khi khách vào checkout phải thấy dòng highlight vàng cảnh báo.

### Thiết kế

#### 5.1 Không cần bảng lịch sử giá riêng — dùng so sánh runtime

Thay vì tạo `GiaLichSu` entity, giỏ hàng lưu **`giaBanKhiThem`** để so sánh:

**Frontend `useCart.ts`** — thêm field `giaBanKhiThem` vào CartItem:

```typescript
interface CartItem {
  sanPhamChiTietId: string
  soLuong: number
  giaBanKhiThem: number   // giá lúc add vào giỏ (snapshot)
  // ... other fields
}
```

**Khi validate giỏ hàng** (gọi API trước checkout), backend trả về `giaBanHienTai`:

```typescript
interface ValidateCartResponse {
  items: {
    sanPhamChiTietId: string
    giaBanHienTai: number
    giaThayDoi: boolean     // true nếu khác giaBanKhiThem
    soLuongConLai: number
    conHang: boolean
  }[]
}
```

#### 5.2 Backend — `/api/v1/customer/gio-hang/validate`

```java
// Đã có ValidateCart, bổ sung thêm field giaThayDoi
for (CartItemRequest item : req.getItems()) {
    SanPhamChiTiet spct = sanPhamChiTietRepo.findById(item.getSanPhamChiTietId());
    boolean giaThayDoi = !spct.getGiaBan().equals(item.getGiaBanKhiThem());
    // trả về trong response
}
```

#### 5.3 Frontend — CartPage.vue + CheckoutPage.vue

**Dòng highlight vàng** khi `giaThayDoi = true`:

```vue
<div v-if="item.giaThayDoi" class="price-changed-notice">
  ⚠️ Giá sản phẩm đã thay đổi:
  <span class="old-price">{{ formatPrice(item.giaBanKhiThem) }}</span>
  →
  <span class="new-price">{{ formatPrice(item.giaBanHienTai) }}</span>
</div>
```

```css
.price-changed-notice {
  background: #fff8e1;
  border-left: 3px solid #f59e0b;
  padding: 6px 12px;
  font-size: 13px;
  color: #92400e;
}
```

**Cập nhật `giaBanKhiThem`** sau khi xác nhận:

```typescript
// Khi user nhấn "OK, tôi đã biết" hoặc tự động khi checkout
item.giaBanKhiThem = item.giaBanHienTai
```

---

## 6. FIX: VNPay thất bại → Nút thanh toán lại

### Vấn đề
`CheckoutResultPage.vue` hiện chỉ hiện thông báo lỗi, không có nút retry.

### Thiết kế

#### 6.1 Backend — Endpoint retry

```java
// PATCH /api/v1/customer/hoa-don/{id}/thanh-toan-lai
// Chỉ cho phép khi HinhThucThanhToan.trangThaiThanhToan = FAILED hoặc CANCELLED
// Tạo URL VNPay mới cho đơn hàng đó

public ResponseObject<?> taoLaiUrlThanhToan(String hoaDonId, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(hoaDonId, ...);

    // Kiểm tra đơn chưa thanh toán và chưa bị hủy
    boolean chuaThanhToan = hd.getHinhThucThanhToanList().stream()
        .anyMatch(h -> h.getTrangThaiThanhToan() == FAILED || h.getTrangThaiThanhToan() == CANCELLED);
    if (!chuaThanhToan) throw new AppException(BAD_REQUEST, "Đơn hàng đã thanh toán hoặc không hợp lệ");
    if (hd.getTrangThaiHoaDon() == DA_HUY) throw new AppException(BAD_REQUEST, "Đơn hàng đã bị hủy");

    // Tạo URL VNPay mới
    String paymentUrl = vnPayService.createPaymentUrl(hd);
    return new ResponseObject<>(Map.of("paymentUrl", paymentUrl), OK, "...");
}
```

#### 6.2 Frontend — `CheckoutResultPage.vue` và `OrderDetailPage.vue`

**CheckoutResultPage** (khi redirect từ VNPay về, status = FAILED):

```vue
<div v-if="paymentFailed" class="payment-failed-box">
  <NIcon :component="CloseCircleOutline" :size="48" style="color:#dc2626" />
  <h2>Thanh toán không thành công</h2>
  <p>Đơn hàng <strong>{{ orderId }}</strong> chưa được thanh toán.</p>
  <div class="action-btns">
    <NButton @click="retryPayment" class="btn-retry">
      Thanh toán lại
    </NButton>
    <NButton text @click="router.push('/customer/donhang')">
      Xem đơn hàng
    </NButton>
  </div>
</div>
```

**OrderDetailPage** — nút "Thanh toán lại" trong summary card:

```typescript
const canRetryPayment = computed(() =>
  detail.value?.phuongThucThanhToan === 'VNPAY' &&
  detail.value?.trangThaiThanhToan === 'FAILED' &&
  detail.value?.trangThaiHoaDon !== 'DA_HUY'
)
```

---

## 7. FIX: Hoàn tiền VNPay thực sự (gọi API VNPay)

### Vấn đề
Admin đánh dấu "hoàn tiền" chỉ ghi vào DB, không gọi VNPay refund API.

### Thiết kế

#### 7.1 VNPay Refund API

VNPay hỗ trợ endpoint `querydr` (truy vấn) + refund. Cần bổ sung:

```java
// VNPayService.java — thêm method
public VNPayRefundResult hoanTienVNPay(String txnRef, long amount, String transDate,
                                        String ipAddr, String reason) {
    // Build params theo tài liệu VNPay
    // POST đến https://sandbox.vnpayment.vn/merchant_webapi/api/transaction
    // Nhận response, parse kết quả
}
```

#### 7.2 `HoaDonServiceImpl.hoanTien()` — gọi thật

```java
@Transactional
public ResponseObject<?> hoanTien(String id, String nhanVienId) {
    HoaDon hd = hoaDonRepo.findById(id)...;
    if (hd.getTrangThaiHoaDon() != DA_HUY) throw ...;

    boolean isVNPay = !isCOD(hd);

    if (isVNPay) {
        // Lấy thông tin giao dịch gốc
        HinhThucThanhToan gd = hd.getHinhThucThanhToanList().stream()
            .filter(h -> h.getTrangThaiThanhToan() == SUCCESS).findFirst()
            .orElseThrow(() -> new AppException(BAD_REQUEST, "Không tìm thấy giao dịch VNPay"));

        VNPayRefundResult result = vnPayService.hoanTienVNPay(
            gd.getMaGiaoDich(),
            hd.getTongTienSauGiam().longValue(),
            gd.getThoiGianGiaoDich(),
            "127.0.0.1",
            "Hủy đơn hàng " + hd.getMaHoaDon()
        );

        if (!"00".equals(result.getResponseCode()))
            throw new AppException(INTERNAL_SERVER_ERROR,
                "Hoàn tiền VNPay thất bại: " + result.getMessage());
    }

    // Cập nhật trạng thái hoàn tiền
    hd.setDaHoanPhi(DA_HOAN_PHI);
    hoaDonRepo.save(hd);

    // Ghi lịch sử
    lichSuRepo.save(LichSuHoaDonBuilder.byNhanVien(hd, nhanVien,
        "Xác nhận hoàn tiền",
        isVNPay ? "Hoàn tiền qua VNPay thành công" : "Xác nhận hoàn tiền COD thủ công"));

    return new ResponseObject<>(null, OK, "Hoàn tiền thành công");
}
```

#### 7.3 Admin UI — Trang quản lý hoàn tiền

Thêm tab **"Chờ hoàn tiền"** trong trang quản lý hóa đơn:

```
Filter: [Tất cả] [Chờ hoàn tiền] [Đã hoàn tiền]

┌─────────┬───────────┬────────────┬────────────┬──────────┐
│ Mã đơn  │ Khách     │ Số tiền    │ Phương thức│ Hành động│
├─────────┼───────────┼────────────┼────────────┼──────────┤
│ HD-001  │ Nguyễn A  │ 1.700.000đ │ VNPay      │ [✅ Hoàn]│
│ HD-002  │ Trần B    │ 890.000đ   │ COD        │ [✅ Xác nhận]│
└─────────┴───────────┴────────────┴────────────┴──────────┘
```

---

## 8. Thứ tự Thực hiện

### Phase 1 — Quick wins (1–2 ngày)
- [ ] 1.1 Thêm actor fields vào `LichSuHoaDon` entity
- [ ] 1.2 Tạo `LichSuHoaDonBuilder` helper
- [ ] 1.3 Cập nhật tất cả nơi ghi lịch sử (customer cancel, admin status change, checkout, hoàn tiền)
- [ ] 1.4 Frontend: hiển thị actor trong timeline lịch sử

### Phase 2 — Sửa thông tin giao hàng (1 ngày)
- [ ] 2.1 Tạo `CustomerSuaThongTinGiaoHangRequest`
- [ ] 2.2 Thêm method `suaThongTinGiaoHang` vào service + impl
- [ ] 2.3 Thêm endpoint `PATCH /api/v1/customer/hoa-don/{id}/thong-tin-giao-hang`
- [ ] 2.4 Thêm guard method `kiemTraQuyenSuaDon`
- [ ] 2.5 Frontend: inline edit form trong `OrderDetailPage.vue`

### Phase 3 — Sửa sản phẩm trong đơn (2 ngày)
- [ ] 3.1 Tạo `CustomerSuaSanPhamDonHangRequest`
- [ ] 3.2 Method `suaSanPhamDonHang` + stock reconcile + recalculate total
- [ ] 3.3 Endpoint `PATCH /api/v1/customer/hoa-don/{id}/san-pham`
- [ ] 3.4 Frontend: editable quantity + delete line + live total recalc
- [ ] 3.5 Test: edge case đơn rỗng, stock không đủ

### Phase 4 — Giá thay đổi trong giỏ hàng (1 ngày)
- [ ] 4.1 Thêm `giaBanKhiThem` vào CartItem (localStorage + Pinia store)
- [ ] 4.2 Backend validate endpoint bổ sung field `giaThayDoi`
- [ ] 4.3 Frontend: dòng highlight vàng trong CartPage + CheckoutPage
- [ ] 4.4 Test: thay đổi giá admin → vào giỏ hàng → thấy cảnh báo

### Phase 5 — VNPay retry + hoàn tiền thực (2 ngày)
- [ ] 5.1 Endpoint `PATCH /api/v1/customer/hoa-don/{id}/thanh-toan-lai`
- [ ] 5.2 Frontend retry button trong `CheckoutResultPage` + `OrderDetailPage`
- [ ] 5.3 `VNPayService.hoanTienVNPay()` — gọi API VNPay refund thật
- [ ] 5.4 Cập nhật `hoanTien()` dùng API thật (sandbox trước)
- [ ] 5.5 Admin UI: tab "Chờ hoàn tiền" với nút xác nhận

**Tổng ước tính: ~7–8 ngày làm việc**

---

## 9. Tổng hợp Endpoints mới

| Method | URL | Auth | Mô tả |
|--------|-----|------|-------|
| `PATCH` | `/api/v1/customer/hoa-don/{id}/thong-tin-giao-hang` | Customer JWT | Sửa tên/SĐT/địa chỉ (COD + CHỜ XÁC NHẬN) |
| `PATCH` | `/api/v1/customer/hoa-don/{id}/san-pham` | Customer JWT | Sửa số lượng sản phẩm (COD + CHỜ XÁC NHẬN) |
| `PATCH` | `/api/v1/customer/hoa-don/{id}/thanh-toan-lai` | Customer JWT | Tạo lại URL VNPay cho đơn thất bại |
| `POST` | `/api/v1/admin/hoa-don/{id}/hoan-tien` | Admin JWT | Xác nhận + gọi VNPay refund API |
| `GET` | `/api/v1/customer/gio-hang/validate` | Customer JWT | Validate giỏ hàng + phát hiện giá thay đổi |

---

## 10. Lưu ý kỹ thuật

| Vấn đề | Giải pháp |
|--------|----------|
| Race condition sửa stock | `@Transactional` + `SELECT FOR UPDATE` trên `SanPhamChiTiet` |
| Tổng tiền sau sửa đơn | Tính lại `tongTienTruocGiam`, áp lại voucher (nếu còn hợp lệ), cập nhật `tongTienSauGiam` |
| VNPay sandbox vs production | Dùng profile Spring (`dev` → sandbox, `prod` → production URL) |
| Hoàn tiền VNPay thất bại | Log lỗi + giữ trạng thái `CHO_HOAN_PHI`, admin thử lại thủ công |
| Khách sửa đơn nhiều lần | Không giới hạn số lần, mỗi lần ghi 1 dòng lịch sử |
| Giá gốc trong đơn | `HoaDonChiTiet.donGia` KHÔNG được thay đổi khi sửa SL — chỉ `soLuong` + `thanhTien` thay đổi |
