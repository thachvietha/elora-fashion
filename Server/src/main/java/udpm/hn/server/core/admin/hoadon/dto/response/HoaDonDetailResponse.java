package udpm.hn.server.core.admin.hoadon.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityDaHoanPhi;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HoaDonDetailResponse {
    String maHoaDon;
    String maPhieuGiamGia;
    EntityLoaiGiamGia loaiGiamGia;
    BigDecimal giaTriGiam;
    String hoVaTenKhachHang;
    String soDienThoaiKhachHang;
    String diaChiKhachHang;
    String emailKhachHang;
    EntityLoaiHoaDon loaiHoaDon;
    BigDecimal phiVanChuyen;
    String ghiChu;
    BigDecimal tongTienTruocGiam;
    BigDecimal tongTienGiamGia;
    BigDecimal tongTienSauGiam;
    EntityTrangThaiHoaDon trangThaiHoaDon;
    EntityDaHoanPhi daHoanPhi;
    Long ngayTao;
    String nguoiTao;
    List<LocalDateTime>thoiGianHanhDong;

}
