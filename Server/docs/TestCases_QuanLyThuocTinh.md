# TEST CASES – QUẢN LÝ THUỘC TÍNH (ROLE: ADMIN)

## Danh sách thuộc tính
| # | Tên thuộc tính | Endpoint | Ký hiệu |
|---|---------------|----------|---------|
| 1 | Màu sắc (Color) | `/api/v1/admin/mau-sac` | TH_MS |
| 2 | Kích cỡ (Size) | `/api/v1/admin/kich-co` | TH_KC |
| 3 | Thương hiệu (Brand) | `/api/v1/admin/thuong-hieu` | TH_TH |
| 4 | Xuất xứ (Origin) | `/api/v1/admin/xuat-xu` | TH_XX |
| 5 | Chất liệu (Material) | `/api/v1/admin/chat-lieu` | TH_CL |
| 6 | Cổ áo (Collar) | `/api/v1/admin/co-ao` | TH_CA |
| 7 | Tay áo (Sleeve) | `/api/v1/admin/tay-ao` | TH_TA |
| 8 | Khóa (Zipper) | `/api/v1/admin/khoa` | TH_K |
| 9 | Họa tiết (Pattern) | `/api/v1/admin/hoa-tiet` | TH_HT |

---

| ID | Test Title | Test Case Description | Test Case Procedure | Test Data | Expected Output | Actual Result | Video minh chứng | Inter-test case Dependence | Result 1 | Test date 1 | Result 2 | Test date 2 | Video minh chứng | Người thực hiện |
|----|-----------|----------------------|-------------------|-----------|----------------|--------------|------------------|---------------------------|----------|------------|----------|------------|------------------|-----------------|
| **KIỂM TRA GIAO DIỆN – DANH SÁCH THUỘC TÍNH** |
| GUI_TH01 | Kiểm tra hiển thị danh sách thuộc tính | Kiểm tra bảng danh sách cho tất cả 9 thuộc tính | Bước 1: Đăng nhập admin<br>Bước 2: Lần lượt vào từng mục: Màu sắc, Kích cỡ, Thương hiệu, Xuất xứ, Chất liệu, Cổ áo, Tay áo, Khóa, Họa tiết<br>Bước 3: Kiểm tra bảng | N/A | Mỗi trang hiển thị bảng gồm: STT, Mã, Tên, Trạng thái (NTag xanh/đỏ), Ngày tạo, Hành động (Sửa + NSwitch). Có phân trang | | | | | | | | | Ngô Việt Hoàng |
| GUI_TH02 | Kiểm tra tìm kiếm thuộc tính | Kiểm tra ô tìm kiếm theo tên trên từng trang thuộc tính | Bước 1: Vào bất kỳ trang thuộc tính nào<br>Bước 2: Nhập tên vào ô tìm kiếm<br>Bước 3: Nhấn Enter | Tên: "Cotton" (trang Chất liệu) | Danh sách lọc hiển thị đúng thuộc tính có tên chứa "Cotton" | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH03 | Kiểm tra tab lọc trạng thái | Kiểm tra tab Tất cả / Hoạt động / Không hoạt động | Bước 1: Vào bất kỳ trang thuộc tính<br>Bước 2: Click từng tab | N/A | Tab Tất cả: toàn bộ. Tab Hoạt động: chỉ ACTIVE. Tab Không hoạt động: chỉ INACTIVE | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH04 | Kiểm tra phân trang thuộc tính | Kiểm tra phân trang khi danh sách > số lượng/trang | Bước 1: Vào trang thuộc tính có nhiều dữ liệu<br>Bước 2: Kiểm tra phân trang | N/A | Phân trang hiển thị, click chuyển trang thành công, chọn 5/10/20/30/50 items/trang | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH05 | Kiểm tra filter card trên danh sách | Kiểm tra giao diện bộ lọc đầy đủ | Bước 1: Vào bất kỳ trang thuộc tính<br>Bước 2: Kiểm tra filter card | N/A | Filter card gồm: input tìm kiếm, date range picker, nút Làm mới (reset) | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA GIAO DIỆN – MODAL THÊM/SỬA** |
| GUI_TH06 | Kiểm tra modal thêm thuộc tính | Kiểm tra giao diện modal thêm mới cho các thuộc tính | Bước 1: Click "Thêm" trên bất kỳ trang thuộc tính nào<br>Bước 2: Kiểm tra form | N/A | Modal hiển thị: ô nhập Tên (bắt buộc), tự động focus vào input, nút "Lưu" và "Hủy". Validate bằng NForm + FormRules | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH07 | Kiểm tra modal sửa thuộc tính | Kiểm tra giao diện modal cập nhật | Bước 1: Click "Sửa" trên 1 dòng<br>Bước 2: Kiểm tra form | N/A | Modal hiển thị đúng tên cũ, có thể chỉnh sửa | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH08 | Kiểm tra modal màu sắc có color picker | Kiểm tra Màu sắc có thêm trường mã màu hex | Bước 1: Vào trang Màu sắc → Click "Thêm"<br>Bước 2: Kiểm tra form | N/A | Modal có thêm trường "Mã màu Hex" với ô nhập và NColorPicker, hiển thị bảng màu, click chọn tự động cập nhật mã hex | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH09 | Kiểm tra modal kích cỡ có select dropdown | Kiểm tra Kích cỡ chỉ cho chọn từ danh sách XS/S/M/L/XL/XXL | Bước 1: Vào trang Kích cỡ → Click "Thêm"<br>Bước 2: Kiểm tra form | N/A | Trường Tên là NSelect với các lựa chọn: XS, S, M, L, XL, XXL, không cho nhập tay | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| GUI_TH10 | Kiểm tra thanh trạng thái dùng NRadioGroup | Kiểm tra Cổ áo, Họa tiết dùng NRadioGroup thay vì NTag tabs | Bước 1: Vào trang Cổ áo hoặc Họa tiết<br>Bước 2: Kiểm tra thanh trạng thái | N/A | Thanh trạng thái hiển thị dạng NRadioGroup (không phải NTag tabs) | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA CHỨC NĂNG – CRUD THUỘC TÍNH (ÁP DỤNG CHO TẤT CẢ 9 LOẠI)** |
| BH_TH01 | Thêm thuộc tính mới | Kiểm tra tạo mới thuộc tính thành công | Bước 1: Click "Thêm"<br>Bước 2: Nhập tên hợp lệ<br>Bước 3: Lưu | Tên: "Cotton" (Chất liệu) | Thuộc tính tạo thành công, mã tự động sinh (CL+STT), trạng thái ACTIVE, xuất hiện trong danh sách | | | | | | | | | Ngô Việt Hoàng |
| BH_TH02 | Thêm thuộc tính trùng tên | Kiểm tra không cho tạo thuộc tính với tên đã tồn tại | Bước 1: Click "Thêm"<br>Bước 2: Nhập tên đã tồn tại<br>Bước 3: Lưu | Tên trùng với thuộc tính đã có | Thông báo lỗi "Tên đã tồn tại", không tạo được | | | BH_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH03 | Thêm thuộc tính với tên không hợp lệ | Kiểm tra validate tên: 2-100 ký tự, phải có chữ | Bước 1: Click "Thêm"<br>Bước 2: Nhập tên 1 ký tự<br>Bước 3: Nhập tên toàn số<br>Bước 4: Nhập tên có ký tự đặc biệt không cho phép | Tên: "A", "123", "@#$%" | Thông báo lỗi tương ứng, không tạo được | | | | | | | | | Ngô Việt Hoàng |
| BH_TH04 | Thêm thuộc tính với tên biên dưới 2 ký tự | Kiểm tra validate biên dưới | Bước 1: Thêm với tên 2 ký tự (hợp lệ)<br>Bước 2: Thêm với tên 1 ký tự (không hợp lệ) | Tên: "Lụ" (2 ký tự), "L" (1 ký tự) | 2 ký tự: thành công. 1 ký tự: báo lỗi | | | | | | | | | Ngô Việt Hoàng |
| BH_TH05 | Thêm thuộc tính với tên biên trên 100 ký tự | Kiểm tra validate biên trên | Bước 1: Thêm với tên 100 ký tự<br>Bước 2: Thêm với tên 101 ký tự | Tên 100 ký tự, 101 ký tự | 100 ký tự: thành công. 101 ký tự: báo lỗi | | | | | | | | | Ngô Việt Hoàng |
| BH_TH06 | Thêm thuộc tính với tên có khoảng trắng đầu/cuối | Kiểm tra auto trim | Bước 1: Thêm với tên có khoảng trắng đầu và cuối | Tên: "  Cotton  " | Tên được trim, lưu thành công "Cotton" | | | BH_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH07 | Cập nhật thuộc tính | Kiểm tra sửa tên thuộc tính | Bước 1: Click "Sửa" trên 1 thuộc tính<br>Bước 2: Nhập tên mới<br>Bước 3: Lưu | Tên mới hợp lệ | Thuộc tính cập nhật thành công, tên mới hiển thị trong danh sách | | | BH_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH08 | Cập nhật thuộc tính trùng tên | Kiểm tra sửa tên bị trùng | Bước 1: Sửa thuộc tính<br>Bước 2: Nhập tên trùng với thuộc tính khác<br>Bước 3: Lưu | Tên trùng | Thông báo lỗi "Tên đã tồn tại" | | | BH_TH01, BH_TH07 | | | | | | Ngô Việt Hoàng |
| BH_TH09 | Chuyển trạng thái thuộc tính | Kiểm tra toggle ACTIVE ↔ INACTIVE từ NSwitch | Bước 1: Click NSwitch trên 1 thuộc tính đang ACTIVE<br>Bước 2: Xác nhận<br>Bước 3: Click NSwitch thuộc tính đang INACTIVE | N/A | ACTIVE → INACTIVE (Không hoạt động). INACTIVE → ACTIVE (Hoạt động). Giao diện cập nhật ngay | | | BH_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH10 | Hủy xác nhận khi đổi trạng thái | Kiểm tra cancel không làm thay đổi | Bước 1: Click NSwitch<br>Bước 2: Click Hủy trong dialog | N/A | Trạng thái giữ nguyên | | | BH_TH09 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA CHỨC NĂNG – ĐẶC THÙ MÀU SẮC** |
| BH_TH11 | Thêm màu sắc với mã hex hợp lệ | Kiểm tra tạo màu với mã hex đúng #RRGGBB | Bước 1: Vào trang Màu sắc → Thêm<br>Bước 2: Nhập tên màu, nhập mã hex<br>Bước 3: Lưu | Tên: "Xanh Navy", Hex: #000080 | Màu sắc tạo thành công, hiển thị đúng mã hex | | | | | | | | | Ngô Việt Hoàng |
| BH_TH12 | Thêm màu sắc với mã hex không hợp lệ | Kiểm tra validate mã hex sai | Bước 1: Thêm màu<br>Bước 2: Nhập hex sai: #GGG, #1234, 123456, không có # | Hex: "#GGG", "#1234", "123456", "GGG" | Thông báo lỗi "Mã màu không hợp lệ", không tạo được | | | | | | | | | Ngô Việt Hoàng |
| BH_TH13 | Thêm màu sắc trùng mã hex | Kiểm tra mã hex duy nhất | Bước 1: Thêm màu với mã hex đã tồn tại | Hex: #000080 (đã có) | Thông báo lỗi "Mã màu đã tồn tại" | | | BH_TH11 | | | | | | Ngô Việt Hoàng |
| BH_TH14 | Thêm màu sắc trùng tên | Kiểm tra tên màu duy nhất | Bước 1: Thêm màu với tên đã tồn tại | Tên: "Xanh Navy" (đã có) | Thông báo lỗi "Tên đã tồn tại" | | | BH_TH11 | | | | | | Ngô Việt Hoàng |
| BH_TH15 | Chọn màu từ NColorPicker | Kiểm tra color picker cập nhật mã hex | Bước 1: Thêm màu → click NColorPicker<br>Bước 2: Chọn màu từ bảng màu | Chọn màu đỏ từ picker | Mã hex tự động cập nhật #FF0000 | | | GUI_TH08 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA CHỨC NĂNG – ĐẶC THÙ KÍCH CỠ** |
| BH_TH16 | Thêm kích cỡ từ danh sách cho phép | Kiểm tra chỉ cho phép XS/S/M/L/XL/XXL | Bước 1: Vào trang Kích cỡ → Thêm<br>Bước 2: Chọn từ NSelect | Các giá trị: XS, S, M, L, XL, XXL | Kích cỡ tạo thành công, lưu uppercase | | | | | | | | | Ngô Việt Hoàng |
| BH_TH17 | Thêm kích cỡ không nằm trong danh sách | Kiểm tra từ chối kích cỡ không hợp lệ | Bước 1: Thử nhập tay kích cỡ không hợp lệ | Kích cỡ: "XXXL", "FREE" | NSelect chỉ hiển thị XS/S/M/L/XL/XXL, không cho nhập tay | | | | | | | | | Ngô Việt Hoàng |
| BH_TH18 | Thêm kích cỡ trùng tên | Kiểm tra không trùng tên | Bước 1: Thêm size "M" đã tồn tại | Size: "M" | Thông báo lỗi "Tên đã tồn tại" | | | BH_TH16 | | | | | | Ngô Việt Hoàng |
| BH_TH19 | Thêm kích cỡ không phân biệt hoa/thường | Kiểm tra case insensitive | Bước 1: Thêm size "m" (chữ thường) | Size: "m" | Lưu uppercase thành "M", báo trùng nếu "M" đã tồn tại | | | BH_TH16 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA CHỨC NĂNG – TÌM KIẾM & LỌC** |
| BH_TH20 | Tìm kiếm thuộc tính có kết quả | Kiểm tra chức năng tìm kiếm theo tên | Bước 1: Nhập từ khóa tìm kiếm<br>Bước 2: Kiểm tra kết quả | Từ khóa: "Cotton" | Danh sách hiển thị các thuộc tính có tên chứa "Cotton" | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH21 | Tìm kiếm không có kết quả | Kiểm tra thông báo khi không tìm thấy | Bước 1: Nhập từ khóa không tồn tại<br>Bước 2: Kiểm tra | Từ khóa: "XXXXXXXXX" | Thông báo "Không tìm thấy dữ liệu" hoặc bảng trống | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH22 | Lọc theo ngày tạo (date range) | Kiểm tra NDatePicker daterange | Bước 1: Chọn khoảng ngày từ NDatePicker<br>Bước 2: Kiểm tra danh sách | Khoảng ngày: 01/01/2024 - 31/12/2024 | Chỉ hiển thị thuộc tính tạo trong khoảng ngày | | | GUI_TH05 | | | | | | Ngô Việt Hoàng |
| BH_TH23 | Làm mới bộ lọc | Kiểm tra reset tất cả bộ lọc | Bước 1: Đã chọn tìm kiếm + date range<br>Bước 2: Click "Làm mới" | N/A | Bộ lọc reset về mặc định, hiển thị toàn bộ danh sách | | | BH_TH22 | | | | | | Ngô Việt Hoàng |
| BH_TH24 | Phân trang thuộc tính | Kiểm tra chọn số items/trang | Bước 1: Vào trang có nhiều dữ liệu<br>Bước 2: Chọn 5 items/trang<br>Bước 3: Chọn 50 items/trang | N/A | Phân trang hoạt động đúng, chuyển trang thành công | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA CHỨC NĂNG – XUẤT EXCEL** |
| BH_TH25 | Export Excel Kích cỡ | Kiểm tra xuất Excel cho Kích cỡ | Bước 1: Vào trang Kích cỡ<br>Bước 2: Click "Xuất Excel"<br>Bước 3: Mở file | N/A | File Excel tải xuống, gồm: Mã, Tên, Trạng thái, Ngày tạo | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH26 | Export Excel Thương hiệu | Kiểm tra xuất Excel cho Thương hiệu | Bước 1: Vào trang Thương hiệu<br>Bước 2: Click "Xuất Excel"<br>Bước 3: Mở file | N/A | File Excel tải xuống, gồm: Mã, Tên, Trạng thái, Ngày tạo | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH27 | Export Excel Chất liệu | Kiểm tra xuất Excel cho Chất liệu | Bước 1: Vào trang Chất liệu<br>Bước 2: Click "Xuất Excel"<br>Bước 3: Mở file | N/A | File Excel tải xuống, nội dung đúng | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH28 | Export Excel Xuất xứ | Kiểm tra xuất Excel cho Xuất xứ | Bước 1: Vào trang Xuất xứ → Xuất Excel | N/A | File Excel tải xuống thành công | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH29 | Export Excel Khóa | Kiểm tra xuất Excel cho Khóa | Bước 1: Vào trang Khóa → Xuất Excel | N/A | File Excel tải xuống thành công | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH30 | Export Excel Họa tiết | Kiểm tra xuất Excel cho Họa tiết | Bước 1: Vào trang Họa tiết → Xuất Excel | N/A | File Excel tải xuống thành công | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH31 | Kiểm tra không có nút Export cho Màu sắc | Kiểm tra Màu sắc không có chức năng xuất Excel | Bước 1: Vào trang Màu sắc | N/A | Không có nút "Xuất Excel" trên trang Màu sắc | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH32 | Kiểm tra không có nút Export cho Cổ áo | Kiểm tra Cổ áo không có xuất Excel | Bước 1: Vào trang Cổ áo | N/A | Không có nút "Xuất Excel" | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| BH_TH33 | Kiểm tra không có nút Export cho Tay áo | Kiểm tra Tay áo không có xuất Excel | Bước 1: Vào trang Tay áo | N/A | Không có nút "Xuất Excel" | | | GUI_TH01 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA CHỨC NĂNG – INACTIVE KHÔNG HIỂN THỊ TRONG DROPDOWN** |
| BH_TH34 | Thuộc tính INACTIVE không hiển thị trong dropdown tạo SP | Kiểm tra dropdown tạo sản phẩm chỉ hiển thị ACTIVE | Bước 1: Chuyển 1 thuộc tính sang INACTIVE<br>Bước 2: Vào trang Thêm sản phẩm<br>Bước 3: Mở dropdown tương ứng | N/A | Thuộc tính INACTIVE không hiển thị trong dropdown | | | BH_TH09, BH_SP01 | | | | | | Ngô Việt Hoàng |
| **KIỂM TRA LUỒNG – THUỘC TÍNH** |
| LG_TH01 | Luồng CRUD thuộc tính hoàn chỉnh | Kiểm tra toàn bộ luồng: thêm → sửa → chuyển trạng thái | Bước 1: Thêm thuộc tính mới (Chất liệu "Lụa")<br>Bước 2: Kiểm tra xuất hiện trong danh sách (ACTIVE)<br>Bước 3: Sửa tên<br>Bước 4: Chuyển sang INACTIVE<br>Bước 5: Chuyển lại ACTIVE | Tên: "Lụa" → "Lụa Cao Cấp" | Thành công qua từng bước: tạo → sửa → INACTIVE → ACTIVE | | | BH_TH01, BH_TH07, BH_TH09 | | | | | | Ngô Việt Hoàng |
| LG_TH02 | Luồng thuộc tính INACTIVE không xuất hiện khi tạo SP | Kiểm tra toàn bộ luồng toggle + kiểm tra dropdown | Bước 1: Chuyển 1 thuộc tính sang INACTIVE<br>Bước 2: Vào trang Thêm sản phẩm<br>Bước 3: Mở dropdown tương ứng | N/A | Thuộc tính INACTIVE không hiển thị trong dropdown | | | BH_TH09, BH_SP01 | | | | | | Ngô Việt Hoàng |
| LG_TH03 | Luồng tạo thuộc tính → dùng trong biến thể | Kiểm tra thuộc tính mới tạo xuất hiện khi thêm biến thể | Bước 1: Tạo màu sắc mới ("Xanh Mint")<br>Bước 2: Vào chi tiết SP → Thêm biến thể<br>Bước 3: Mở dropdown Màu sắc | Màu: "Xanh Mint" | Màu sắc mới xuất hiện trong dropdown, có thể chọn và lưu được | | | BH_TH11, BH_SP16 | | | | | | Ngô Việt Hoàng |
| LG_TH04 | Luồng xuất Excel thuộc tính | Kiểm tra xuất Excel cho Thương hiệu | Bước 1: Vào trang Thương hiệu<br>Bước 2: Click "Xuất Excel"<br>Bước 3: Mở file | N/A | File Excel tải thành công, dữ liệu chính xác | | | BH_TH26 | | | | | | Ngô Việt Hoàng |
| LG_TH05 | Luồng lọc theo tên + ngày tạo | Kiểm tra kết hợp lọc | Bước 1: Nhập tên + chọn date range<br>Bước 2: Làm mới bộ lọc | Tên: "Cotton", ngày: 01/01-31/12/2024 | Lọc kết hợp hoạt động, làm mới reset thành công | | | BH_TH20, BH_TH22, BH_TH23 | | | | | | Ngô Việt Hoàng |
| LG_TH06 | Luồng tạo đủ 9 loại thuộc tính | Kiểm tra tạo lần lượt 9 loại thuộc tính | Bước 1: Tạo 1 thuộc tính cho mỗi loại<br>Bước 2: Kiểm tra cả 9 đều ACTIVE | Mỗi loại tên hợp lệ | Cả 9 thuộc tính tạo thành công, mã tự động sinh đúng ký hiệu | | | BH_TH01 | | | | | | Ngô Việt Hoàng |
