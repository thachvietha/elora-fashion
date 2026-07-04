package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.KhachHang;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiaChiRepository extends JpaRepository<DiaChi, String> {
   Optional<DiaChi> findByKhachHangAndDiaChiMacDinh(KhachHang khachHang, Boolean macDinh);
   List<DiaChi> findByKhachHang_IdOrderByDiaChiMacDinhDescNgayTaoDesc(String khachHangId);

   @Modifying
   @Query("UPDATE DiaChi dc SET dc.diaChiMacDinh = false WHERE dc.khachHang.id = :khachHangId")
   void resetDiaChiMacDinhByKhachHangId(@Param("khachHangId") String khachHangId);

   boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndKhachHangIdAndIdNot(
           String diaChiChiTiet, String maPhuongXa, String maTinhThanh, String khachHangId, String id);

   boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndIdNot(
           String diaChiChiTiet, String maPhuongXa, String maTinhThanh, String id);
}
