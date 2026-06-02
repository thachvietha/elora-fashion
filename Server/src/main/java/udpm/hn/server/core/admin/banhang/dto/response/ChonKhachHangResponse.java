package udpm.hn.server.core.admin.banhang.dto.response;

import jakarta.persistence.Column;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChonKhachHangResponse {


    String hoVaTenKhachHang;

    String soDienThoaiKhachHang;

    String diaChiKhachHang;

    String emailKhachHang;
}
