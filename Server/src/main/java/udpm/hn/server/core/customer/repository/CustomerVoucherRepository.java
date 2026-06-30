package udpm.hn.server.core.customer.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.repository.PhieuGiamGiaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CustomerVoucherRepository extends PhieuGiamGiaRepository {

    @Query("""
        SELECT DISTINCT pgg
        FROM PhieuGiamGia pgg
        WHERE pgg.thoiGianBatDau <= :now
          AND pgg.thoiGianKetThuc >= :now
          AND (pgg.soLuong IS NULL OR pgg.soLuong > 0)
          AND pgg.trangThaiPhieuGiamGia = 'DANG_AP_DUNG'
          AND pgg.trangThai = 0
          AND pgg.doiTuongApDung = 'TAT_CA'
        ORDER BY pgg.giaTriGiamToiThieu ASC
        """)
    List<PhieuGiamGia> findActivePublicVouchers(@Param("now") LocalDateTime now);

    @Query("""
        SELECT DISTINCT pgg
        FROM PhieuGiamGia pgg
        JOIN PhieuGiamGiaKhachHang pggkh
            ON pggkh.phieuGiamGia.id = pgg.id
            AND pggkh.khachHang.id = :khachHangId
        WHERE pgg.thoiGianBatDau <= :now
          AND pgg.thoiGianKetThuc >= :now
          AND (pgg.soLuong IS NULL OR pgg.soLuong > 0)
          AND pgg.trangThaiPhieuGiamGia = 'DANG_AP_DUNG'
          AND pgg.trangThai = 0
          AND pgg.doiTuongApDung = 'CA_NHAN'
        ORDER BY pgg.giaTriGiamToiThieu ASC
        """)
    List<PhieuGiamGia> findActivePersonalVouchers(@Param("now") LocalDateTime now,
                                                  @Param("khachHangId") String khachHangId);
}
