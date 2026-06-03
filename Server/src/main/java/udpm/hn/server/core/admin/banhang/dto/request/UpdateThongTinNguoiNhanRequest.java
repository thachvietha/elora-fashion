package udpm.hn.server.core.admin.banhang.dto.request;

import jakarta.persistence.Column;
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
public class UpdateThongTinNguoiNhanRequest {

    String hoVaTenKhachHang;

    String soDienThoaiKhachHang;

    String emailKhachHang;
    String ghiChu;
    String diaChiKhachHang;

    String diaChiId;
}
