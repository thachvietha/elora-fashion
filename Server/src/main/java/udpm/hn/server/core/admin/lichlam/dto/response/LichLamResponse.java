package udpm.hn.server.core.admin.lichlam.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class LichLamResponse {
    private String id;
    private LocalDate ngayLamViec;
    private String moTa;
    private String caLamId;
    private String tenCaLam;
    private String thoiGianBatDau;
    private String thoiGianKetThuc;
    private String maMau;
    private List<NhanVienInfo> nhanViens;

    @Getter
    @Setter
    public static class NhanVienInfo {
        private String id;
        private String maNhanVien;
        private String hoVaTen;
        private String anhNhanVien;
        private String soDienThoai;
        private String email;
    }
}
