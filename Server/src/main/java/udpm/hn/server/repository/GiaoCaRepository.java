package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.GiaoCa;
@Repository
public interface GiaoCaRepository extends JpaRepository<GiaoCa, String> {
}
