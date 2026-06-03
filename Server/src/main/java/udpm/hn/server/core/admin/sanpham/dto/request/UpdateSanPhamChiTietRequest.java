package udpm.hn.server.core.admin.sanpham.dto.request;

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

  private String mauSacId;

  private String kichCoId;

  private Long giaBan;

  private Long soLuong;

  private String moTa;

  private String anhSanPham;
}
