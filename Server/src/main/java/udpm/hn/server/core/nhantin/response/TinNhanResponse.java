package udpm.hn.server.core.nhantin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiGui;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TinNhanResponse {
    private String id;
    private String nguoiGuiId;
    private EntityLoaiNguoiGui loaiNguoiGui;
    private String noiDung;
    private Long thoiGianGui;
    private EntityTrangThaiTinNhan trangThai;
    private List<String> anhUrls; // Danh sách URL ảnh đính kèm
}
