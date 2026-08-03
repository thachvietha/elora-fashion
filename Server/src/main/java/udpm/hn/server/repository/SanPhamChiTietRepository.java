package udpm.hn.server.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPhamChiTiet;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, String> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT spct FROM SanPhamChiTiet spct WHERE spct.id = :id")
  Optional<SanPhamChiTiet> findByIdForUpdate(@Param("id") String id);

  boolean existsBySanPhamIdAndMauSacIdAndKichCoId(
      String sanPhamId, String mauSacId, String kichCoId);

  Optional<SanPhamChiTiet> findBySanPhamIdAndMauSacIdAndKichCoId(
      String sanPhamId, String mauSacId, String kichCoId);

  boolean existsBySanPhamIdAndMauSacIdAndKichCoIdAndIdNot(
      String sanPhamId, String mauSacId, String kichCoId, String id);

  List<SanPhamChiTiet> findBySanPhamIdAndMauSacId(String sanPhamId, String mauSacId);

  Optional<SanPhamChiTiet> findByMaSanPhamChiTiet(String maSanPhamChiTiet);

  List<SanPhamChiTiet> findBySanPhamId(String sanPhamId);
}
