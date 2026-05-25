package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.MauSac;
import udpm.hn.server.entity.XuatXu;

@Repository
public interface MauSacRepository extends JpaRepository<MauSac,String> {
}
