package udpm.hn.server.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import udpm.hn.server.core.admin.hoadon.dto.response.LichSuTrangThaiHoaDonResponse;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;

@Repository
public interface LichSuHoaDonRepository extends JpaRepository<LichSuHoaDon, String> {
  List<LichSuHoaDon> findByHoaDon(HoaDon hoaDon);

@Query(
      "SELECT "
          + "l.hanhDong AS hanhDong, "
          + "l.thoiGianHanhDong AS thoiGianHanhDong, "
          + "l.tenNguoiThucHien AS tenNguoiThucHien, "
          + "l.loaiNguoiThucHien AS loaiNguoiThucHien "
          + "FROM LichSuHoaDon l "
          + "WHERE l.hoaDon = :hoaDon "
          + "AND l.hanhDong IN ('Chờ xác nhận', 'Đã xác nhận', 'Chờ giao hàng', 'Đang giao hàng', 'Đã giao hàng', 'Đã hoàn thành', 'Đã hủy') "
          + "ORDER BY l.ngayTao ASC")
  List<LichSuTrangThaiHoaDonResponse> findThoiGianByHoaDon(@Param("hoaDon") HoaDon hoaDon);
}
