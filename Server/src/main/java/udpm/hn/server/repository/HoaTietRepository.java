package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaTiet;

@Repository
public interface HoaTietRepository extends JpaRepository<HoaTiet, String> {
}
