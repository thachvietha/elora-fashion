package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DanhGia;

@Repository
public interface DanhGiaRepository extends JpaRepository<DanhGia, String> {}
