package udpm.hn.server.core.customer.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuiDanhGiaRequest {

  @NotBlank(message = "Sản phẩm không được để trống")
  private String sanPhamId;

  @NotBlank(message = "Hoá đơn không được để trống")
  private String hoaDonId;

  @NotNull(message = "Số sao không được để trống")
  @Min(value = 1, message = "Số sao phải từ 1 đến 5")
  @Max(value = 5, message = "Số sao phải từ 1 đến 5")
  private Integer soSao;

  @NotBlank(message = "Nội dung đánh giá không được để trống")
  private String noiDung;

  private List<String> anhUrls; // URLs đã upload Cloudinary trước
}
