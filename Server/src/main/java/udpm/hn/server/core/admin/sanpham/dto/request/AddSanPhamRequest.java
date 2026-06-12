package udpm.hn.server.core.admin.sanpham.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class AddSanPhamRequest {

  private String tenSanPham;

  private String moTa;

  private String thuongHieuId;

  private String xuatXuId;

  private String chatLieuId;

  private String coAoId;

  private String tayAoId;

  private String khoaId;

  private String hoaTietId;

  private List<ChiTietSanPhamRequest> chiTietList;

  @Getter
  @Setter
  public static class ChiTietSanPhamRequest {
    private String mauSacId;
    private String kichCoId;
    private Long soLuong;
    private BigDecimal giaNhap;
    private BigDecimal giaBan;
    private List<String> danhSachAnh;
  }
}
