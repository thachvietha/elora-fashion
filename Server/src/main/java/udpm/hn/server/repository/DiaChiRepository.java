package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DiaChi;

@Repository
public interface DiaChiRepository extends JpaRepository<DiaChi, String> {}
