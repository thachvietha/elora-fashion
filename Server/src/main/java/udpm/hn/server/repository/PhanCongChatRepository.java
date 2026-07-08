package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhanCongChat;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhanCongChatRepository extends JpaRepository<PhanCongChat, String> {
    Optional<PhanCongChat> findByPhienChatId(String phienChatId);

    List<PhanCongChat> findByPhienChatIdIn(List<String> phienChatIds);
}
