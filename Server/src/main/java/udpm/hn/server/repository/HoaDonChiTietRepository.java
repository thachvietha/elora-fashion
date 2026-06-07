package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.SanPhamChiTiet;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonChiTietRepository extends JpaRepository<HoaDonChiTiet,String> {
    List<HoaDonChiTiet> findByHoaDonOrderByNgayTaoDesc(HoaDon hoaDon);
    List<HoaDonChiTiet> findByHoaDon(HoaDon hoaDon);
    Long countByHoaDonId(String hoaDonId);
    Optional<HoaDonChiTiet> findByHoaDonAndSanPhamChiTiet(HoaDon hoaDon, SanPhamChiTiet sanPhamChiTiet);

}
