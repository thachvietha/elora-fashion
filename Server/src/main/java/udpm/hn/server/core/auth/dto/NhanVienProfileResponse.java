package udpm.hn.server.core.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NhanVienProfileResponse {
    private String id;
    private String maNhanVien;
    private String hoVaTen;
    private String email;
    private String soDienThoai;
    private String anhNhanVien;
    private udpm.hn.server.infrastructure.constant.EntityGioiTinh gioiTinh;
    private LocalDate ngaySinh;
    private String diaChi;
    private String vaiTro;
}
