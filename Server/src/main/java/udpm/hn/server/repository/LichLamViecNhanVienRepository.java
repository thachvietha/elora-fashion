package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.LichLamViecNhanVien;
@Repository
public interface LichLamViecNhanVienRepository extends JpaRepository<LichLamViecNhanVien, String> {
}
