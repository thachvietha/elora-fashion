package udpm.hn.server.core.admin.banhang.dto.response;

import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;

import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DanhSachHoaDonChoResponse {
  String id;
  String maHoaDon;
  EntityTrangThaiHoaDon trangThaiHoaDon;
  Long soLuongSanPham;
  BigDecimal tongTienTruocGiam;
  String hoVaTenKhachHang;
  String soDienThoaiKhachHang;
  String diaChiKhachHang;
  String emailKhachHang;
  String idKhachHang;
  EntityLoaiHoaDon loaiHoaDon;
}
