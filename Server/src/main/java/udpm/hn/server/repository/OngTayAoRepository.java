package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.OngTayAo;

@Repository
public interface OngTayAoRepository extends JpaRepository<OngTayAo, String> {}
