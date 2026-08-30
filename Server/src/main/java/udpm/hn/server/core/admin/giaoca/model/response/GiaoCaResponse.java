package udpm.hn.server.core.admin.giaoca.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;

@Getter
@Setter
public class GiaoCaResponse {
  private String id;
  private LocalDateTime thoiGianNhanCa;
  private LocalDateTime thoiGianKetThucCa;
  private BigDecimal tienDauCa;
  private BigDecimal tienMatHeThong;

  private String ghiChu;
  private EntityTrangThaiGiaoCa trangThaiGiaoCa;
  private String nhanVienId;
  private String hoVaTenNhanVien;
  private String maNhanVien;
  private String lichLamViecId;

  // Additional fields for checking the expected tienDauCa from previous shift
  private BigDecimal tienMatBanGiaoCaTruoc;
  private BigDecimal tienChuyenKhoanBanGiaoCaTruoc;

  // Scheduled shift time from LichLamViec (for CHUA_NHAN state)
  // These allow Frontend to determine if it's "not yet time" or "can receive shift"
  private LocalDateTime thoiGianBatDauCaLichPhan; // scheduled start (from LichLamViec+CaLam)
  private LocalDateTime thoiGianKetThucCaLichPhan; // scheduled end   (from LichLamViec+CaLam)
  private String tenCaLam;

  // Current revenue fields for ongoing shift
  private BigDecimal doanhThuTamTinh;
  private BigDecimal tongTienMat;
  private BigDecimal tongTienChuyenKhoan;
  private BigDecimal tongTienHoan;
  private BigDecimal tongTienHoanMat;
  private BigDecimal tongTienHoanChuyenKhoan;

  private Boolean daXemKetCa;
  private Boolean ketCaBatBuoc;
}
