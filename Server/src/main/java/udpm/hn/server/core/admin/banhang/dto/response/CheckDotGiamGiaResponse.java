package udpm.hn.server.core.admin.banhang.dto.response;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CheckDotGiamGiaResponse {
    String maDotGiamGia;

    String tenDotGiamGia;

    BigDecimal giaTriGiamGia;

    LocalDateTime ngayKetThuc;


    EntityTrangThaiDotGiamGia trangThaiDotGiamGia;
EntityStatus trangThai;
}
