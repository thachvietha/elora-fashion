package udpm.hn.server.core.admin.sanpham.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchSanPhamChiTietRequest extends PageableRequest {

  private String sanPhamId;

  private String keyword;

  private String mauSacId;

  private String kichCoId;

  private String thuongHieuId;

  private String chatLieuId;

  private Integer trangThai;

  private Long giaMin;

  private Long giaMax;
}
