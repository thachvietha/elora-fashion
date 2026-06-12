# Giải Thích Vấn Đề: Discount Không Hiển Thị

## Vấn Đề
Khi áp dụng đợt giảm giá cho sản phẩm/sản phẩm chi tiết, ở màn hình sản phẩm, biến thể và các sản phẩm chi tiết **KHÔNG HIỆN** số tiền/phần trăm giảm.

## Nguyên Nhân
Sau khi kiểm tra code backend và database, phát hiện vấn đề nằm ở **DỮ LIỆU SAI** trong database:

### Dữ Liệu Database Hiện Tại (SAI):
```sql
-- Bảng: chi_tiet_dot_giam_gia
id                                    | dot_giam_gia_id                       | san_pham_chi_tiet_id | gia_tri_giam_rieng
--------------------------------------|---------------------------------------|----------------------|-------------------
55d51e08-a1e0-467e-b2d9-ddbbcda0eeb8 | e7c5a3d0-6a14-41d3-9a6e-2fa91b8c4e3a | KICH_CO_L           | NULL
0bda9bdd-d1e6-4c3c-bed4-cd2c647ae03d | e7c5a3d0-6a14-41d3-9a6e-2fa91b8c4e3a | KICH_CO_M           | NULL
9e0a5c38-9fa2-4c60-a7c6-4a4317f8c93e | e7c5a3d0-6a14-41d3-9a6e-2fa91b8c4e3a | KICH_CO_S           | NULL
```

❌ **Vấn đề:** Cột `san_pham_chi_tiet_id` đang chứa giá trị `"KICH_CO_L"`, `"KICH_CO_M"`, `"KICH_CO_S"` (là tên thuộc tính kích cỡ)

✅ **Đúng phải là:** Cột `san_pham_chi_tiet_id` phải chứa UUID của bản ghi trong bảng `san_pham_chi_tiet`, ví dụ: `"064bfd51-cd08-404b-af32-a4445284b618"`

### Tại Sao Không Hiển Thị Discount?
Các query JOIN trong `ADSanPhamChiTietRepository.java` đang cố gắng JOIN:
```sql
LEFT JOIN (
    SELECT 
        ctdgg.san_pham_chi_tiet_id,
        COALESCE(ctdgg.gia_tri_giam_rieng, dgg.gia_tri_giam_gia) AS giaTriGiamGia,
        ...
    FROM chi_tiet_dot_giam_gia ctdgg
    ...
) dgg_info ON spct.id = dgg_info.san_pham_chi_tiet_id
```

Khi `san_pham_chi_tiet_id = "KICH_CO_L"` nhưng `spct.id = "064bfd51-cd08-404b-af32..."`, JOIN sẽ **THẤT BẠI** → Không có dữ liệu discount → Không hiển thị badge/giá giảm.

## Giải Pháp

### Bước 1: Dọn Dẹp Dữ Liệu Sai
Chạy file SQL đã tạo: `cleanup_discount_data.sql`

```bash
mysql -u [username] -p [database_name] < cleanup_discount_data.sql
```

Hoặc import trực tiếp vào MySQL Workbench / phpMyAdmin.

### Bước 2: Khởi Động Lại Server
```bash
cd Server
mvn spring-boot:run
```

Hoặc restart trong IDE.

### Bước 3: Tạo Lại Đợt Giảm Giá
1. Vào giao diện quản lý: `http://localhost:8386/admin/dot-giam-gia`
2. Nhấn nút "Thêm đợt giảm giá mới"
3. Điền thông tin:
   - Tên đợt giảm giá
   - Giá trị giảm (%) 
   - Thời gian bắt đầu/kết thúc
4. **QUAN TRỌNG:** Chọn các sản phẩm chi tiết từ bảng bên phải
   - Checkbox sản phẩm → Tất cả biến thể của sản phẩm đó sẽ được thêm
   - Hoặc expand sản phẩm và chọn từng biến thể cụ thể
5. Lưu đợt giảm giá

### Bước 4: Kiểm Tra
1. Vào màn hình "Biến Thể" hoặc "Tất Cả Sản Phẩm Chi Tiết"
2. Kiểm tra xem có hiển thị:
   - Badge `-X%` màu đỏ trên ảnh sản phẩm (góc trên bên phải)
   - Giá gạch ngang (giá gốc) + giá màu đỏ (giá sau giảm)

## Code Đã Được Fix
Các file sau đã được cập nhật để hiển thị discount:

### Backend
✅ `Server/src/main/java/udpm/hn/server/core/admin/sanpham/dto/response/SanPhamChiTietResponse.java`
   - Thêm 3 fields: `giaTriGiamGia`, `giaSauGiam`, `tenDotGiamGia`

✅ `Server/src/main/java/udpm/hn/server/core/admin/sanpham/repository/ADSanPhamChiTietRepository.java`
   - Thêm LEFT JOIN với `chi_tiet_dot_giam_gia` và `dot_giam_gia`
   - Filter các campaign ONGOING với thời gian hợp lệ

### Frontend
✅ `Client/src/service/api/admin/sanpham.ts`
   - Thêm discount fields vào TypeScript interface

✅ `Client/src/views/admin/sanpham/ChiTietSanPham.vue`
   - Hiển thị badge `-X%` màu đỏ trên ảnh
   - Hiển thị giá gạch ngang + giá giảm màu đỏ

✅ `Client/src/views/admin/sanpham/ToanBoSanPhamChiTiet.vue`
   - Tương tự như ChiTietSanPham.vue

## Tham Khảo
Có thể xem cách hiển thị discount tại màn hình "Đợt Giảm Giá" (đã hoạt động đúng):
- File: `Client/src/views/admin/dotgiamgia/DotGiamGia.vue`
- Badge: `-X%` position absolute top-right trên ảnh
- Price: Strikethrough original + red discounted price

## Lưu Ý
- Code backend hiện tại **ĐÚNG**, vấn đề chỉ là dữ liệu database sai
- Sau khi clean database, tất cả đợt giảm giá mới tạo sẽ hoạt động đúng
- Nếu vẫn không hiện, check:
  1. Đợt giảm giá có status = ACTIVE và ONGOING không?
  2. Thời gian hiện tại có nằm trong khoảng ngayBatDau - ngayKetThuc không?
  3. Server đã restart sau khi clean database chưa?
