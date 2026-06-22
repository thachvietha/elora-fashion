package udpm.hn.server.core.admin.banhang.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityDoiTuongApDung;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhieuGiamGiaThichHopResponse {
    String id;
    String maPhieuGiamGia;
    String tenPhieuGiamGia;
    EntityLoaiGiamGia loaiGiamGia;
    EntityDoiTuongApDung doiTuongApDung;
    BigDecimal giaTriGiam;
    BigDecimal giamToiDa;
    BigDecimal giaTriGiamToiThieu;
    Integer soLuong;
    LocalDateTime thoiGianKetThuc;
    EntityTrangThaiPhieuGiamGia trangThaiPhieuGiamGia;
     EntityStatus trangThai;
     EntityStatus trangThaiPhieuGiamGiaCaNhan;


}
