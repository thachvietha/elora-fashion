package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerSanPhamDetailResponse {
  private String id;
  private String maSanPham;
  private String tenSanPham;
  private String moTa;
  private Integer trangThai;
  private String tenThuongHieu;
  private String tenXuatXu;
  private String tenChatLieu;
  private String tenCoAo;
  private String tenTayAo;
  private List<SanPhamChiTietDto> bienTheList;
  private List<String> listHinhAnh;

  @Getter
  @Setter
  public static class SanPhamChiTietDto {
    private String id;
    private String maSanPhamChiTiet;
    private Long soLuong;
    private BigDecimal giaBan;
    private BigDecimal giaBanSauGiam;
    private String mauSacId;
    private String tenMauSac;
    private String maMauHex;
    private String kichCoId;
    private String tenKichCo;
    private List<String> listHinhAnh;
  }
}
