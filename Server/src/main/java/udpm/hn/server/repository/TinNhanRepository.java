package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.TinNhan;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan;

@Repository
public interface TinNhanRepository extends JpaRepository<TinNhan, String> {
  List<TinNhan> findByPhienChatIdOrderByNgayTaoAsc(String phienChatId);

  long countByPhienChatIdAndTrangThaiTinNhanAndNguoiGuiIdNot(
      String phienChatId, EntityTrangThaiTinNhan trangThai, String nguoiGuiId);

  long countByPhienChatIdAndTrangThaiTinNhan(String phienChatId, EntityTrangThaiTinNhan trangThai);

  List<TinNhan> findByPhienChatIdAndNguoiGuiIdNotAndTrangThaiTinNhan(
      String phienChatId, String nguoiGuiId, EntityTrangThaiTinNhan trangThai);
}
