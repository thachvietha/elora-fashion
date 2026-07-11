package udpm.hn.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.nhantin.response.PhienChatResponse;
import udpm.hn.server.entity.PhienChat;

@Repository
public interface PhienChatRepository extends JpaRepository<PhienChat, String> {

  @Query(
      """
            SELECT new udpm.hn.server.core.nhantin.response.PhienChatResponse(
                pc.id,
                pc.tenKhachHang,
                pc.anhKhachHang,
                pc.lanCuoiHoatDong,
                0L
            )
            FROM PhienChat pc
            JOIN PhanCongChat pcc ON pc.id = pcc.phienChat.id
            WHERE pcc.nhanVien.id = :nhanVienId
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
  List<PhienChatResponse> getPhienChatForNhanVien(@Param("nhanVienId") String nhanVienId);

  Optional<PhienChat> findByKhachHangIdAndTrangThaiPhienChat(
      String khachHangId,
      udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat trangThai);

  @Query(
      """
            SELECT new udpm.hn.server.core.nhantin.response.PhienChatResponse(
                pc.id,
                pc.tenKhachHang,
                pc.anhKhachHang,
                pc.lanCuoiHoatDong,
                0L
            )
            FROM PhienChat pc
            JOIN TinNhan tn ON tn.phienChat.id = pc.id
            WHERE pc.id NOT IN (SELECT pcc.phienChat.id FROM PhanCongChat pcc)
            AND pc.trangThaiPhienChat = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DANG_HOAT_DONG
            AND tn.trangThaiTinNhan = udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan.DA_GUI
            AND (SELECT COUNT(tn) FROM TinNhan tn WHERE tn.phienChat.id = pc.id) > 0
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
  List<PhienChatResponse> getDanhSachPhienChatChuaNhan();

  @Query(
      """
            SELECT new udpm.hn.server.core.nhantin.response.PhienChatResponse(
                pc.id,
                pc.tenKhachHang,
                pc.anhKhachHang,
                pc.lanCuoiHoatDong,
                0L
            )
            FROM PhienChat pc
            WHERE pc.id NOT IN (SELECT pcc.phienChat.id FROM PhanCongChat pcc)
            AND pc.trangThaiPhienChat = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DANG_CHO
            AND pc.loaiPhienChat = udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat.NHAN_VIEN
            AND (SELECT COUNT(tn) FROM TinNhan tn WHERE tn.phienChat.id = pc.id) > 0
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
  List<PhienChatResponse> getDanhSachPhienChatChuaNhanTuNhanVien();
}
