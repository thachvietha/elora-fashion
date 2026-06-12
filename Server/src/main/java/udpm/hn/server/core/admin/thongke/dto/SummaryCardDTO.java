package udpm.hn.server.core.admin.thongke.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SummaryCardDTO {
    private String tieuDe;      // "Hôm nay", "Tuần này", "Tháng này", "Năm nay"
    private String doanhThu;     // doanh thu dạng chuỗi đã format
    private Integer tongSanPham; // tổng sản phẩm bán ra
    private Integer tongDonHang; // tổng số đơn hàng
    private Integer donHoanThanh; // đơn hoàn thành
    private Integer donHuy;      // đơn hủy
    private Integer donDangXuLy; // đơn đang xử lý

}
