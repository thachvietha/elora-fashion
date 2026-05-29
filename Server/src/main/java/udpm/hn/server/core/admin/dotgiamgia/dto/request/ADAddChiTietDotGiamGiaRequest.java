package udpm.hn.server.core.admin.dotgiamgia.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADAddChiTietDotGiamGiaRequest {

    String dotGiamGiaId;

    String chiTietDotGiamGiaId;

    @NotBlank(message = "Sản phẩm chi tiết không được để trống")
    String sanPhamChiTietId;

    @NotNull(message = "Số lượng áp dụng không được để trống")
    @Min(value = 1, message = "Số lượng áp dụng phải > 0")
    Long soLuongApDung;

    BigDecimal giaTriGiamRieng;

    BigDecimal soTienDoiDaGiamRieng;

    String ghiChu;
}
