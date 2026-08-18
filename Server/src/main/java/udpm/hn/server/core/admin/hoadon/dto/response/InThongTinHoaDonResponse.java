package udpm.hn.server.core.admin.hoadon.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InThongTinHoaDonResponse {
  String id;
  String maHoaDon;
  String maPhieuGiamGia;
  String hoVaTenKhachHang;
  String soDienThoaiKhachHang;
  String diaChiKhachHang;
  EntityLoaiHoaDon loaiHoaDon;
  BigDecimal phiVanChuyen;
  String ghiChu;
  BigDecimal tongTienTruocGiam;
  BigDecimal tongTienGiamGia;
  BigDecimal tongTienSauGiam;
  EntityTrangThaiHoaDon trangThaiHoaDon;
  String phuongThucThanhToan;

  List<ThongTinSanPhamInHoaDonResponse> listSp;
}
