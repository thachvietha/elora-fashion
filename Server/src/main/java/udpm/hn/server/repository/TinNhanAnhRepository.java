package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.TinNhanAnh;

import java.util.List;

@Repository
public interface TinNhanAnhRepository extends JpaRepository<TinNhanAnh, String> {
    List<TinNhanAnh> findByTinNhanIdOrderByThuThuAsc(String tinNhanId);

    void deleteByTinNhanIdIn(List<String> tinNhanIds);
}
