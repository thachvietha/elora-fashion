package udpm.hn.server.core.admin.dotgiamgia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADIdChiTietDotGiamGiaRequest {

    @NotBlank(message = "Id chi tiết đợt giảm giá không được để trống")
    String chiTietDotGiamGiaId;
}
