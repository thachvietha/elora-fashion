?﻿| Requirement Level 1<br>Yêu cầu cấp 1 | Requirement Level 2<br>Yêu cầu cấp 2 | Requirement Level 3<br>Yêu cầu cấp 3 | TC_ID<br>Mã TC | Test case description<br>Mô tả TC | Test Type<br>Kiểu TC | Note | Thành viên |
|---|---|---|---|---|---|---|---|
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (PVTĐ 20 ký tự) | ADD_SP01 | Kiểm tra thêm sản phẩm thành công khi nhập Tên trong phân vùng tương đương 20 ký tự, chọn đầy đủ 7 thuộc tính, có 1 biến thể, tất cả đúng | Function | Tên [2;200] ký tự, phải có chữ | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (ngoài PVTĐ 210 ký tự) | ADD_SP02 | Kiểm tra thêm thất bại khi nhập Tên 210 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (biên dưới 2 ký tự) | ADD_SP03 | Kiểm tra thêm thành công khi Tên 2 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (cận biên dưới 3 ký tự) | ADD_SP04 | Kiểm tra thêm thành công khi Tên 3 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (cận biên dưới 1 ký tự) | ADD_SP05 | Kiểm tra thêm thất bại khi Tên 1 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (biên trên 200 ký tự) | ADD_SP06 | Kiểm tra thêm thành công khi Tên 200 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (cận biên trên 199 ký tự) | ADD_SP07 | Kiểm tra thêm thành công khi Tên 199 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (cận biên trên 201 ký tự) | ADD_SP08 | Kiểm tra thêm thất bại khi Tên 201 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (tên chứa ký tự đặc biệt @#$) | ADD_SP09 | Kiểm tra thêm thất bại khi Tên chứa @#$%^&* không cho phép | Function | Chỉ cho phép `&.,:'()/%+#°®™-` | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (tên là số) | ADD_SP10 | Kiểm tra thêm thất bại khi Tên là số "12345" | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (tên trùng) | ADD_SP11 | Kiểm tra thêm thất bại khi Tên trùng với SP đã tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (bỏ trống tên) | ADD_SP12 | Kiểm tra thêm thất bại khi bỏ trống Tên | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (tên là khoảng trắng) | ADD_SP13 | Kiểm tra thêm thất bại khi Tên là khoảng trắng | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thất bại (không thêm biến thể) | ADD_SP14 | Kiểm tra thêm thất bại khi không thêm biến thể nào | Function | Bắt buộc ≥ 1 biến thể | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (nhiều biến thể 2 màu × 2 size) | ADD_SP15 | Kiểm tra thêm thành công khi tạo 4 biến thể từ 2 màu × 2 size, nhập đúng giá, số lượng, ảnh | Function | Tự động sinh lưới biến thể | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm thành công (không chọn thuộc tính) | ADD_SP16 | Kiểm tra thêm thành công khi bỏ trống tất cả thuộc tính (thương hiệu, chất liệu...), chỉ nhập tên + biến thể | Function | Thuộc tính không bắt buộc | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm sản phẩm | Thêm sản phẩm với mô tả 5000 ký tự | ADD_SP17 | Kiểm tra thêm thành công khi mô tả đúng 5000 ký tự | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm nhanh Màu sắc | Thêm nhanh màu sắc thành công | ADD_SP_QC01 | Kiểm tra thêm nhanh màu sắc từ modal chọn màu, nhập tên + mã hex hợp lệ | Function | Tên 2-100 ký tự, hex #RRGGBB | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm nhanh Màu sắc | Thêm nhanh màu sắc thất bại (hex sai) | ADD_SP_QC02 | Kiểm tra thêm nhanh thất bại khi mã hex sai định dạng | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm nhanh Màu sắc | Thêm nhanh màu sắc thất bại (trùng tên) | ADD_SP_QC03 | Kiểm tra thêm nhanh thất bại khi tên màu đã tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm nhanh Kích cỡ | Thêm nhanh kích cỡ từ dropdown thành công | ADD_SP_QC04 | Kiểm tra thêm nhanh kích cỡ chọn từ danh sách XS/S/M/L/XL/XXL | Function | Chỉ chấp nhận 6 giá trị | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm nhanh Thuộc tính khác | Thêm nhanh Chất liệu/Thương hiệu/Xuất xứ/Cổ áo/Tay áo/Khóa/Họa tiết | ADD_SP_QC05 | Kiểm tra thêm nhanh thành công cho các thuộc tính còn lại, tự động chọn vào form | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể mới thành công | ADD_SPCT01 | Kiểm tra thêm biến thể (màu + size) vào sản phẩm đã có, nhập giá 200.000, SL 50, 3 ảnh | Function | Giá [1;1.000.000.000], SL [0;1.000.000] | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể trùng màu + size | ADD_SPCT02 | Kiểm tra thêm thất bại khi tổ hợp màu + size đã tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (giá = 0) | ADD_SPCT03 | Kiểm tra thêm thất bại khi Giá = 0 | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (giá > 1.000.000.000) | ADD_SPCT04 | Kiểm tra thêm thất bại khi Giá > 1 tỷ | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (giá thập phân) | ADD_SPCT05 | Kiểm tra thêm thất bại khi Giá là số thập phân | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (số lượng âm) | ADD_SPCT06 | Kiểm tra thêm thất bại khi SL < 0 | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (số lượng > 1.000.000) | ADD_SPCT07 | Kiểm tra thêm thất bại khi SL > 1.000.000 | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (bỏ trống màu sắc) | ADD_SPCT08 | Kiểm tra thêm thất bại khi không chọn Màu sắc | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (bỏ trống kích cỡ) | ADD_SPCT09 | Kiểm tra thêm thất bại khi không chọn Kích cỡ | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể thất bại (không có ảnh) | ADD_SPCT10 | Kiểm tra thêm thất bại khi không upload ảnh nào | Function | Tối thiểu 1 ảnh | Ngô Việt Hoàng |
| Quản lý sản phẩm | Thêm biến thể | Thêm biến thể với 5 ảnh thành công | ADD_SPCT11 | Kiểm tra thêm thành công khi upload đúng 5 ảnh | Function | Tối đa 5 ảnh | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa nhanh hàng loạt (Bulk Edit) | Bulk Edit số lượng và giá cho nhóm màu | BULK_SP01 | Kiểm tra sửa nhanh SL và Giá cho tất cả biến thể cùng 1 màu | Function | Áp dụng đồng loạt | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa nhanh hàng loạt | Bulk Edit chỉ số lượng | BULK_SP02 | Kiểm tra chỉ cập nhật số lượng, giữ nguyên giá cũ | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quản lý ảnh | Upload ảnh từ máy thành công | IMG_SP01 | Kiểm tra upload ảnh lên Cloudinary, hiển thị preview | Function | JPEG/PNG/WEBP | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quản lý ảnh | Chọn ảnh từ thư viện | IMG_SP02 | Kiểm tra chọn ảnh đã tải từ thư viện ảnh của màu | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quản lý ảnh | Xóa ảnh khỏi danh sách | IMG_SP03 | Kiểm tra xóa 1 ảnh, danh sách cập nhật | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quản lý ảnh | Upload quá 5 ảnh | IMG_SP04 | Kiểm tra không cho upload ảnh thứ 6 | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Xóa biến thể khỏi lưới | Xóa 1 biến thể khỏi lưới khi thêm SP | REM_SP01 | Kiểm tra xóa 1 dòng biến thể trong lưới trước khi lưu SP | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa sản phẩm | Sửa sản phẩm thành công (PVTĐ 20 ký tự) | SUA_SP01 | Kiểm tra sửa thành công khi đổi tên, thay đổi thuộc tính | Function | Validate như thêm | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa sản phẩm | Sửa sản phẩm thất bại (tên 210 ký tự) | SUA_SP02 | Kiểm tra sửa thất bại khi tên ngoài PVTĐ | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa sản phẩm | Sửa sản phẩm thất bại (tên trùng) | SUA_SP03 | Kiểm tra sửa thất bại khi tên trùng SP khác | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa sản phẩm | Sửa sản phẩm thất bại (bỏ trống tên) | SUA_SP04 | Kiểm tra sửa thất bại khi bỏ trống Tên | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa biến thể | Sửa biến thể thành công (giá, số lượng) | SUA_SPCT01 | Kiểm tra sửa giá và số lượng của 1 biến thể | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa biến thể | Sửa biến thể thành công (cập nhật ảnh) | SUA_SPCT02 | Kiểm tra thay đổi ảnh cho biến thể | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa biến thể | Sửa biến thể thất bại (giá = 0) | SUA_SPCT03 | Kiểm tra sửa thất bại khi giá = 0 | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa biến thể | Sửa biến thể thất bại (SL âm) | SUA_SPCT04 | Kiểm tra sửa thất bại khi SL < 0 | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Sửa biến thể (Chi tiết SP) | Sửa biến thể trong modal detail (3 cột) | SUA_SPCT05 | Kiểm tra sửa trong modal Chi tiết SP với đầy đủ các trường: Mã, Tên, Màu, Size, Giá, SL, Thương hiệu, Chất liệu, Khóa, Cổ áo, Tay áo, Xuất xứ, Ảnh, QR, Mô tả | Function | Layout 3 cột | Ngô Việt Hoàng |
| Quản lý sản phẩm | Đổi trạng thái SP | ACTIVE → INACTIVE | DOITT_SP01 | Kiểm tra đổi SP từ Kinh doanh sang Ngưng kinh doanh (có xác nhận) | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Đổi trạng thái SP | INACTIVE → ACTIVE | DOITT_SP02 | Kiểm tra đổi SP từ Ngưng kinh doanh sang Kinh doanh | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Đổi trạng thái SP | INACTIVE kéo theo biến thể | DOITT_SP03 | Kiểm tra khi SP INACTIVE, tất cả biến thể chuyển INACTIVE | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Đổi trạng thái SP | ACTIVE giữ nguyên trạng thái biến thể | DOITT_SP04 | Kiểm tra khi SP ACTIVE trở lại, biến thể giữ trạng thái riêng | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Đổi trạng thái biến thể | ACTIVE → INACTIVE | DOITT_SP05 | Kiểm tra đổi trạng thái 1 biến thể (có xác nhận) | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Đổi trạng thái biến thể | INACTIVE → ACTIVE | DOITT_SP06 | Kiểm tra đổi trạng thái 1 biến thể từ INACTIVE lên ACTIVE | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quét mã QR | Mở camera quét QR thành công | QR_SP01 | Kiểm tra mở camera, quét mã QR và tìm thấy biến thể | Function | Camera + zxing | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quét mã QR | Quét QR không tìm thấy biến thể | QR_SP02 | Kiểm tra quét mã QR không hợp lệ, thông báo không tìm thấy | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quét mã QR | Lỗi camera không có quyền truy cập | QR_SP03 | Kiểm tra xử lý khi browser từ chối quyền camera | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Quét mã QR | Đóng camera đúng cách | QR_SP04 | Kiểm tra đóng modal QR, camera tắt, không chạy ngầm | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Tải mã QR | Tải QR từng biến thể | QR_SP05 | Kiểm tra tải file ảnh QR của 1 biến thể | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Tải mã QR | Tải tất cả QR (ZIP) | QR_SP06 | Kiểm tra tải file ZIP chứa QR của tất cả biến thể | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Tìm kiếm SP | Tìm theo tên SP có kết quả | TK_SP01 | Kiểm tra tìm kiếm thành công khi nhập tên sản phẩm | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Tìm kiếm SP | Tìm theo mã SP | TK_SP02 | Kiểm tra tìm kiếm theo mã sản phẩm (SP1, SP2...) | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Tìm kiếm SP | Tìm không có kết quả | TK_SP03 | Kiểm tra tìm kiếm với từ khóa không tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Lọc SP theo thương hiệu | TK_SP04 | Kiểm tra lọc SP theo thương hiệu từ dropdown | Function |  | Ngô Việt Hoàng |  |
| Quản lý sản phẩm | Lọc SP theo chất liệu | TK_SP05 | Kiểm tra lọc SP theo chất liệu | Function |  | Ngô Việt Hoàng |  |
| Quản lý sản phẩm | Lọc SP theo xuất xứ | TK_SP06 | Kiểm tra lọc SP theo xuất xứ | Function |  | Ngô Việt Hoàng |  |
| Quản lý sản phẩm | Lọc SP theo trạng thái | TK_SP07 | Kiểm tra tab Kinh doanh / Ngưng kinh doanh | Function |  | Ngô Việt Hoàng |  |
| Quản lý sản phẩm | Lọc SP | Làm mới bộ lọc | TK_SP08 | Kiểm tra click Làm mới, reset hết bộ lọc, hiển thị toàn bộ | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Phân trang SP | Chuyển trang | TK_SP09 | Kiểm tra phân trang hoạt động đúng, chọn số items/trang | Function | 5/10/20/30/50 | Ngô Việt Hoàng |
| Quản lý sản phẩm | Lọc biến thể trong chi tiết SP | Lọc theo màu sắc | TK_SP10 | Kiểm tra lọc biến thể theo màu trong trang chi tiết SP | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Lọc biến thể trong chi tiết SP | Lọc theo kích cỡ | TK_SP11 | Kiểm tra lọc biến thể theo kích cỡ | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Lọc biến thể trong chi tiết SP | Lọc theo khoảng giá (NSlider) | TK_SP12 | Kiểm tra lọc biến thể theo khoảng giá bằng thanh trượt | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Lọc Toàn bộ biến thể | Lọc theo màu + size + thương hiệu + chất liệu + giá | TK_SP13 | Kiểm tra kết hợp nhiều điều kiện lọc trên trang Toàn bộ biến thể | Function |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Xuất Excel | Xuất Excel danh sách sản phẩm | EXP_SP01 | Kiểm tra xuất file Excel, số dòng khớp với danh sách, nội dung đúng | Function | .xlsx | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Tiêu đề màn "Quản lý sản phẩm" đúng chính tả | GUI_SP01 | Kiểm tra tiêu đề hiển thị đúng, rõ nét | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Button, icon Thêm, Sửa, Xuất Excel, Làm mới rõ nét | GUI_SP02 | Kiểm tra các nút chức năng hiển thị rõ ràng | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Cột bảng danh sách đầy đủ | GUI_SP03 | Kiểm tra bảng có đủ cột: STT, Mã SP, Tên SP, Thương hiệu, Chất liệu, Xuất xứ, SL tồn, Khoảng giá, Trạng thái, Thao tác | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Bộ lọc đầy đủ | GUI_SP04 | Kiểm tra filter: Tìm kiếm, Thương hiệu, Chất liệu, Xuất xứ, tab trạng thái | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Phân trang đồng bộ | GUI_SP05 | Kiểm tra phân trang 5/10/20/30/50 items/trang | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Màu sắc chữ, icon rõ ràng | GUI_SP06 | Kiểm tra chữ không mờ, icon không vỡ, màu sắc hài hòa | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal thêm SP đúng layout | GUI_SP07 | Kiểm tra modal thêm SP có: Tên, Mô tả, 7 dropdown thuộc tính, lưới biến thể, nút Lưu/Hủy | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Trang chi tiết SP đúng layout | GUI_SP08 | Kiểm tra chi tiết SP: thông tin SP, danh sách biến thể (ảnh, QR, giá, tồn kho), button Quét QR, Thêm biến thể, Tải QR | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal thêm biến thể đúng layout | GUI_SP09 | Kiểm tra modal thêm biến thể: Màu, Size, Giá, SL, Upload ảnh (max 5) | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal cập nhật biến thể layout 3 cột | GUI_SP10 | Kiểm tra modal detail/variant: cột 1 (Mã, Tên, Màu, Size, Giá, SL), cột 2 (Thương hiệu, Chất liệu, Khóa, Cổ áo, Tay áo, Xuất xứ), cột 3 (Ảnh, QR), full width (Mô tả) | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal quét QR đúng layout | GUI_SP11 | Kiểm tra modal QR scanner có: khung camera, nút đóng, kết quả tìm kiếm | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Trang Toàn bộ biến thể đúng layout | GUI_SP12 | Kiểm tra trang Toàn bộ biến thể: bảng, bộ lọc (màu, size, thương hiệu, chất liệu, giá), QR scanner | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal chọn màu sắc dạng grid | GUI_SP13 | Kiểm tra modal chọn màu: hiển thị grid các màu ACTIVE, có checkbox chọn, có "Thêm nhanh màu sắc" | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal chọn kích cỡ dạng grid | GUI_SP14 | Kiểm tra modal chọn size: grid các size ACTIVE, checkbox, "Thêm nhanh kích cỡ" | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal sửa nhanh hàng loạt đúng layout | GUI_SP15 | Kiểm tra modal bulk edit: dropdown chọn màu, ô nhập giá và số lượng, nút Lưu/Hủy | GUI | | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Modal quản lý ảnh đúng layout | GUI_SP16 | Kiểm tra modal ảnh: thư viện ảnh đã tải, upload mới, preview, nút Xác nhận | GUI |  | Ngô Việt Hoàng |
| Quản lý sản phẩm | Giao diện | Thông báo xác nhận khi đổi trạng thái | GUI_SP17 | Kiểm tra dialog xác nhận khi toggle trạng thái SP/biến thể | GUI |  | Ngô Việt Hoàng |