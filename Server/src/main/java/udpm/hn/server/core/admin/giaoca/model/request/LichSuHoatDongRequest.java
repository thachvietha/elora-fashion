package udpm.hn.server.core.admin.giaoca.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;

@Getter
@Setter
public class LichSuHoatDongRequest extends PageableRequest {
  private String keyword;
  private Long tuNgay;
  private Long denNgay;
  private EntityTrangThaiGiaoCa trangThai;
}
