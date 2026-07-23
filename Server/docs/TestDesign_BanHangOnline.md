| Requirement Level 1<br>Yêu cầu cấp 1 | Requirement Level 2<br>Yêu cầu cấp 2 | Requirement Level 3<br>Yêu cầu cấp 3 | TC_ID<br>Mã TC | Test case description<br>Mô tả TC | Test Type<br>Kiểu TC | Note | Thành viên |
|---|---|---|---|---|---|---|---|
| Bán hàng online | Đăng ký tài khoản | Đăng ký thành công | DANGKY_01 | Kiểm tra đăng ký tài khoản mới với Họ tên, Tài khoản, Email, SĐT, Mật khẩu hợp lệ | Function | Họ tên [2;50], Email @gmail.com, SĐT 10 số, MK ≥ 6 ký tự | Ngô Việt Hoàng |
| Bán hàng online | Đăng ký tài khoản | Đăng ký thất bại (trùng tài khoản) | DANGKY_02 | Kiểm tra đăng ký thất bại khi tài khoản đã tồn tại | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng ký tài khoản | Đăng ký thất bại (trùng email) | DANGKY_03 | Kiểm tra đăng ký thất bại khi email đã được sử dụng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng ký tài khoản | Đăng ký thất bại (SĐT không hợp lệ) | DANGKY_04 | Kiểm tra đăng ký thất bại khi SĐT sai định dạng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng ký tài khoản | Đăng ký thất bại (bỏ trống trường) | DANGKY_05 | Kiểm tra đăng ký thất bại khi bỏ trống Họ tên/Tài khoản/Email/SĐT/Mật khẩu | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Xác thực OTP | Gửi mã OTP thành công | OTP_01 | Kiểm tra gửi mã OTP sau đăng ký, đếm ngược 60s | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Xác thực OTP | Nhập OTP đúng thành công | OTP_02 | Kiểm tra xác thực OTP thành công với mã 6 số đúng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Xác thực OTP | Nhập OTP sai thất bại | OTP_03 | Kiểm tra xác thực OTP thất bại khi nhập sai mã | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Xác thực OTP | Gửi lại OTP | OTP_04 | Kiểm tra gửi lại OTP sau khi hết thời gian chờ | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng nhập | Đăng nhập thành công | DANGNHAP_01 | Kiểm tra đăng nhập với tài khoản + mật khẩu đúng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng nhập | Đăng nhập thất bại (sai mật khẩu) | DANGNHAP_02 | Kiểm tra đăng nhập thất bại khi sai mật khẩu | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng nhập | Đăng nhập thất bại (tài khoản không tồn tại) | DANGNHAP_03 | Kiểm tra đăng nhập thất bại khi tài khoản không tồn tại | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đăng nhập | Đăng nhập thất bại (bỏ trống) | DANGNHAP_04 | Kiểm tra đăng nhập thất bại khi bỏ trống tài khoản/mật khẩu | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Trang chủ | Hiển thị hero slideshow | HOME_01 | Kiểm tra hero banner tự động chuyển ảnh mỗi 5s, có parallax | Function | 3 ảnh, tự động quay | Ngô Việt Hoàng |
| Bán hàng online | Trang chủ | Hiển thị sản phẩm carousel | HOME_02 | Kiểm tra danh sách sản phẩm dạng carousel, tự động trượt 3s | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Trang chủ | Click sản phẩm → chi tiết | HOME_03 | Kiểm tra click vào sản phẩm trên trang chủ chuyển đến ProductDetail | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Trang chủ | Add to cart từ trang chủ | HOME_04 | Kiểm tra thêm SP vào giỏ từ trang chủ (tự chọn variant đầu tiên) | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Hiển thị danh sách sản phẩm có phân trang | SP_LIST_01 | Kiểm tra grid sản phẩm, phân trang, thông tin (ảnh, tên, giá) | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Lọc theo thương hiệu | SP_LIST_02 | Kiểm tra lọc checkbox theo thương hiệu | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Lọc theo chất liệu | SP_LIST_03 | Kiểm tra lọc checkbox theo chất liệu | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Lọc theo cổ áo | SP_LIST_04 | Kiểm tra lọc checkbox theo cổ áo | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Lọc theo tay áo | SP_LIST_05 | Kiểm tra lọc checkbox theo tay áo | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Sắp xếp Mới nhất | SP_LIST_06 | Kiểm tra sắp xếp sản phẩm mới nhất | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Sắp xếp Bán chạy | SP_LIST_07 | Kiểm tra sắp xếp sản phẩm bán chạy | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Sắp xếp Giá Thấp-Cao | SP_LIST_08 | Kiểm tra sắp xếp giá tăng dần | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Sắp xếp Giá Cao-Thấp | SP_LIST_09 | Kiểm tra sắp xếp giá giảm dần | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Kết hợp lọc + sắp xếp | SP_LIST_10 | Kiểm tra lọc thương hiệu + sắp xếp giá cùng lúc | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Danh sách SP | Đặt lại bộ lọc | SP_LIST_11 | Kiểm tra click Đặt lại, reset hết checkbox lọc | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Hiển thị đúng thông tin sản phẩm | SP_DETAIL_01 | Kiểm tra ảnh, tên, giá, mô tả, màu sắc, kích cỡ, tồn kho | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Chọn màu cập nhật ảnh và size | SP_DETAIL_02 | Kiểm tra click swatch màu → ảnh đổi, size chỉ hiển thị có tồn kho | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Chọn size hiển thị giá và tồn kho | SP_DETAIL_03 | Kiểm tra chọn size → giá và SL tồn cập nhật | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Thêm vào giỏ hàng thành công | SP_DETAIL_04 | Kiểm tra thêm SP vào giỏ, hiệu ứng bay, tăng số lượng icon | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Thêm vào giỏ quá tồn kho | SP_DETAIL_05 | Kiểm tra không cho thêm khi số lượng > tồn kho | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Mua ngay | SP_DETAIL_06 | Kiểm tra click Mua ngay → redirect checkout với SP đã chọn | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết SP | Hiển thị phần đánh giá sản phẩm | SP_DETAIL_07 | Kiểm tra ReviewSection hiển thị đúng điểm TB, phân bố sao, danh sách review | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Hiển thị danh sách SP trong giỏ | CART_01 | Kiểm tra giỏ hàng hiển thị đúng SP, số lượng, đơn giá, thành tiền, tổng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Chọn tất cả / Bỏ chọn tất cả | CART_02 | Kiểm tra checkbox Chọn tất cả hoạt động đúng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Chọn từng sản phẩm để thanh toán | CART_03 | Kiểm tra chọn 1 số SP, tổng tiền chỉ tính SP đã chọn | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Tăng số lượng sản phẩm | CART_04 | Kiểm tra tăng số lượng, thành tiền cập nhật | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Giảm số lượng sản phẩm | CART_05 | Kiểm tra giảm số lượng (tối thiểu 1) | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Xóa sản phẩm khỏi giỏ | CART_06 | Kiểm tra xóa SP, giỏ hàng cập nhật | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Giỏ hàng trống | CART_07 | Kiểm tra thông báo "Giỏ hàng trống" + nút "Mua sắm ngay" | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Phát hiện giá thay đổi từ server | CART_08 | Kiểm tra khi giá SP thay đổi, hiển thị thông báo và cập nhật giá mới | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Pending banner hiển thị | CART_09 | Kiểm tra banner vàng xuất hiện khi có đơn VNPay chưa thanh toán | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giỏ hàng | Thanh toán ngay từ banner | CART_10 | Kiểm tra click Thanh toán ngay → redirect /customer/checkout với retryOrderId | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Hiển thị form checkout đúng | CHECKOUT_01 | Kiểm tra form: Họ tên, SĐT, Email, Tỉnh/TP, Quận/Huyện, Phường/Xã, Địa chỉ, Ghi chú, Hình thức thanh toán | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Tải danh sách Tỉnh/Thành phố | CHECKOUT_02 | Kiểm tra chọn Tỉnh/TP → tự động tải Quận/Huyện → Phường/Xã | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Đặt hàng COD thành công | CHECKOUT_03 | Kiểm tra đặt hàng COD với đầy đủ thông tin hợp lệ | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Đặt hàng VNPay thành công | CHECKOUT_04 | Kiểm tra đặt hàng VNPay, chuyển hướng đến cổng thanh toán | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Đặt hàng thất bại (bỏ trống họ tên) | CHECKOUT_05 | Kiểm tra validate bắt buộc Họ tên | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Đặt hàng thất bại (SĐT không hợp lệ) | CHECKOUT_06 | Kiểm tra validate SĐT 10 số, đầu 03/05/07/08/09 | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Đặt hàng thất bại (bỏ trống địa chỉ) | CHECKOUT_07 | Kiểm tra validate bắt buộc Địa chỉ | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Áp dụng voucher hợp lệ | CHECKOUT_08 | Kiểm tra áp dụng mã giảm giá, tổng tiền giảm đúng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Áp dụng voucher hết hạn | CHECKOUT_09 | Kiểm tra áp dụng mã hết hạn/sai, thông báo lỗi | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Bỏ chọn voucher | CHECKOUT_10 | Kiểm tra bỏ voucher, tổng tiền khôi phục | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Thanh toán | Tính phí ship | CHECKOUT_11 | Kiểm tra phí ship tự động tính theo địa chỉ | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Kết quả thanh toán | Thanh toán VNPay thành công | VNPAY_01 | Kiểm tra VNPay callback thành công, đơn chuyển CHO_XAC_NHAN | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Kết quả thanh toán | Thanh toán VNPay thất bại | VNPAY_02 | Kiểm tra VNPay thất bại, đơn giữ TAO_MOI | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Kết quả thanh toán | Hiển thị kết quả thành công | VNPAY_03 | Kiểm tra trang kết quả hiển thị đúng thông tin đơn hàng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Kết quả thanh toán | Hiển thị kết quả thất bại + nút thử lại | VNPAY_04 | Kiểm tra trang thất bại có nút thanh toán lại | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Hiển thị danh sách đơn hàng | ORDER_01 | Kiểm tra danh sách đơn hàng (mã, ngày, tổng tiền, trạng thái) | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Tab trạng thái có badge đếm | ORDER_02 | Kiểm tra tab Tất cả/Chờ xác nhận/Đã xác nhận/Đang giao/Đã giao/Đã hủy hiển thị đúng số lượng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Lọc theo tab trạng thái | ORDER_03 | Kiểm tra click tab → hiển thị đơn theo trạng thái | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Tìm kiếm đơn theo mã | ORDER_04 | Kiểm tra tìm kiếm đơn hàng theo mã | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Phân trang đơn hàng | ORDER_05 | Kiểm tra phân trang danh sách đơn hàng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Hủy đơn thành công | ORDER_06 | Kiểm tra hủy đơn ở trạng thái CHO_XAC_NHAN, nhập lý do | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Hủy đơn thất bại (không nhập lý do) | ORDER_07 | Kiểm tra validate bắt buộc nhập lý do hủy | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Đơn hàng của tôi | Mua lại đơn hàng | ORDER_08 | Kiểm tra click Mua lại → thêm SP vào giỏ, redirect giỏ hàng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Hiển thị step indicator | ORDER_DETAIL_01 | Kiểm tra step indicator: CHO_XAC_NHAN → DA_XAC_NHAN → DANG_GIAO_HANG → DA_GIAO_HANG → DA_HOAN_THANH | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Hiển thị thông tin giao hàng và sản phẩm | ORDER_DETAIL_02 | Kiểm tra thông tin GH, danh sách SP, tổng tiền, phí ship | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Hủy đơn từ chi tiết | ORDER_DETAIL_03 | Kiểm tra hủy đơn từ trang chi tiết | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Sửa thông tin GH COD thành công | ORDER_DETAIL_04 | Kiểm tra sửa tên, SĐT, địa chỉ cho đơn COD | Function | 1 lần, CHO_XAC_NHAN | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Sửa thông tin GH VNPay (chỉ tên, SĐT) | ORDER_DETAIL_05 | Kiểm tra VNPay chỉ sửa được tên và SĐT, không sửa địa chỉ | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Sửa thông tin GH lần 2 thất bại | ORDER_DETAIL_06 | Kiểm tra không cho sửa lần 2 | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Sửa sản phẩm trong đơn COD | ORDER_DETAIL_07 | Kiểm tra thay đổi số lượng SP trong đơn COD | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Thanh toán lại VNPay | ORDER_DETAIL_08 | Kiểm tra click Thanh toán lại → tạo URL VNPay mới | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Chi tiết đơn hàng | Mua lại từ chi tiết | ORDER_DETAIL_09 | Kiểm tra Mua lại từ trang chi tiết đơn hàng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Tra cứu đơn hàng (guest) | Tra cứu bằng mã đơn | TRACUU_01 | Kiểm tra guest tra cứu đơn bằng mã đơn hàng | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Tra cứu đơn hàng (guest) | Tra cứu bằng SĐT | TRACUU_02 | Kiểm tra guest tra cứu bằng số điện thoại | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Tra cứu đơn hàng (guest) | Tra cứu không có kết quả | TRACUU_03 | Kiểm tra thông báo khi không tìm thấy | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Tra cứu đơn hàng (guest) | Guest xem chi tiết (ẩn nút) | TRACUU_04 | Kiểm tra guest không thấy nút Sửa/Hủy (chỉ hủy khi CHO_XAC_NHAN) | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Tra cứu đơn hàng (guest) | Guest hủy đơn | TRACUU_05 | Kiểm tra guest hủy đơn thành công qua public API | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Auto-cancel | Đơn TAO_MOI quá 5 phút tự động hủy | AUTOCANCEL_01 | Kiểm tra scheduler auto-cancel đúng 5 phút | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Auto-cancel | Đơn không bị cancel trong 5 phút | AUTOCANCEL_02 | Kiểm tra đơn TAO_MOI còn trong thời gian cho phép | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Voucher | Hiển thị danh sách voucher | VOUCHER_01 | Kiểm tra trang voucher khách hàng hiển thị danh sách mã | Function |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang chủ đúng chính tả, rõ nét | GUI_DH01 | Kiểm tra tiêu đề, menu, banner, footer hiển thị đúng | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Header menu đầy đủ | GUI_DH02 | Kiểm tra menu: Trang chủ, Sản phẩm, Tin tức, Tra cứu đơn hàng, Liên hệ, icon giỏ hàng, user dropdown | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang sản phẩm đúng layout | GUI_DH03 | Kiểm tra grid SP, bộ lọc sidebar, sắp xếp, phân trang | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang chi tiết SP đúng layout | GUI_DH04 | Kiểm tra ảnh, swatch màu, size, số lượng, nút Thêm giỏ/Mua ngay, review section | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Modal đăng nhập/đăng ký đúng layout | GUI_DH05 | Kiểm tra AuthModal: tab Đăng nhập/Đăng ký, OTP verify | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang checkout đúng layout | GUI_DH06 | Kiểm tra form checkout: thông tin KH, địa chỉ, voucher, thanh toán, tổng tiền | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang giỏ hàng đúng layout | GUI_DH07 | Kiểm tra danh sách SP, checkbox, số lượng, tổng tiền, pending banner | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang đơn hàng đúng layout | GUI_DH08 | Kiểm tra tab trạng thái, danh sách, button Chi tiết/Mua lại/Hủy | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang chi tiết đơn hàng đúng layout | GUI_DH09 | Kiểm tra step indicator, thông tin GH, SP, button theo trạng thái | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Trang tra cứu đơn hàng đúng layout | GUI_DH10 | Kiểm tra form tra cứu, kết quả, phân trang | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Footer đầy đủ thông tin | GUI_DH11 | Kiểm tra footer: Elora Fashion, hotline, email, địa chỉ, © | GUI |  | Ngô Việt Hoàng |
| Bán hàng online | Giao diện | Màu sắc, icon rõ ràng | GUI_DH12 | Kiểm tra icon, chữ, màu sắc không mờ, hài hòa | GUI |  | Ngô Việt Hoàng |
