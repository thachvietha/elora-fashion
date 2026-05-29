package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Khoa;

@Repository
public interface KhoaRepository extends JpaRepository<Khoa, String> {
}
