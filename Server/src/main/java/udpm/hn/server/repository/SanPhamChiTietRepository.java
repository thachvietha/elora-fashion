package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.XuatXu;

import java.util.Optional;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet,String> {

    boolean existsBySanPhamIdAndMauSacIdAndKichCoId(
            String sanPhamId,
            String mauSacId,
            String kichCoId);

    boolean existsBySanPhamIdAndMauSacIdAndKichCoIdAndIdNot(
            String sanPhamId,
            String mauSacId,
            String kichCoId,
            String id);
}
