package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.HoaDonChiTiet;
import udpm.hn.server.entity.XuatXu;

@Repository
public interface HoaDonChiTietRepository extends JpaRepository<HoaDonChiTiet,String> {
}
