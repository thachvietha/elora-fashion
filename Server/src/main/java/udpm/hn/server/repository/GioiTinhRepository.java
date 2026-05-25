package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.GioiTinh;
import udpm.hn.server.entity.XuatXu;

@Repository
public interface GioiTinhRepository extends JpaRepository<GioiTinh,String> {
}
