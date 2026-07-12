package udpm.hn.server.core.admin.danhgia.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminDanhGiaResponse {
  private String id;
  private String sanPhamId;
  private String tenSanPham;
  private String khachHangId;
  private String tenKhachHang; // Không mask (admin xem đầy đủ)
  private String emailKhachHang;
  private Integer soSao;
  private String noiDung;
  private List<String> anhUrls;
  private String trangThaiDanhGia; // HIEN_THI | AN | CHO_DUYET
  private String aiKetQua; // OK | BAD | SPAM | null
  private String aiLyDo;
  private String phanHoiAdmin;
  private Long ngayPhanHoi;
  private Long ngayTao;
  private Long ngayCapNhat;
}
