package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChonKhachHangRequest {
    String khachHangId;
    EntityLoaiHoaDon loaiHoaDon;
}
