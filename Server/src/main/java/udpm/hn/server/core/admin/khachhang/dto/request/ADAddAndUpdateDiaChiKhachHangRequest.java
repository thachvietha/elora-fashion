package udpm.hn.server.core.admin.khachhang.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADAddAndUpdateDiaChiKhachHangRequest {

  @NotBlank(message = "Mã Tỉnh thành không được để trống")
  String maTinhThanh;

  @NotBlank(message = "Mã Phường/Xã không được để trống")
  String maPhuongXa;

  @NotBlank(message = "Tỉnh thành không được để trống")
  String tinhThanh;

  @NotBlank(message = "Phường/Xã không được để trống")
  String phuongXa;

  @NotBlank(message = "Địa chỉ chi tiết không được để trống")
  @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
  String diaChiChiTiet;

  Boolean diaChiMacDinh;
  String khachHangId;
}
