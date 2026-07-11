package udpm.hn.server.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.NhanVien;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, String> {
  Optional<NhanVien> findByEmail(String email);

  boolean existsByEmail(String email);

  @Query(
      value =
          "SELECT ma_nhan_vien FROM nhan_vien WHERE ma_nhan_vien LIKE 'NV%' ORDER BY LENGTH(ma_nhan_vien) DESC, ma_nhan_vien DESC LIMIT 1",
      nativeQuery = true)
  String findLastMaNhanVien();

  Optional<NhanVien> findByMaNhanVien(String maNhanVien);
}
