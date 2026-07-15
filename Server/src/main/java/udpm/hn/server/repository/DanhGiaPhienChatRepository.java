package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DanhGiaPhienChat;

import java.util.Optional;

@Repository
public interface DanhGiaPhienChatRepository extends JpaRepository<DanhGiaPhienChat, String> {
    Optional<DanhGiaPhienChat> findByPhienChatId(String phienChatId);

    Optional<DanhGiaPhienChat> findByPhienChatIdAndKhachHangId(String phienChatId, String khachHangId);

    // Kiểm tra khách hàng đã từng đánh giá bất kỳ phiên chat nào chưa
    Optional<DanhGiaPhienChat> findFirstByKhachHangId(String khachHangId);
}
