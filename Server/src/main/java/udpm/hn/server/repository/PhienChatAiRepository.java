package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhienChatAi;

@Repository
public interface PhienChatAiRepository extends JpaRepository<PhienChatAi, String> {
  List<PhienChatAi> findByKhachHangIdOrderByLanCuoiHoatDongDesc(String khachHangId);
}
