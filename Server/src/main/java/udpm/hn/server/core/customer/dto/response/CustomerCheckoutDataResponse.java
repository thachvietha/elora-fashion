package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCheckoutDataResponse {
  private String id;
  private String maHoaDon;
  private String hoVaTen;
  private String soDienThoai;
  private String email;
  private String ghiChu;
  private String diaChi;
  private BigDecimal phiVanChuyen;
  private BigDecimal tongTienSauGiam;
  private String phieuGiamGiaId;
  private String maPhieuGiamGia;
  private List<CustomerDonHangSanPhamResponse> items;
}
