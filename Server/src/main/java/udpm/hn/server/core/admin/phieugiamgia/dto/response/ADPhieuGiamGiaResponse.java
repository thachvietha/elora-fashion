package udpm.hn.server.core.admin.phieugiamgia.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ADPhieuGiamGiaResponse {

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
  private Integer soLuongSuDung;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
  private LocalDateTime thoiGianBatDau;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
  private LocalDateTime thoiGianKetThuc;

  private String entityStatus;
  private String moTa;
}
