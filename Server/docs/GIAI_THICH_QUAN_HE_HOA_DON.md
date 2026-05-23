# Giải Thích Chi Tiết Về Quan Hệ Hoá Đơn, Sân Và Dịch Vụ

Tài liệu này giải thích cấu trúc hiện tại và phương án nâng cấp để đáp ứng nhu cầu thanh toán linh hoạt (thanh toán lẻ hoặc thanh toán gộp nhiều sân).

## 1. Cấu trúc hiện tại (Mô hình 1:1)

Trong phiên bản hiện tại, quan hệ đang được thiết lập như sau:
- **Suất đặt (`ChiTietPhieuDatLich`) 1:1 Hoá đơn (`HoaDon`)**: Mỗi lần thanh toán chỉ tương ứng với một sân duy nhất.
- **Dịch vụ (`HoaDonChiTiet`) N:1 Hoá đơn (`HoaDon`)**: Các dịch vụ (nước uống, đồ ăn) được gắn trực tiếp vào hoá đơn.

### Ưu điểm:
- **Đơn giản**: Vì mỗi hoá đơn chỉ có một sân, nên tất cả dịch vụ trong hoá đơn đó chắc chắn là của sân đó. Bạn không cần thêm trường `chi_tiet_phieu_dat_lich_id` trong bảng dịch vụ mà vẫn biết "dịch vụ này của sân nào".

### Nhược điểm:
- **Không gộp được**: Bạn không thể thanh toán 2-3 sân cùng một lúc trong một tờ hoá đơn duy nhất. Nếu khách đá 3 sân và muốn trả tiền một lần, hệ thống sẽ phải in ra 3 hoá đơn riêng biệt.

---

## 2. Phân tích sự mâu thuẫn (Điểm nghẽn Logic)

Bạn đã nhận định rất chính xác. Việc để **cả hai quan hệ đều là 1-1** sẽ tạo ra một mâu thuẫn toán học:
1.  **HoaDon (1 — 1) PhieuDatLich**: Có nghĩa là 1 Phiếu đặt chỉ được có tối đa 1 Hoá đơn.
2.  **HoaDon (1 — 1) ChiTietPhieuDatLich**: Có nghĩa là 1 Hoá đơn chỉ được chứa 1 Sân.

**Bắc cầu lại:** Hệ thống của bạn hiện tại bắt buộc **1 Phiếu đặt chỉ được có tối đa 1 Sân.**

### Điều gì xảy ra nếu khách đặt 3 sân (Sân 1, Sân 2, Sân 3) trong 1 Phiếu?
- Bạn chỉ có **1 Hoá đơn duy nhất** (do quy tắc 1-1 với PhieuDatLich).
- Hoá đơn này sẽ gắn vào **Sân 1** (do quy tắc 1-1 với ChiTietPhieuDatLich).
- Vậy **Sân 2 và Sân 3** sẽ không có chỗ để gắn hoá đơn vào, dẫn đến dữ liệu bị lỗi hoặc không thể thanh toán được cho 2 sân còn lại.

---

## 3. Giải pháp sửa lỗi quan hệ "Sai"

Tuỳ vào việc bạn muốn "Gộp" hay "Tách" mà chúng ta sẽ sửa như sau:

### Phương án 1: Thanh toán GỘP (Ưu tiên)
*Nếu bạn muốn 1 hoá đơn in ra có đủ cả 3 sân:*
- **PhieuDatLich (1 — 1) HoaDon**: Giữ nguyên (1 phiếu - 1 bill tổng).
- **ChiTietPhieuDatLich (Many — 1) HoaDon**: Sửa `@OneToOne` thành **`@ManyToOne`**. Nhiều sân chung một mã hoá đơn.

### Phương án 2: Thanh toán LẺ
*Nếu bạn muốn mỗi sân trả tiền riêng, in bill riêng:*
- **ChiTietPhieuDatLich (1 — 1) HoaDon**: Giữ nguyên (mỗi sân 1 bill).
- **HoaDon (Many — 1) PhieuDatLich**: Sửa `@OneToOne` thành **`@ManyToOne`**. Một phiếu lớn có nhiều hoá đơn nhỏ bên trong.

---

## 3. Giải pháp nâng cấp (Mô hình N:1 Linh hoạt)

Để hỗ trợ cả hai kịch bản trên một cách chuyên nghiệp, chúng ta cần thay đổi cấu trúc như sau:

### Thay đổi thực thể (Entities):
1.  **`ChiTietPhieuDatLich`**: Đổi quan hệ với `HoaDon` từ `@OneToOne` sang **`@ManyToOne`**.
    *   *Ý nghĩa*: Nhiều suất đặt có thể dùng chung một mã hoá đơn.
2.  **`HoaDonChiTiet`**: Khôi phục lại trường **`chi_tiet_phieu_dat_lich_id`**.
    *   *Ý nghĩa*: Đánh dấu chính xác món đồ này được gọi cho sân nào.

### Quy trình thanh toán mới:
- **Thanh toán lẻ**: Chọn 1 sân -> Tạo hoá đơn -> Gắn các dịch vụ của sân đó vào hoá đơn này.
- **Thanh toán gộp**: Chọn nhiều sân -> Tạo 1 hoá đơn duy nhất -> Gắn tất cả suất đặt và tất cả dịch vụ của các sân đó vào hoá đơn này (vẫn giữ vết dịch vụ nào của sân nào thông qua ID).

## 4. Tổng kết

| Tính năng | Cấu trúc hiện tại | Cấu trúc đề xuất (Nên dùng) |
| :--- | :--- | :--- |
| Thanh toán 1 sân | ✅ Có | ✅ Có |
| Thanh toán nhiều sân gộp | ❌ Không | ✅ Có |
| Biết dịch vụ của sân nào | ✅ Có (do 1 hóa đơn chỉ có 1 sân) | ✅ Có (thông qua liên kết trực tiếp) |
| Độ linh hoạt | Thấp | Cao |

**Kết luận**: Để đáp ứng trọn vẹn yêu cầu của bạn (đặc biệt là việc gộp nhiều sân hoặc tách lẻ tuỳ ý), tôi khuyến nghị chúng ta nên chuyển sang **Mô hình N:1 (Nhiều sân - Một hoá đơn)** và khôi phục liên kết dịch vụ-sân.
