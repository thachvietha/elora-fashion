package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.XuatXu;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, String> {

        @Query("SELECT COALESCE(SUM(ht.soTien), 0) FROM ThanhToan ht JOIN ht.hoaDon hd " +
                        "WHERE ht.thoiGianThanhToan BETWEEN :tuThoiGian AND :denThoiGian " +
                        "AND hd.nhanVien.id = :nhanVienId " +
                        "AND ht.hinhThucThucTe = :hinhThucThucTe " +
                        "AND ht.trangThaiThanhToan = 'SUCCESS'")
        BigDecimal sumTienThanhToanByTimeRangeAndNhanVienAndHinhThucThucTe(
                        @Param("tuThoiGian") LocalDateTime tuThoiGian,
                        @Param("denThoiGian") LocalDateTime denThoiGian,
                        @Param("nhanVienId") String nhanVienId,
                        @Param("hinhThucThucTe") udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe hinhThucThucTe);

        @Query("SELECT COALESCE(SUM(ht.soTien), 0) FROM ThanhToan ht JOIN ht.hoaDon hd " +
                        "WHERE ht.thoiGianThanhToan BETWEEN :tuThoiGian AND :denThoiGian " +
                        "AND ht.hinhThucThucTe = :hinhThucThucTe " +
                        "AND ht.trangThaiThanhToan = 'SUCCESS'")
        BigDecimal sumTienThanhToanByTimeRangeAndHinhThucThucTe(
                        @Param("tuThoiGian") LocalDateTime tuThoiGian,
                        @Param("denThoiGian") LocalDateTime denThoiGian,
                        @Param("hinhThucThucTe") udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe hinhThucThucTe);

        @Query("SELECT COALESCE(SUM(ht.soTien), 0) FROM ThanhToan ht JOIN ht.hoaDon hd " +
                        "WHERE ht.hinhThucThucTe = :hinhThucThucTe AND ht.trangThaiThanhToan = 'SUCCESS' " +
                        "AND hd.daHoanPhi = udpm.hn.server.infrastructure.constant.EntityDaHoanPhi.DA_HOAN_PHI " +
                        "AND EXISTS (SELECT 1 FROM LichSuHoaDon ls WHERE ls.hoaDon = hd AND ls.hanhDong = 'Hoàn tiền' AND ls.ngayTao BETWEEN :tuThoiGian AND :denThoiGian)")
        BigDecimal sumTienHoanPhiByTimeRangeAndHinhThucThucTe(
                        @Param("tuThoiGian") Long tuThoiGian,
                        @Param("denThoiGian") Long denThoiGian,
                        @Param("hinhThucThucTe") udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe hinhThucThucTe);

        @Query("SELECT COALESCE(SUM(hd.tongTienSauGiam), 0) FROM HoaDon hd WHERE hd.thoiGianHoanThanh BETWEEN :tuThoiGian AND :denThoiGian AND hd.trangThaiHoaDon = :trangThai")
        BigDecimal sumTongTienHoanByTimeRange(@Param("tuThoiGian") LocalDateTime tuThoiGian,
                        @Param("denThoiGian") LocalDateTime denThoiGian,
                        @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);

        @Query("SELECT COUNT(hd) FROM HoaDon hd " +
                        "WHERE hd.trangThaiHoaDon = :trangThai " +
                        "AND hd.trangThai = :entityStatus " +
                        "AND (hd.loaiHoaDon IS NULL OR hd.loaiHoaDon <> udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon.TRUC_TUYEN)")
        long countPendingCounterBills(
                        @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai,
                        @Param("entityStatus") udpm.hn.server.infrastructure.constant.EntityStatus entityStatus);

        @Query("SELECT COUNT(hd) FROM HoaDon hd WHERE hd.trangThaiHoaDon = :trangThai")
        long countByTrangThaiHoaDon(
                        @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);

        /**
         * Đơn VNPay bên khách hàng quá hạn thanh toán.
         *
         * <p>Mốc đếm giờ lấy theo lần cập nhật gần nhất của bản ghi thanh toán chứ không phải ngày
         * tạo đơn: mỗi lần khách bấm "Thanh toán lại", bản ghi thanh toán được lưu lại nên đơn được
         * cấp trọn 5 phút mới. Nếu vẫn đếm từ ngày tạo đơn thì một đơn cũ vừa bấm thanh toán lại sẽ
         * bị huỷ ngay trong lúc khách đang trả tiền.
         */
        @Query("SELECT hd FROM HoaDon hd WHERE hd.trangThaiHoaDon = :trangThai "
                        + "AND hd.loaiHoaDon = udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon.TRUC_TUYEN "
                        + "AND EXISTS (SELECT ht FROM ThanhToan ht WHERE ht.hoaDon = hd "
                        + "AND ht.hinhThucThucTe = udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe.CHUYEN_KHOAN "
                        + "AND ht.trangThaiThanhToan <> udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan.SUCCESS "
                        + "AND COALESCE(ht.ngayCapNhat, ht.ngayTao) < :deadline)")
        List<HoaDon> findPendingAutoCancel(
                        @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai,
                        @Param("deadline") Long deadline);

        java.util.Optional<HoaDon> findByMaHoaDonIgnoreCase(String maHoaDon);
}
