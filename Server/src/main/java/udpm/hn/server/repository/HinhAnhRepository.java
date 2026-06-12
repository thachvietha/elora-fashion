package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HinhAnh;
import udpm.hn.server.entity.SanPhamChiTiet;
import java.util.List;

@Repository
public interface HinhAnhRepository extends JpaRepository<HinhAnh,String> {
    List<HinhAnh> findBySanPhamChiTietInAndLaAnhChinhTrue(List<SanPhamChiTiet> sanPhamChiTiets);

    List<HinhAnh> findBySanPhamChiTietIdOrderByLaAnhChinhDescNgayTaoAsc(String sanPhamChiTietId);

    void deleteBySanPhamChiTietId(String sanPhamChiTietId);
}
