package udpm.hn.server.core.admin.phieugiamgia.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PhieuGiamGiaDetailDTO {
  private String id;
  private String maPhieuGiamGia;
  private String tenPhieuGiamGia;
  private String loaiGiamGia;
  private String doiTuongApDung;
  private String trangThaiPhieuGiamGia;

  private BigDecimal giaTriGiam;
  private BigDecimal giamToiDa;
  private BigDecimal giaTriGiamToiThieu;
  private Integer soLuong;

  private LocalDateTime thoiGianBatDau;
  private LocalDateTime thoiGianKetThuc;

  private String moTa;
  private List<String> danhSachKhachHangId;
  private List<String> danhSachKhachHangIdDaSuDung;
}
