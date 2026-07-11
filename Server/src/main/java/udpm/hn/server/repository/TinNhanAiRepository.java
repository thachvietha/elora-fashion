package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.TinNhanAi;

@Repository
public interface TinNhanAiRepository extends JpaRepository<TinNhanAi, String> {
  List<TinNhanAi> findByPhienChatAiIdOrderByNgayTaoAsc(String phienChatAiId);
}
