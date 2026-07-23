| Requirement Level 1<br>Yêu cầu cấp 1 | Requirement Level 2<br>Yêu cầu cấp 2 | Requirement Level 3<br>Yêu cầu cấp 3 | TC_ID<br>Mã TC | Test case description<br>Mô tả TC | Test Type<br>Kiểu TC | Note | Thành viên |
|---|---|---|---|---|---|---|---|
| Quản lý thuộc tính | Giao diện danh sách | Kiểm tra hiển thị danh sách thuộc tính | GUI_TH01 | Kiểm tra bảng danh sách cho tất cả 9 thuộc tính: Màu sắc, Kích cỡ, Thương hiệu... | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện danh sách | Kiểm tra tìm kiếm thuộc tính | GUI_TH02 | Kiểm tra ô tìm kiếm theo tên trên từng trang thuộc tính | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện danh sách | Kiểm tra tab lọc trạng thái | GUI_TH03 | Kiểm tra tab Tất cả / Hoạt động / Không hoạt động | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện danh sách | Kiểm tra phân trang thuộc tính | GUI_TH04 | Kiểm tra phân trang khi danh sách > số lượng/trang | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện danh sách | Kiểm tra filter card trên danh sách | GUI_TH05 | Kiểm tra bộ lọc gồm: input tìm kiếm, date range, nút Làm mới | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện modal | Kiểm tra modal thêm thuộc tính | GUI_TH06 | Kiểm tra modal thêm mới: ô nhập Tên, nút Lưu/Hủy, tự động focus, validate NForm | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện modal | Kiểm tra modal sửa thuộc tính | GUI_TH07 | Kiểm tra modal cập nhật hiển thị đúng tên cũ | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện modal | Kiểm tra modal màu sắc có color picker | GUI_TH08 | Kiểm tra Màu sắc có thêm trường mã hex + NColorPicker | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện modal | Kiểm tra modal kích cỡ có select dropdown | GUI_TH09 | Kiểm tra Kích cỡ dùng NSelect với XS/S/M/L/XL/XXL | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Giao diện modal | Kiểm tra thanh trạng thái dùng NRadioGroup | GUI_TH10 | Kiểm tra Cổ áo, Họa tiết dùng NRadioGroup thay vì NTag tabs | GUI |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Thêm thuộc tính | Thêm thuộc tính mới thành công | BH_TH01 | Kiểm tra tạo mới thuộc tính với tên hợp lệ, mã tự động sinh | Function | Mã: MS1, KC1, TH1... | Ngô Việt Hoàng |
| Quản lý thuộc tính | Thêm thuộc tính | Thêm thuộc tính trùng tên | BH_TH02 | Kiểm tra không cho tạo với tên đã tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Thêm thuộc tính | Thêm với tên không hợp lệ | BH_TH03 | Kiểm tra validate tên: 1 ký tự, toàn số, ký tự đặc biệt | Function | Tên 2-100 ký tự, phải có chữ | Ngô Việt Hoàng |
| Quản lý thuộc tính | Thêm thuộc tính | Thêm với tên biên dưới 2 ký tự | BH_TH04 | Kiểm tra tên 2 ký tự (hợp lệ) và 1 ký tự (không hợp lệ) | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Thêm thuộc tính | Thêm với tên biên trên 100 ký tự | BH_TH05 | Kiểm tra tên 100 ký tự (hợp lệ) và 101 ký tự (không hợp lệ) | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Thêm thuộc tính | Thêm với tên có khoảng trắng đầu/cuối | BH_TH06 | Kiểm tra auto trim khoảng trắng | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Sửa thuộc tính | Cập nhật thuộc tính thành công | BH_TH07 | Kiểm tra sửa tên thuộc tính, hiển thị tên mới trong danh sách | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Sửa thuộc tính | Cập nhật thuộc tính trùng tên | BH_TH08 | Kiểm tra báo lỗi khi sửa tên trùng với thuộc tính khác | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Chuyển trạng thái | Chuyển trạng thái ACTIVE ↔ INACTIVE | BH_TH09 | Kiểm tra toggle từ NSwitch: ACTIVE→INACTIVE và ngược lại | Function | Có dialog xác nhận | Ngô Việt Hoàng |
| Quản lý thuộc tính | Chuyển trạng thái | Hủy xác nhận khi đổi trạng thái | BH_TH10 | Kiểm tra click Hủy trong dialog, trạng thái giữ nguyên | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Màu sắc | Thêm màu sắc với mã hex hợp lệ | BH_TH11 | Kiểm tra tạo màu với mã hex #RRGGBB đúng | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Màu sắc | Thêm màu sắc với mã hex không hợp lệ | BH_TH12 | Kiểm tra validate hex sai: #GGG, #1234, thiếu # | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Màu sắc | Thêm màu sắc trùng mã hex | BH_TH13 | Kiểm tra mã hex duy nhất, báo lỗi nếu trùng | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Màu sắc | Thêm màu sắc trùng tên | BH_TH14 | Kiểm tra tên màu duy nhất | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Màu sắc | Chọn màu từ NColorPicker | BH_TH15 | Kiểm tra color picker cập nhật mã hex tự động | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Kích cỡ | Thêm kích cỡ từ danh sách cho phép | BH_TH16 | Kiểm tra chọn XS/S/M/L/XL/XXL từ NSelect | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Kích cỡ | Thêm kích cỡ không hợp lệ | BH_TH17 | Kiểm tra từ chối XXXL, FREE (chỉ chấp nhận XS/S/M/L/XL/XXL) | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Kích cỡ | Thêm kích cỡ trùng tên | BH_TH18 | Kiểm tra báo lỗi nếu tên kích cỡ đã tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Đặc thù Kích cỡ | Thêm kích cỡ không phân biệt hoa/thường | BH_TH19 | Kiểm tra nhập 'm' lưu uppercase 'M', báo trùng nếu M đã tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Tìm kiếm & Lọc | Tìm kiếm thuộc tính có kết quả | BH_TH20 | Kiểm tra tìm kiếm theo tên có kết quả | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Tìm kiếm & Lọc | Tìm kiếm không có kết quả | BH_TH21 | Kiểm tra thông báo khi không tìm thấy | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Tìm kiếm & Lọc | Lọc theo ngày tạo (date range) | BH_TH22 | Kiểm tra NDatePicker daterange lọc thuộc tính | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Tìm kiếm & Lọc | Làm mới bộ lọc | BH_TH23 | Kiểm tra reset tất cả bộ lọc về mặc định | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Tìm kiếm & Lọc | Phân trang thuộc tính | BH_TH24 | Kiểm tra chọn số items/trang 5/10/20/30/50 | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Export Excel Kích cỡ | BH_TH25 | Kiểm tra xuất Excel cho Kích cỡ | Function | File: Mã, Tên, Trạng thái, Ngày tạo | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Export Excel Thương hiệu | BH_TH26 | Kiểm tra xuất Excel cho Thương hiệu | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Export Excel Chất liệu | BH_TH27 | Kiểm tra xuất Excel cho Chất liệu | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Export Excel Xuất xứ | BH_TH28 | Kiểm tra xuất Excel cho Xuất xứ | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Export Excel Khóa | BH_TH29 | Kiểm tra xuất Excel cho Khóa | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Export Excel Họa tiết | BH_TH30 | Kiểm tra xuất Excel cho Họa tiết | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Kiểm tra không có Export cho Màu sắc | BH_TH31 | Kiểm tra Màu sắc không có nút Xuất Excel | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Kiểm tra không có Export cho Cổ áo | BH_TH32 | Kiểm tra Cổ áo không có nút Xuất Excel | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Xuất Excel | Kiểm tra không có Export cho Tay áo | BH_TH33 | Kiểm tra Tay áo không có nút Xuất Excel | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | INACTIVE trong dropdown | Thuộc tính INACTIVE không hiển thị trong dropdown tạo SP | BH_TH34 | Kiểm tra dropdown tạo sản phẩm chỉ hiển thị ACTIVE | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Luồng | CRUD thuộc tính hoàn chỉnh | LG_TH01 | Kiểm tra luồng: thêm → sửa → chuyển trạng thái INACTIVE → ACTIVE | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Luồng | Thuộc tính INACTIVE không xuất hiện khi tạo SP | LG_TH02 | Kiểm tra toggle + dropdown tạo SP không thấy INACTIVE | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Luồng | Tạo thuộc tính → dùng trong biến thể | LG_TH03 | Kiểm tra thuộc tính mới xuất hiện khi thêm biến thể | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Luồng | Xuất Excel thuộc tính | LG_TH04 | Kiểm tra xuất Excel Thương hiệu và nội dung file | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Luồng | Lọc theo tên + ngày tạo | LG_TH05 | Kiểm tra kết hợp lọc tên + date range + làm mới | Function |  | Ngô Việt Hoàng |
| Quản lý thuộc tính | Luồng | Tạo đủ 9 loại thuộc tính | LG_TH06 | Kiểm tra tạo lần lượt 9 loại thuộc tính, mã tự động sinh đúng ký hiệu | Function |  | Ngô Việt Hoàng |
