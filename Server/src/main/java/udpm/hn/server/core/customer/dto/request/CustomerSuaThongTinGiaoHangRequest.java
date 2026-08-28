package udpm.hn.server.core.customer.dto.request;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerSuaThongTinGiaoHangRequest {
  private String hoVaTen;
  private String soDienThoai;
  private String email;
  private String diaChi;
  private String ghiChu;
  private BigDecimal phiVanChuyen;
  private String tinhThanh;
  private String tinhThanhCode;
  private String quanHuyen;
  private String quanHuyenCode;
  private String phuongXa;
  private String phuongXaCode;
  private String diaChiChiTiet;
  private String phieuGiamGiaId;
}
