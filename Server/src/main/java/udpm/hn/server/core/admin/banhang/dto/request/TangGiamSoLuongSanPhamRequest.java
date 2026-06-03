package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TangGiamSoLuongSanPhamRequest {
    Long soLuong;
    Boolean isManualEdit;
    Boolean addOrSub;
}
