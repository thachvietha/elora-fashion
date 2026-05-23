package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.LichLamViec;
@Repository
public interface LichLamViecRepository extends JpaRepository<LichLamViec, String> {
}
