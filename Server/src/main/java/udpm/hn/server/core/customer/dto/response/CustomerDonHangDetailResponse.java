package udpm.hn.server.core.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDonHangDetailResponse {
    private String id;
    private String maHoaDon;
    private String hoVaTenKhachHang;
    private String soDienThoaiKhachHang;
    private String emailKhachHang;
    private String diaChiKhachHang;
    private String ghiChu;
    private BigDecimal phiVanChuyen;
    private BigDecimal tongTienTruocGiam;
    private BigDecimal tongTienGiamGia;
    private BigDecimal tongTienSauGiam;
    private String trangThaiHoaDon;
    private String maPhieuGiamGia;
    private String loaiGiamGia;        // PHAN_TRAM | TIEM
    private BigDecimal giaTriGiamGia;  // giá trị giảm (% hoặc tiền)
    private Long ngayTao;
    private String loaiThanhToan;      // TIEN_MAT | CHUYEN_KHOAN
    private String trangThaiThanhToan; // PENDING | SUCCESS | FAILED | CANCELLED
    private List<CustomerDonHangSanPhamResponse> sanPhamList;
    private List<CustomerLichSuHoaDonResponse> lichSuList;
}
