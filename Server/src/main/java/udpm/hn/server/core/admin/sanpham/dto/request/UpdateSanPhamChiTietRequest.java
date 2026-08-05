package udpm.hn.server.core.admin.sanpham.dto.request;

import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSanPhamChiTietRequest {

  private String thuongHieuId;

  private String chatLieuId;

  private String coAoId;

  private String tayAoId;

  private String xuatXuId;

  private String khoaId;

  private String hoaTietId;

  private String mauSacId;

  private String kichCoId;

  private String kieuDangId;

  private BigDecimal giaBan;

  private Long soLuong;

  private String moTa;

  private List<String> danhSachAnh;

  private String anhSanPham;
}
