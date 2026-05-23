package udpm.hn.server.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.VaiTro;

@Repository
public interface VaiTroRepository extends JpaRepository<VaiTro, String> {
  Optional<VaiTro> findByTenVaiTro(String tenVaiTro);
}
