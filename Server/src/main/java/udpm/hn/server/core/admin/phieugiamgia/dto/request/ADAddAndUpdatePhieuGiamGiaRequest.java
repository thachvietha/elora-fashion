package udpm.hn.server.core.admin.phieugiamgia.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.infrastructure.constant.EntityDoiTuongApDung;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;

@Getter
@Setter
public class ADAddAndUpdatePhieuGiamGiaRequest {

  private String maPhieuGiamGia;
  private BigDecimal giamToiDa;
  private BigDecimal giaTriGiamToiThieu;
  private String moTa;

  @NotBlank(message = "Tên phiếu giảm giá không được để trống")
  private String tenPhieuGiamGia;

  // chỉ quan tâm TIEM

  @NotNull(message = "Loại giảm giá không được để trống")
  private EntityLoaiGiamGia loaiGiamGia;

  //    @NotBlank(message = "Trạng thái không được để trống")
  //    private String trangThaiPhieuGiamGia;

  @NotNull(message = "Giá trị giảm không được để trống")
  @DecimalMin(value = "0.0", inclusive = false)
  private BigDecimal giaTriGiam;

  @NotNull(message = "Đối tượng áp dụng không được để trống")
  private EntityDoiTuongApDung doiTuongApDung;

  //    @NotNull
  //    @Min(1)
  private Integer soLuong;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime thoiGianBatDau;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime thoiGianKetThuc;

  // Xóa cái này nếu đã thêm
  // private String khachHangId;

  // Thay bằng cái này
  private List<String> danhSachKhachHangId;
}
