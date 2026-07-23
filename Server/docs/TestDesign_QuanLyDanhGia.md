?﻿| Requirement Level 1<br>Yêu cầu cấp 1 | Requirement Level 2<br>Yêu cầu cấp 2 | Requirement Level 3<br>Yêu cầu cấp 3 | TC_ID<br>Mã TC | Test case description<br>Mô tả TC | Test Type<br>Kiểu TC | Note | Thành viên |
|---|---|---|---|---|---|---|---|
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá từ CHO_DUYET sang HIEN_THI thành công | DUYET_DG01 | Kiểm tra duyệt đánh giá đang chờ duyệt thành công, đánh giá hiển thị công khai | Function | Trạng thái: CHO_DUYET → HIEN_THI | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Ẩn đánh giá từ HIEN_THI sang AN thành công | DUYET_DG02 | Kiểm tra ẩn đánh giá đang hiển thị, đánh giá không còn công khai | Function | HIEN_THI → AN | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Hiện lại đánh giá từ AN sang HIEN_THI thành công | DUYET_DG03 | Kiểm tra hiển thị lại đánh giá đã ẩn | Function | AN → HIEN_THI | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Chuyển đánh giá HIEN_THI sang CHO_DUYET thành công | DUYET_DG04 | Kiểm tra đưa đánh giá về trạng thái chờ duyệt | Function | HIEN_THI → CHO_DUYET | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Chuyển đánh giá AN sang CHO_DUYET thành công | DUYET_DG05 | Kiểm tra đưa đánh giá đã ẩn về chờ duyệt | Function | AN → CHO_DUYET | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá AI = OK tự động HIEN_THI | DUYET_DG06 | Kiểm tra đánh giá có AI kết quả OK tự động được duyệt HIEN_THI | Function | AI moderation: OK → HIEN_THI | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá AI = BAD tự động AN | DUYET_DG07 | Kiểm tra đánh giá có AI kết quả BAD tự động chuyển AN | Function | AI: BAD → AN | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá AI = SPAM tự động AN | DUYET_DG08 | Kiểm tra đánh giá có AI kết quả SPAM tự động chuyển AN | Function | AI: SPAM → AN | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá AI timeout/lỗi tự động CHO_DUYET | DUYET_DG09 | Kiểm tra khi AI moderation timeout/error, đánh giá chuyển CHO_DUYET chờ admin duyệt | Function | AI lỗi → CHO_DUYET | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Cập nhật điểm trung bình sản phẩm khi duyệt/ẩn | DUYET_DG10 | Kiểm tra điểm trung bình và số lượng đánh giá sản phẩm thay đổi khi duyệt hoặc ẩn đánh giá | Function | Chỉ HIEN_THI được tính vào điểm TB | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá có ảnh kèm theo | DUYET_DG11 | Kiểm tra duyệt đánh giá có ảnh, ảnh hiển thị công khai | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Ẩn đánh giá có ảnh | DUYET_DG12 | Kiểm tra ẩn đánh giá có ảnh, ảnh không còn hiển thị | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá với nội dung vi phạm | DUYET_DG14 | Kiểm tra duyệt đánh giá có nội dung vi phạm (chửi thề, nhạy cảm) nhưng admin vẫn có thể duyệt thủ công | Function | Admin có quyền override AI | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Đánh giá 5 sao có nội dung tốt | DUYET_DG15 | Kiểm tra duyệt đánh giá 5 sao, AI OK, tự động HIEN_THI | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Đánh giá 1 sao có nội dung tiêu cực | DUYET_DG16 | Kiểm tra đánh giá 1 sao nội dung tiêu cực, AI có thể đánh giá BAD → AN | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Duyệt đánh giá không có nội dung (chỉ sao) | DUYET_DG17 | Kiểm tra duyệt đánh giá chỉ có số sao, không có text | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Hủy thao tác duyệt/ẩn | DUYET_DG18 | Kiểm tra click Hủy trong dialog xác nhận, trạng thái giữ nguyên | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Đánh giá mới từ khách hàng tự động CHO_DUYET | DUYET_DG19 | Kiểm tra đánh giá khách hàng gửi lên ban đầu ở trạng thái CHO_DUYET | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Duyệt đánh giá | Chuyển trạng thái từ AN → CHO_DUYET → HIEN_THI | DUYET_DG20 | Kiểm tra luồng duyệt nhiều bước: Ẩn → Chờ duyệt → Hiển thị | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi đánh giá HIEN_THI thành công | PH_DG01 | Kiểm tra admin gửi phản hồi cho đánh giá HIEN_THI thành công | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi đánh giá AN thành công | PH_DG02 | Kiểm tra admin gửi phản hồi cho đánh giá đã ẩn | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi đánh giá thất bại (bỏ trống nội dung) | PH_DG03 | Kiểm tra phản hồi thất bại khi bỏ trống nội dung | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi đánh giá thất bại (nội dung chỉ khoảng trắng) | PH_DG04 | Kiểm tra phản hồi thất bại khi nội dung chỉ là khoảng trắng | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi với nội dung tối đa | PH_DG05 | Kiểm tra gửi phản hồi với nội dung dài (500 ký tự) | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Sửa phản hồi thành công | PH_DG06 | Kiểm tra admin sửa lại nội dung phản hồi đã gửi | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Sửa phản hồi thất bại (bỏ trống) | PH_DG07 | Kiểm tra sửa phản hồi thất bại khi nội dung rỗng | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Xóa phản hồi thành công | PH_DG08 | Kiểm tra admin xóa phản hồi đã gửi | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi hiển thị đúng ngày giờ | PH_DG09 | Kiểm tra thông tin ngày phản hồi hiển thị chính xác | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Phản hồi đánh giá | Phản hồi có chứa ký tự đặc biệt | PH_DG10 | Kiểm tra phản hồi với nội dung chứa ký tự đặc biệt, emoji | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa 1 đánh giá HIEN_THI thành công | XOA_DG01 | Kiểm tra xóa vĩnh viễn đánh giá đang hiển thị, biến mất khỏi danh sách và CSDL | Function | Hard delete | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa 1 đánh giá AN thành công | XOA_DG02 | Kiểm tra xóa vĩnh viễn đánh giá đã ẩn | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa 1 đánh giá CHO_DUYET thành công | XOA_DG03 | Kiểm tra xóa vĩnh viễn đánh giá đang chờ duyệt | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa đánh giá cập nhật điểm TB sản phẩm | XOA_DG04 | Kiểm tra điểm trung bình sản phẩm cập nhật sau khi xóa đánh giá | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa đánh giá có phản hồi | XOA_DG05 | Kiểm tra xóa đánh giá đã có phản hồi admin, phản hồi cũng bị xóa | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa đánh giá có ảnh | XOA_DG06 | Kiểm tra xóa đánh giá có ảnh, ảnh cũng bị xóa | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Hủy xóa (cancel dialog) | XOA_DG07 | Kiểm tra click Hủy trong dialog xác nhận xóa, đánh giá không bị xóa | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Xóa đánh giá | Xóa đánh giá không tồn tại (đã bị xóa trước đó) | XOA_DG09 | Kiểm tra xóa đánh giá đã bị xóa, thông báo lỗi | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Tìm kiếm đánh giá theo nội dung có kết quả | TK_DG01 | Kiểm tra tìm kiếm đánh giá theo từ khóa nội dung | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Tìm kiếm đánh giá theo tên khách hàng | TK_DG02 | Kiểm tra tìm kiếm theo tên người đánh giá | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Tìm kiếm đánh giá không có kết quả | TK_DG03 | Kiểm tra tìm kiếm với từ khóa không tồn tại | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo trạng thái HIEN_THI | TK_DG04 | Kiểm tra lọc đánh giá HIEN_THI | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo trạng thái AN | TK_DG05 | Kiểm tra lọc đánh giá AN | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo trạng thái CHO_DUYET | TK_DG06 | Kiểm tra lọc đánh giá CHO_DUYET | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo số sao | TK_DG07 | Kiểm tra lọc đánh giá theo số sao (1-5) | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo sản phẩm | TK_DG08 | Kiểm tra lọc đánh giá theo tên sản phẩm | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo AI kết quả = OK | TK_DG09 | Kiểm tra lọc đánh giá AI phân loại OK | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo AI kết quả = BAD | TK_DG10 | Kiểm tra lọc đánh giá AI phân loại BAD | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Lọc đánh giá theo AI kết quả = SPAM | TK_DG11 | Kiểm tra lọc đánh giá AI phân loại SPAM | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Kết hợp lọc trạng thái + số sao | TK_DG12 | Kiểm tra lọc HIEN_THI + 5 sao cùng lúc | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Kết hợp lọc sản phẩm + AI kết quả | TK_DG13 | Kiểm tra lọc theo sản phẩm + AI = BAD | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Kết hợp tìm kiếm + lọc trạng thái | TK_DG14 | Kiểm tra tìm từ khóa + lọc HIEN_THI | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Làm mới bộ lọc | TK_DG15 | Kiểm tra click Làm mới reset bộ lọc và hiển thị toàn bộ danh sách | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Sắp xếp theo ngày tạo (mới nhất) | TK_DG16 | Kiểm tra sort mới nhất lên đầu | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Sắp xếp theo ngày tạo (cũ nhất) | TK_DG17 | Kiểm tra sort cũ nhất lên đầu | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Sắp xếp theo số sao (cao→thấp) | TK_DG18 | Kiểm tra sort sao giảm dần | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Phân trang chuyển trang | TK_DG19 | Kiểm tra phân trang hoạt động đúng, số items/trang | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Tìm kiếm | Phân trang không có dữ liệu | TK_DG20 | Kiểm tra phân trang hiển thị "Không có dữ liệu" khi danh sách rỗng | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Chi tiết đánh giá | Xem chi tiết đánh giá HIEN_THI | DETAIL_DG01 | Kiểm tra modal chi tiết hiển thị đúng: Nội dung, Ảnh, Số sao, Ngày tạo, AI kết quả, Phản hồi | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Chi tiết đánh giá | Xem chi tiết đánh giá có ảnh | DETAIL_DG02 | Kiểm tra ảnh trong đánh giá hiển thị đúng trong modal | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Chi tiết đánh giá | Xem chi tiết đánh giá có phản hồi | DETAIL_DG03 | Kiểm tra phản hồi admin hiển thị đúng trong modal | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Chi tiết đánh giá | Xem chi tiết đánh giá không có nội dung | DETAIL_DG04 | Kiểm tra đánh giá chỉ có sao không có text, hiển thị "Không có nội dung" | Function |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Tiêu đề "Quản lý đánh giá" đúng chính tả, rõ nét | GUI_DG01 | Kiểm tra giao diện màn đánh giá hiển thị đúng chính tả | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Button, icon Duyệt, Ẩn, Xóa, Phản hồi rõ nét | GUI_DG02 | Kiểm tra các nút chức năng hiển thị rõ nét | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Bảng danh sách đầy đủ cột | GUI_DG03 | Kiểm tra bảng có đủ cột: STT, Sản phẩm, Khách hàng, Nội dung, Số sao, Trạng thái, AI phân loại, Ngày tạo, Thao tác | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Bộ lọc đầy đủ | GUI_DG04 | Kiểm tra bộ lọc gồm: Tìm kiếm, Trạng thái, Số sao, Sản phẩm, AI kết quả, Nút Làm mới | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Phân trang đồng bộ | GUI_DG05 | Kiểm tra phân trang hiển thị đồng bộ, số items/trang | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Modal chi tiết đánh giá đúng layout | GUI_DG06 | Kiểm tra modal chi tiết: Nội dung, Ảnh, AI kết quả, Phản hồi admin, nút Đóng | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Màu sắc chữ, icon rõ ràng | GUI_DG07 | Kiểm tra màu sắc, icon hiển thị rõ không mờ | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | Tab trạng thái active đúng màu | GUI_DG08 | Kiểm tra tab trạng thái: Tất cả, HIEN_THI (xanh), AN (đỏ), CHO_DUYET (cam) | GUI |  | Ngô Việt Hoàng |
| Quản lý đánh giá | Giao diện | NTag AI phân loại hiển thị đúng màu | GUI_DG09 | Kiểm tra AI OK (xanh), BAD (đỏ), SPAM (xám), Lỗi (cam) | GUI |  | Ngô Việt Hoàng |