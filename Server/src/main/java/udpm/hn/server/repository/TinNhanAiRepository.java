package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.TinNhanAi;

import java.util.List;

@Repository
public interface TinNhanAiRepository extends JpaRepository<TinNhanAi, String> {
    List<TinNhanAi> findByPhienChatAiIdOrderByNgayTaoAsc(String phienChatAiId);
}
