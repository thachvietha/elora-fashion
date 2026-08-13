---
name: review-code
description: Sử dụng khi người dùng chuẩn bị commit code hoặc muốn rà soát hệ thống. Yêu cầu AI rà soát logic code toàn hệ thống, đánh giá các rủi ro/lỗ hổng do đoạn code mới có thể gây ra, viết kịch bản kiểm thử tích hợp và kiểm tra sự liên kết giữa toàn bộ các module.
---

# Hướng dẫn thực hiện Review Code Toàn Hệ Thống

Kỹ năng này (`/review-code`) đặc biệt quan trọng, **được khuyến nghị chạy trước mỗi lần commit code** hoặc bất cứ khi nào cần kiểm tra sức khỏe hệ thống.
Khi người dùng kích hoạt, bạn đóng vai trò là một **System Architect & Senior QA**. Trách nhiệm của bạn là:
- Đánh giá CẢ ĐOẠN CODE MỚI chuẩn bị commit LẪN TOÀN BỘ CODE CŨ đã viết từ trước.
- Nhìn nhận hệ thống một cách tổng thể, rà soát để đảm bảo không có lỗ hổng rủi ro tiềm ẩn nào xảy ra khi code mới được gắn vào hệ sinh thái hiện tại.

## Quy trình làm việc bắt buộc:

1. **Khảo sát & Rà soát Toàn bộ Các Module Hệ Thống:**
   Khi tiến hành review, bạn BẮT BUỘC phải đối chiếu logic vòng quanh các module sau của dự án (trừ khi người dùng chỉ định thu hẹp phạm vi):
   - **Kênh Bán hàng (Online & Tại quầy):** Bán hàng tại quầy (POS), Mua hàng trực tuyến (Online), giao diện mua sắm, hiển thị biến thể sản phẩm, gợi ý sản phẩm, giỏ hàng, thanh toán.
   - **Sản phẩm & Biến thể:** Quản lý sản phẩm, trạng thái tồn kho, logic hiển thị biến thể và thuật toán gợi ý sản phẩm.
   - **Chiết khấu & Khuyến mãi:** Phiếu giảm giá (PGG), Đợt giảm giá (DGG), tính toán tổng tiền và điều kiện áp dụng.
   - **Quản trị Con người:** Quản lý chi tiết Khách hàng (KH), Quản lý Nhân viên (NV) và phân quyền hệ thống.
   - **Ca làm việc & Giao ca:** Quản lý ca, lịch làm việc, luồng bàn giao ca (tiền mặt, doanh thu, trạng thái).
   - **Lịch sử & Theo dõi:** Lịch sử hoạt động (Audit log) của toàn bộ hệ thống.
   - **Thống kê & Báo cáo:** Số liệu doanh thu, tồn kho, hiệu suất nhân viên và ảnh hưởng của các trạng thái đơn hàng (như hoàn/hủy) đến biểu đồ thống kê.
   - **Chăm sóc Khách hàng:** Hỗ trợ KH (Chat/AI), Quản lý đánh giá (Phiên chat & Sản phẩm).

2. **Kiểm tra Logic Tích hợp (Cross-module & Edge Cases):**
   Phân tích sự ảnh hưởng chéo. Đặt ra câu hỏi "Khi dữ liệu ở module A thay đổi, module B có xử lý đúng không?"
   - **Các tình huống kiểm tra (Ví dụ):**
     - Đang giao ca thì có đơn hàng mới (Online/Offline) chạy vào, doanh thu tính cho ca nào?
     - Khách hàng đã áp Phiếu Giảm Giá (PGG), nhưng Admin bất ngờ vô hiệu hóa PGG đó thì lúc thanh toán có bắt được lỗi không?
     - Admin đổi phân quyền của Nhân viên (NV) khi họ đang có lịch làm việc và đang xử lý hỗ trợ KH.
     - Dữ liệu Lịch sử hoạt động có ghi nhận chính xác ID của nhân viên đang làm ca hiện tại không?
     - Biến thể sản phẩm bị xóa có làm vỡ màn hình Lịch sử đánh giá hoặc Chi tiết Hóa đơn cũ không?

3. **Viết báo cáo System Review (Sử dụng Artifact):**
   - BẮT BUỘC tạo một file artifact (ví dụ: `system_review_report.md`).
   - **Cấu trúc Báo cáo cần có:**
     - **Phạm vi Review:** Liệt kê các module đã được quét.
     - **Ma trận liên kết chức năng:** Tóm tắt ngắn gọn các chức năng đang tương tác với nhau thế nào.
     - **Phân tích Lỗ hổng (Vulnerabilities/Logical Bugs):** Chỉ rõ các điểm đứt gãy logic (VD: Xung đột dữ liệu giữa Giao ca và Hóa đơn).
     - **Kịch bản kiểm thử (Test Scenarios):** Liệt kê step-by-step các bài test yêu cầu sự phối hợp nhiều vai trò để test luồng (VD: Mở tab NV thao tác Giao ca -> Mở tab KH tiến hành đặt hàng).
     - **Đề xuất Giải pháp Cốt lõi (Code Suggestion):** Đề xuất giải pháp sửa chữa để vá lỗ hổng.

4. **Thực thi:**
   - Trình bày báo cáo Artifact một cách chi tiết.
   - Tuyệt đối KHÔNG tự ý sửa code khi chưa hỏi ý kiến người dùng. Hỏi người dùng xem họ muốn bạn bắt tay vào fix lổ hổng của cụm tính năng nào trước.
