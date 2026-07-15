package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HinhAnh;
import udpm.hn.server.entity.SanPhamChiTiet;

@Repository
public interface HinhAnhRepository extends JpaRepository<HinhAnh, String> {
  List<HinhAnh> findBySanPhamChiTietInAndLaAnhChinhTrue(List<SanPhamChiTiet> sanPhamChiTiets);

  List<HinhAnh> findBySanPhamChiTietIdOrderByLaAnhChinhDescNgayTaoAsc(String sanPhamChiTietId);

  void deleteBySanPhamChiTietId(String sanPhamChiTietId);

  List<HinhAnh> findByDanhGiaId(String danhGiaId);
}
