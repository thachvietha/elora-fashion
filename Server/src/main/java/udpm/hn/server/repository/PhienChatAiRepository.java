package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhienChatAi;

import java.util.List;

@Repository
public interface PhienChatAiRepository extends JpaRepository<PhienChatAi, String> {
    List<PhienChatAi> findByKhachHangIdOrderByLanCuoiHoatDongDesc(String khachHangId);
}
