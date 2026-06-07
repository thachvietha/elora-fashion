package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.KhachHang;

import java.util.Optional;

@Repository
public interface DiaChiRepository extends JpaRepository<DiaChi, String> {
   Optional<DiaChi> findByKhachHangAndDiaChiMacDinh(KhachHang khachHang, Boolean macDinh);
   boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndKhachHangIdAndIdNot(
           String diaChiChiTiet, String maPhuongXa, String maTinhThanh, String khachHangId, String id);

   boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndIdNot(
           String diaChiChiTiet, String maPhuongXa, String maTinhThanh, String id);
}
