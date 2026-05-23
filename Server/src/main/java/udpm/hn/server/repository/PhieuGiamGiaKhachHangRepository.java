package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.entity.PhieuGiamGiaKhachHang;

@Repository
public interface PhieuGiamGiaKhachHangRepository
    extends JpaRepository<PhieuGiamGiaKhachHang, String> {

  List<PhieuGiamGiaKhachHang> findByPhieuGiamGiaId(String phieuGiamGiaId);

  @Modifying
  @Transactional
  void deleteByPhieuGiamGiaIdAndKhachHangId(String phieuGiamGiaId, String khachHangId);
}
