<template>
## Objective
- Xây dựng đầy đủ test cases cho toàn bộ hệ thống Elora Fashion — theo 2 format: **TestCases** (full: Test Procedure, Test Data, Expected Output) và **TestDesign** (compact: Màn hình|Chức năng|TC_ID|Mô tả) và **Validate** (3 cột: Màn hình|Chức năng|Validate)

## Important Details
- **TestCases_*.md**: format cũ (ID, Test Title, Description, Procedure, Test Data, Expected Output, Actual Result, Dependence, Result, Date, Người thực hiện)
- **TestDesign_*.md**: format mới như mẫu Quản lý nhân viên (STT, Màn hình, Chức năng, Tên TC, TC_ID, Mô tả, Kiểu TC, Note, Thành viên)
- **Validate_*.md**: format compact (Màn hình | Chức năng | Validate)
- Thành viên mặc định: Ngô Việt Hoàng
- Tất cả file lưu tại `Server/docs/`, encoding UTF-8

## Work State
### Completed
- **TestCases_BanHangOnline_KhachHang.md**: **144 TCs** (GUI_C82 + BH_C46 + LG_C03 + LBHOL_C13) — đầy đủ: đăng ký, OTP, đăng nhập, trang chủ hero/carousel, danh sách SP (lọc thương hiệu/chất liệu/cổ áo/tay áo, sắp xếp), chi tiết SP (màu/size, mua ngay, review), giỏ hàng (chọn tất cả, giá thay đổi, pending banner), checkout (tỉnh thành, phí ship, voucher), VNPay (callback, thanh toán lại), hủy đơn, sửa GH, sửa SP trong đơn, mua lại, auto-cancel, tra cứu guest, email, voucher, GUI layout từng trang
- **TestCases_QuanLySanPham.md**: **86 TCs** (GUI_SP21 + BH_SP57 + LG_SP08) — thêm SP (biên trên/dưới, trim, ký tự đặc biệt, mô tả 5000, nhiều biến thể), thêm nhanh màu/size/thuộc tính, biến thể (giá/SL validate, ảnh max 5), bulk edit, ảnh (upload/thư viện/xóa), QR (quét/tải/ZIP), import/export Excel, lọc biến thể (màu/size/khoảng giá), chuyển trạng thái SP & biến thể
- **TestCases_QuanLyDanhGia.md**: **71 TCs** (GUI_DG10 + BH_DG53 + LG_DG08) — AI moderation (OK tự động HIEN_THI, BAD/SPAM tự động AN, timeout → CHO_DUYET), duyệt batch, admin override AI, phản hồi (sửa, xóa, ký tự đặc biệt, emoji), xóa (có phản hồi, có ảnh, batch, không tồn tại), lọc kết hợp (trạng thái + sao, SP + AI), sắp xếp (ngày, sao), phân trang, xuất Excel
- **TestCases_QuanLyThuocTinh.md**: **50 TCs** (GUI_TH10 + BH_TH34 + LG_TH06) — 9 thuộc tính, đặc thù màu hex (color picker, trùng hex), kích cỡ (chỉ XS→XXL, case insensitive), validate tên (biên 2-100, trim, ký tự đặc biệt), lọc date range, xuất Excel (6 loại, 3 loại không có), NRadioGroup cho CA/HT
- **TestDesign_QuanLySanPham.md**: **95 TCs**
- **TestDesign_BanHangOnline.md**: **97 TCs**
- **TestDesign_QuanLyDanhGia.md**: **74 TCs**
- **Validate_QuanLySanPham.md**: **19 entries**
- **Validate_BanHangOnline.md**: **24 entries**
- **Validate_QuanLyThuocTinh.md**: **12 entries**
- **TestCases_BanHangOnline_KhachHang.md (gốc)**: 87 TCs — ĐÃ THAY THẾ bằng bản mở rộng 144 TCs

### Active
- (none — chờ user review)

### Blocked
- (none)

## Relevant Files
- `Server/docs/TestCases_BanHangOnline_KhachHang.md` — 144 TCs
- `Server/docs/TestCases_QuanLySanPham.md` — 86 TCs
- `Server/docs/TestCases_QuanLyDanhGia.md` — 71 TCs
- `Server/docs/TestCases_QuanLyThuocTinh.md` — 50 TCs
- `Server/docs/TestDesign_QuanLySanPham.md` — 95 TCs
- `Server/docs/TestDesign_BanHangOnline.md` — 97 TCs
- `Server/docs/TestDesign_QuanLyDanhGia.md` — 74 TCs
- `Server/docs/Validate_QuanLySanPham.md` — 19 entries
- `Server/docs/Validate_BanHangOnline.md` — 24 entries
- `Server/docs/Validate_QuanLyThuocTinh.md` — 12 entries
</template>
