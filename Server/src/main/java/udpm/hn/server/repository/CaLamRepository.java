package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.CaLam;
@Repository
public interface CaLamRepository  extends JpaRepository<CaLam, String> {
}
