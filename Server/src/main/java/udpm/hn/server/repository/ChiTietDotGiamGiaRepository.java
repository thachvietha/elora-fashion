package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.XuatXu;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChiTietDotGiamGiaRepository extends JpaRepository<ChiTietDotGiamGia,String> {
    Optional<ChiTietDotGiamGia> findByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(EntityTrangThaiDotGiamGia trangThaiDotGiamGia, SanPhamChiTiet sanPhamChiTiet);

}
