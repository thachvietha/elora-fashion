# VALIDATE – QUẢN LÝ THUỘC TÍNH

| Màn hình | Chức năng | Validate |
|----------|-----------|----------|
| Quản lý thuộc tính | Thêm / Sửa (Áp dụng cho 9 thuộc tính: Màu sắc, Kích cỡ, Thương hiệu, Xuất xứ, Chất liệu, Cổ áo, Tay áo, Khóa, Họa tiết) | **Tên**: không được để trống, tự động trim khoảng trắng đầu/cuối, từ 2 đến 100 ký tự, phải có ít nhất 1 chữ cái, không chứa ký tự đặc biệt không hợp lệ, không trùng tên<br>**Mã**: tự động sinh (MS1, KC1, TH1, XX1, CL1, CA1, TA1, K1, HT1...)<br>**Trạng thái**: mặc định ACTIVE khi tạo mới<br>**Modal card**: form nhập tên + nút Lưu / Hủy, validate bằng NForm + FormRules, tự động focus vào input khi mở modal |
| Quản lý thuộc tính | Đặc thù – Màu sắc | **Tên màu**: từ 2-100 ký tự, phải có chữ, không trùng tên<br>**Mã màu Hex**: bắt buộc, định dạng #RRGGBB (6 ký tự hex sau #), không trùng mã hex<br>**Color picker**: NColorPicker hiển thị bảng màu, click chọn tự động cập nhật mã hex<br>**Thanh trạng thái**: NRadioGroup thay vì NTag tabs |
| Quản lý thuộc tính | Đặc thù – Kích cỡ | **Tên kích cỡ**: chỉ chấp nhận XS, S, M, L, XL, XXL (chọn từ NSelect, không nhập tay)<br>Không phân biệt hoa/thường, lưu uppercase<br>Không trùng tên |
| Quản lý thuộc tính | Đặc thù – Cổ áo, Họa tiết | NRadioGroup cho tab trạng thái thay vì NTag tabs |
| Quản lý thuộc tính | Chuyển trạng thái | Chuyển ACTIVE ↔ INACTIVE từ NSwitch trong bảng (có xác nhận)<br>Thuộc tính INACTIVE không hiển thị trong dropdown tạo sản phẩm |
| Quản lý thuộc tính | Tìm kiếm / Lọc | **Tìm kiếm theo tên**: NInput, nhập từ khóa tìm theo tên<br>**Lọc theo ngày**: NDatePicker daterange, chọn khoảng ngày tạo<br>**Lọc trạng thái**: tab Tất cả / Hoạt động / Không hoạt động<br>**Làm mới**: reset tất cả bộ lọc về mặc định<br>**Phân trang**: 5/10/20/30/50 items/trang |
| Quản lý thuộc tính | Xuất Excel | Áp dụng: Kích cỡ, Thương hiệu, Chất liệu, Xuất xứ, Khóa, Họa tiết<br>Không áp dụng: Màu sắc, Cổ áo, Tay áo<br>File Excel gồm: Mã, Tên, Trạng thái, Ngày tạo |
| Quản lý thuộc tính | Giao diện danh sách | Bảng: STT, Mã, Tên, Trạng thái (NTag xanh/đỏ), Ngày tạo, Hành động (Sửa + NSwitch)<br>Filter card: input tìm kiếm + date range + reset button |
