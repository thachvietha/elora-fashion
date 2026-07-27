package udpm.hn.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.TinNhan;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiGui;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan;

@Repository
public interface TinNhanRepository extends JpaRepository<TinNhan, String> {
  List<TinNhan> findByPhienChatIdOrderByNgayTaoAsc(String phienChatId);

  List<TinNhan> findByPhienChatIdIn(List<String> phienChatIds);

  long countByPhienChatIdAndTrangThaiTinNhanAndNguoiGuiIdNot(
      String phienChatId, EntityTrangThaiTinNhan trangThai, String nguoiGuiId);

  long countByPhienChatIdAndTrangThaiTinNhan(String phienChatId, EntityTrangThaiTinNhan trangThai);

  long countByPhienChatId(String phienChatId);

  long countByPhienChatIdAndLoaiNguoiGui(String phienChatId, EntityLoaiNguoiGui loaiNguoiGui);

  List<TinNhan> findByPhienChatIdAndNguoiGuiIdNotAndTrangThaiTinNhan(
      String phienChatId, String nguoiGuiId, EntityTrangThaiTinNhan trangThai);

  Optional<TinNhan> findFirstByPhienChatIdAndLoaiNguoiGuiOrderByNgayTaoDesc(
      String phienChatId, EntityLoaiNguoiGui loaiNguoiGui);

  void deleteByPhienChatIdIn(List<String> phienChatIds);
}
