package udpm.hn.server.core.admin.khachhang.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADAddAndUpdateKhachHangRequest {

  @NotBlank(message = "Họ tên không được để trống")
  @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
  String hoVaTen;

  @NotBlank(message = "Số điện thoại không được để trống")
  @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "Số điện thoại không hợp lệ")
  String soDienThoai;

  @NotNull(message = "Ngày sinh không được để trống")
  @Past(message = "Ngày sinh phải là ngày trong quá khứ")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // 🔥 bắt buộc khi dùng form-data
  LocalDate ngaySinh;

  @NotNull(message = "Giới tính không được để trống")
  EntityGioiTinh gioiTinh;

  @NotBlank(message = "Email không được để trống")
  @Email(message = "Email không hợp lệ")
  String email;

  //    MultipartFile file;
  String anhKhachHang;
  List<String> diaChiIds;
  Boolean removeAvatar;
  // Thêm field này vào cuối class

}
