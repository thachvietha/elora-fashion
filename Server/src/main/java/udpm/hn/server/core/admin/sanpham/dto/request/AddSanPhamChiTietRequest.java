package udpm.hn.server.core.admin.sanpham.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddSanPhamChiTietRequest {

  private String sanPhamId;

  private String mauSacId;

  private String kichCoId;

  private Long soLuong;

  private Long giaNhap;

  private Long giaBan;

  private String anhSanPham;
}
