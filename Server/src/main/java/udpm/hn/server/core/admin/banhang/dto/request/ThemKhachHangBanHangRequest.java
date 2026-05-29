package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ThemKhachHangBanHangRequest {

        DiaChiDatSanRequest diaChiRequests;
        String email;

        EntityGioiTinh gioiTinh;

        String hoVaTen;

        LocalDate ngaySinh;

        String soDienThoai;


}
