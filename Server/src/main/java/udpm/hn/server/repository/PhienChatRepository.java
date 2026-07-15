package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.nhantin.response.PhienChatResponse;
import udpm.hn.server.entity.PhienChat;
import udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PhienChatRepository extends JpaRepository<PhienChat, String> {

    @Query("""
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
            AND pc.trangThaiPhienChat NOT IN (udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.KHACH_HANG_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.NHAN_VIEN_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.KET_THUC_DO_QUA_HAN, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.HE_THONG_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DA_HUY)
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
    List<PhienChatResponse> getPhienChatForNhanVien(@Param("nhanVienId") String nhanVienId);

    @Query("""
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
            AND pc.trangThaiPhienChat IN (udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.KHACH_HANG_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.NHAN_VIEN_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.KET_THUC_DO_QUA_HAN, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.HE_THONG_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DA_HUY)
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
    List<PhienChatResponse> getClosedPhienChatForNhanVien(@Param("nhanVienId") String nhanVienId);

    @Query("""
            SELECT new udpm.hn.server.core.nhantin.response.PhienChatResponse(
                pc.id,
                pc.tenKhachHang,
                pc.anhKhachHang,
                pc.lanCuoiHoatDong,
                0L
            )
            FROM PhienChat pc
            WHERE pc.khachHang.id = :khachHangId
            AND pc.trangThaiPhienChat IN (udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.KHACH_HANG_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.KET_THUC_DO_QUA_HAN, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.HE_THONG_KET_THUC, udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DA_HUY)
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
    List<PhienChatResponse> getClosedPhienChatByKhachHangId(@Param("khachHangId") String khachHangId);

    Optional<PhienChat> findByKhachHangIdAndTrangThaiPhienChat(String khachHangId, EntityTrangThaiPhienChat trangThai);

    Optional<PhienChat> findByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChat(
            String khachHangId,
            EntityLoaiPhienChat loaiPhienChat,
            EntityTrangThaiPhienChat trangThai
    );

    Optional<PhienChat> findFirstByKhachHangIdAndLoaiPhienChatOrderByLanCuoiHoatDongDesc(
            String khachHangId,
            EntityLoaiPhienChat loaiPhienChat
    );

    Optional<PhienChat> findFirstByKhachHangIdAndLoaiPhienChatAndTrangThaiPhienChatInOrderByLanCuoiHoatDongDesc(
            String khachHangId,
            EntityLoaiPhienChat loaiPhienChat,
            List<EntityTrangThaiPhienChat> trangThaiPhienChats
    );

    Optional<PhienChat> findByNhanVienIdAndLoaiPhienChatAndTrangThaiPhienChat(
            String nhanVienId,
            EntityLoaiPhienChat loaiPhienChat,
            EntityTrangThaiPhienChat trangThai
    );

    Optional<PhienChat> findFirstByNhanVienIdAndLoaiPhienChatAndTrangThaiPhienChatInOrderByLanCuoiHoatDongDesc(
            String nhanVienId,
            EntityLoaiPhienChat loaiPhienChat,
            List<EntityTrangThaiPhienChat> trangThaiPhienChats
    );

    List<PhienChat> findByTrangThaiPhienChatIn(List<EntityTrangThaiPhienChat> trangThaiPhienChats);

    List<PhienChat> findByTrangThaiPhienChatNotIn(List<EntityTrangThaiPhienChat> trangThaiPhienChats);

    @Query("""
            SELECT new udpm.hn.server.core.nhantin.response.PhienChatResponse(
                pc.id,
                pc.tenKhachHang,
                pc.anhKhachHang,
                pc.lanCuoiHoatDong,
                0L
            )
            FROM PhienChat pc
            WHERE NOT EXISTS (SELECT 1 FROM PhanCongChat pcc WHERE pcc.phienChat.id = pc.id)
            AND pc.trangThaiPhienChat = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN
            AND pc.loaiPhienChat = udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat.NHAN_VIEN
            AND EXISTS (SELECT 1 FROM TinNhan tn WHERE tn.phienChat.id = pc.id AND tn.trangThaiTinNhan = udpm.hn.server.infrastructure.constant.EntityTrangThaiTinNhan.DA_GUI)
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
    List<PhienChatResponse> getDanhSachPhienChatChuaNhan();

    @Query("""
            SELECT new udpm.hn.server.core.nhantin.response.PhienChatResponse(
                pc.id,
                pc.tenKhachHang,
                pc.anhKhachHang,
                pc.lanCuoiHoatDong,
                0L
            )
            FROM PhienChat pc
            WHERE NOT EXISTS (SELECT 1 FROM PhanCongChat pcc WHERE pcc.phienChat.id = pc.id)
            AND pc.trangThaiPhienChat = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat.DANG_CHO_NHAN_VIEN
            AND pc.loaiPhienChat = udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat.NHAN_VIEN
            AND EXISTS (SELECT 1 FROM TinNhan tn WHERE tn.phienChat.id = pc.id)
            ORDER BY pc.lanCuoiHoatDong DESC
            """)
    List<PhienChatResponse> getDanhSachPhienChatChuaNhanTuNhanVien();

    List<PhienChat> findByLoaiPhienChatAndThoiGianBatDauGreaterThanEqualAndThoiGianBatDauLessThan(
            EntityLoaiPhienChat loaiPhienChat,
            LocalDateTime from,
            LocalDateTime to
    );

    void deleteByIdIn(List<String> ids);
}
