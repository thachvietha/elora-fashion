package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.CaLam;
@Repository
public interface CaLamRepository  extends JpaRepository<CaLam, String> {
    @Query(value = "SELECT ma_ca_lam FROM ca_lam ORDER BY ma_ca_lam DESC LIMIT 1", nativeQuery = true)
    String findLastMaCaLam();
}
