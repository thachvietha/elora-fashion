package udpm.hn.server.core.admin.hoadon.dto.request;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.core.common.base.PageableRequest;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SearchHoaDonRequest extends PageableRequest {

    String maHoaDon;
    Long ngayBatDau;
    Long ngayKetThuc;
    String loaiHoaDon;
    String trangThaiHoaDon;
    String daHoanPhi;
}
