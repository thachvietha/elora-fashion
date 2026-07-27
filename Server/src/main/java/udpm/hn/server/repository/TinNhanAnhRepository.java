package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.TinNhanAnh;

@Repository
public interface TinNhanAnhRepository extends JpaRepository<TinNhanAnh, String> {
  List<TinNhanAnh> findByTinNhanIdOrderByThuThuAsc(String tinNhanId);

  void deleteByTinNhanIdIn(List<String> tinNhanIds);
}
