package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.entity.KieuDang;

@Repository
public interface KieuDangRepository extends JpaRepository<KieuDang, String> {

}
