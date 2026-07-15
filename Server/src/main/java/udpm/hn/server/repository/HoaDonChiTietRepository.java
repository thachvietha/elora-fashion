package udpm.hn.server.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;

@Repository
public interface HoaDonChiTietRepository extends JpaRepository<HoaDonChiTiet, String> {
  List<HoaDonChiTiet> findByHoaDonOrderByNgayTaoDesc(HoaDon hoaDon);

  List<HoaDonChiTiet> findByHoaDon(HoaDon hoaDon);

  Long countByHoaDonId(String hoaDonId);

  Optional<HoaDonChiTiet> findByHoaDonAndSanPhamChiTiet(
      HoaDon hoaDon, SanPhamChiTiet sanPhamChiTiet);

  Optional<HoaDonChiTiet> findByHoaDonAndSanPhamChiTietAndDonGia(
      HoaDon hoaDon, SanPhamChiTiet sanPhamChiTiet, BigDecimal donGia);

  List<HoaDonChiTiet> findAllByHoaDon_TrangThaiHoaDonAndHoaDon_TrangThaiAndSanPhamChiTiet(
      EntityTrangThaiHoaDon trangThaiHoaDon, EntityStatus status, SanPhamChiTiet sanPhamChiTiet);

  Optional<HoaDonChiTiet> findByHoaDon_TrangThaiHoaDonAndHoaDon_TrangThaiAndSanPhamChiTiet(
      EntityTrangThaiHoaDon trangThaiHoaDon, EntityStatus status, SanPhamChiTiet sanPhamChiTiet);
}
