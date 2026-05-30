package udpm.hn.server.core.admin.dotgiamgia.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADSearchDotGiamGiaRequest extends PageableRequest {

    String keyword;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime ngayBatDau;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime ngayKetThuc;

    EntityTrangThaiDotGiamGia trangThai;
}
