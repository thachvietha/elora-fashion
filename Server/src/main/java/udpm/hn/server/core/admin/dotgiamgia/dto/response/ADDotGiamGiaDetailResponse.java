package udpm.hn.server.core.admin.dotgiamgia.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADDotGiamGiaDetailResponse {
    String id;
    String maDotGiamGia;
    String tenDotGiamGia;
    BigDecimal giaTriGiamGia;
    LocalDateTime ngayBatDau;
    LocalDateTime ngayKetThuc;
    String moTa;
    EntityStatus trangThai;
    EntityTrangThaiDotGiamGia trangThaiDotGiamGia;
    List<ADChiTietDotGiamGiaResponse> chiTiets;
}
