package udpm.hn.server.core.admin.phieugiamgia.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.infrastructure.constant.*;

@Getter
@Setter
public class ADSearchPhieuGiamGiaRequest extends PageableRequest {

  private String keyword;

  private EntityLoaiGiamGia loaiGiamGia;

  private EntityDoiTuongApDung doiTuongApDung;

  private EntityTrangThaiPhieuGiamGia trangThaiPhieuGiamGia;

  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime thoiGianBatDau;

  @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime thoiGianKetThuc;
}
