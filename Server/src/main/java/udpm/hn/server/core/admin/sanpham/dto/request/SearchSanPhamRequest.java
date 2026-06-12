package udpm.hn.server.core.admin.sanpham.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchSanPhamRequest extends PageableRequest {

  private String keyword;

  private String chatLieuId;

  private String thuongHieuId;

  private String xuatXuId;

  private Integer trangThai;
}
