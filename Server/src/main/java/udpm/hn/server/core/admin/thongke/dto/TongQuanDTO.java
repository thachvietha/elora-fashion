package udpm.hn.server.core.admin.thongke.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TongQuanDTO {
        // Card tổng quan
        private long tongDon;
        private long tongDoanhThu;
        private long doanhThuThucTe;   // đơn đã hoàn thành
        private long doanhThuDuKien;   // đơn đang xử lý

        // Card kỳ cố định
        private long homNayDoanhThu;
        private long homNayDon;
        private long tuanNayDoanhThu;
        private long tuanNayDon;
        private long thangNayDoanhThu;
        private long thangNayDon;
        private long namNayDoanhThu;
        private long namNayDon;

}