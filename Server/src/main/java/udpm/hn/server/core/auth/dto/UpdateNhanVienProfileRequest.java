package udpm.hn.server.core.auth.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class UpdateNhanVienProfileRequest {
    private String hoVaTen;
    private String soDienThoai;
    private String anhNhanVien;
    private udpm.hn.server.infrastructure.constant.EntityGioiTinh gioiTinh;
    private LocalDate ngaySinh;
    private String diaChi;
}
