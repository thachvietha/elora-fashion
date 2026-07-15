package udpm.hn.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.entity.PhieuGiamGiaKhachHang;
import udpm.hn.server.infrastructure.constant.EntityStatus;

@Repository
public interface PhieuGiamGiaKhachHangRepository
    extends JpaRepository<PhieuGiamGiaKhachHang, String> {

  List<PhieuGiamGiaKhachHang> findByPhieuGiamGiaId(String phieuGiamGiaId);

  List<PhieuGiamGiaKhachHang> findByPhieuGiamGiaIdAndTrangThai(
      String phieuGiamGiaId, EntityStatus trangThai);

  Optional<PhieuGiamGiaKhachHang> findByKhachHangAndPhieuGiamGia(
      KhachHang khachHang, PhieuGiamGia phieuGiamGia);

  @Modifying
  @Transactional
  void deleteByPhieuGiamGiaIdAndKhachHangId(String phieuGiamGiaId, String khachHangId);
}
