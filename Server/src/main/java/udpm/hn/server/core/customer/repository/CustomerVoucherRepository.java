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
        SELECT pgg
        FROM PhieuGiamGia pgg
        WHERE pgg.thoiGianBatDau <= :now
          AND pgg.thoiGianKetThuc >= :now
          AND (pgg.soLuong IS NULL OR pgg.soLuong > 0)
          AND pgg.doiTuongApDung = 'TAT_CA'
          AND pgg.trangThaiPhieuGiamGia = 'DANG_AP_DUNG'
          AND pgg.trangThai = 0
        ORDER BY pgg.giaTriGiamToiThieu ASC
        """)
    List<PhieuGiamGia> findActivePublicVouchers(@Param("now") LocalDateTime now);
}
