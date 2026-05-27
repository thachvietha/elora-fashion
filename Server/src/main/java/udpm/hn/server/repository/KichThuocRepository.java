package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.KichCo;

@Repository
public interface KichThuocRepository extends JpaRepository<KichCo,String> {
}
