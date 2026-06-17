package udpm.hn.server.core.admin.banhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.response.ChonSanPhamResponse;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachSanPhamGioHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaGoiYResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaThichHopResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhuongThucThanhToanResponse;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.HoaDonRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ADBanHangRepository extends HoaDonRepository {
    Long countByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon trangThaiHoaDon, EntityStatus entityStatus);

    List<HoaDon> findByTrangThaiHoaDon(EntityTrangThaiHoaDon trangThaiHoaDon);

    List<HoaDon> findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon trangThaiHoaDon, EntityStatus trangThai);

//    @Query(value = """
//              SELECT
//                 ROW_NUMBER() OVER ( ORDER BY MAX(ctdgg.ngay_tao) DESC ,spct.ngay_tao DESC) AS orderNumber,
//                 spct.id,
//                 spct.ma_san_pham_chi_tiet,
//                 ha.duong_dan_anh,
//                 sp.ten_san_pham,
//                 ms.ten_mau_sac,
//                 kc.ten_kich_co,
//                 spct.so_luong,
//                  CASE
//                         WHEN (
//                             SELECT COUNT(ctdgg2.id)
//                             FROM chi_tiet_dot_giam_gia ctdgg2
//                             JOIN dot_giam_gia dgg2 ON dgg2.id = ctdgg2.dot_giam_gia_id
//                             WHERE ctdgg2.san_pham_chi_tiet_id = spct.id
//                             AND dgg2.trang_thai_dot_giam_gia = 'ONGOING'
//                         ) > 0
//                         THEN (
//                            SELECT avg (ctdgg3.gia_ban_trc_giam)
//                             FROM chi_tiet_dot_giam_gia ctdgg3
//                                                                                 JOIN dot_giam_gia dgg3 ON dgg3.id = ctdgg3.dot_giam_gia_id
//                                                                                 WHERE ctdgg3.san_pham_chi_tiet_id = spct.id
//                                                                                 AND dgg3.trang_thai_dot_giam_gia = 'ONGOING'
//                        )
//                        ELSE spct.gia_ban
//                    END as gia_ban,
//                 AVG(dgg.gia_tri_giam_gia)                                    AS gia_tri_giam_gia,
//                 MAX(ctdgg.gia_ban_trc_giam)                                   AS gia_ban_trc_giam,
//              CASE
//                  WHEN AVG(dgg.gia_tri_giam_gia) IS NOT NULL
//                  THEN ROUND(
//                      (
//                          CASE
//                              WHEN (
//                                  SELECT COUNT(ctdgg2.id)
//                                  FROM chi_tiet_dot_giam_gia ctdgg2
//                                  JOIN dot_giam_gia dgg2 ON dgg2.id = ctdgg2.dot_giam_gia_id
//                                  WHERE ctdgg2.san_pham_chi_tiet_id = spct.id
//                                  AND dgg2.trang_thai_dot_giam_gia = 'ONGOING'
//                              ) > 0
//                              THEN (
//                                  SELECT AVG(ctdgg3.gia_ban_trc_giam)
//                                  FROM chi_tiet_dot_giam_gia ctdgg3
//                                  JOIN dot_giam_gia dgg3 ON dgg3.id = ctdgg3.dot_giam_gia_id
//                                  WHERE ctdgg3.san_pham_chi_tiet_id = spct.id
//                                  AND dgg3.trang_thai_dot_giam_gia = 'ONGOING'
//                              )
//                              ELSE spct.gia_ban
//                          END
//                      ) * (1 - AVG(dgg.gia_tri_giam_gia) / 100)
//                  , 0)
//                  ELSE NULL
//              END AS gia_ban_sau_giam,
//                 (
//                     SELECT MAX(spct1.gia_ban)
//                     FROM san_pham_chi_tiet spct1
//                     WHERE spct1.san_pham_id = spct.san_pham_id
//                 )                                                             AS max_gia_ban
//              FROM san_pham_chi_tiet spct
//              JOIN san_pham sp       ON sp.id  = spct.san_pham_id
//              JOIN mau_sac ms        ON ms.id  = spct.mau_sac_id
//              JOIN kich_co kc        ON kc.id  = spct.kich_co_id
//              JOIN hinh_anh ha       ON ha.san_pham_chi_tiet_id = spct.id
//              LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id
//              LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
//                                                   AND dgg.trang_thai = 0
//                                                   AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
//              WHERE ha.la_anh_chinh = true
//                AND spct.trang_thai = 0
//                AND (
//                    :#{#request.tenOrMa} IS NULL
//                    OR sp.ten_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
//                    OR sp.ma_san_pham  LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
//                )
//                AND (:#{#request.mauSacId}   IS NULL OR ms.id        = :#{#request.mauSacId})
//                AND (:#{#request.kichCoId}   IS NULL OR kc.id        = :#{#request.kichCoId})
//                AND (:#{#request.donGiaFrom} IS NULL OR spct.gia_ban >= :#{#request.donGiaFrom})
//                AND (:#{#request.donGiaTo}   IS NULL OR spct.gia_ban <= :#{#request.donGiaTo})
//              GROUP BY
//                 spct.id,
//                 spct.ma_san_pham_chi_tiet,
//                 spct.ngay_tao,
//                 spct.so_luong,
//                 spct.gia_ban,
//                 spct.san_pham_id,
//                 ha.duong_dan_anh,
//                 sp.ten_san_pham,
//                 ms.ten_mau_sac,
//                 kc.ten_kich_co
//                   ORDER BY MAX(ctdgg.ngay_tao) DESC, spct.ngay_tao DESC
//            """, countQuery = """
//              SELECT COUNT(DISTINCT spct.id)
//              FROM san_pham_chi_tiet spct
//              JOIN san_pham sp       ON sp.id  = spct.san_pham_id
//              JOIN mau_sac ms        ON ms.id  = spct.mau_sac_id
//              JOIN kich_co kc        ON kc.id  = spct.kich_co_id
//              JOIN hinh_anh ha       ON ha.san_pham_chi_tiet_id = spct.id
//              LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id
//              LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
//                                                   AND dgg.trang_thai = 0
//                                                   AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
//              WHERE ha.la_anh_chinh = true
//                AND spct.trang_thai = 0
//                AND (
//                    :#{#request.tenOrMa} IS NULL
//                    OR sp.ten_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
//                    OR sp.ma_san_pham  LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
//                )
//                AND (:#{#request.mauSacId}   IS NULL OR ms.id        = :#{#request.mauSacId})
//                AND (:#{#request.kichCoId}   IS NULL OR kc.id        = :#{#request.kichCoId})
//                AND (:#{#request.donGiaFrom} IS NULL OR spct.gia_ban >= :#{#request.donGiaFrom})
//                AND (:#{#request.donGiaTo}   IS NULL OR spct.gia_ban <= :#{#request.donGiaTo})
//            """, nativeQuery = true)
//    Page<ChonSanPhamResponse> getAllChonSanPhamChoGioHang(Pageable pageable, SearchSanPhamBanHangRequest request);
@Query(value = """
          SELECT
             ROW_NUMBER() OVER ( ORDER BY MAX(ctdgg.ngay_tao) DESC ,spct.ngay_tao DESC) AS orderNumber,
             spct.id,
             spct.ma_san_pham_chi_tiet,
             ha.duong_dan_anh,
             sp.ten_san_pham,
             ms.ten_mau_sac,
             kc.ten_kich_co,
             spct.so_luong,
             spct.gia_ban AS gia_ban,
             AVG(dgg.gia_tri_giam_gia) AS gia_tri_giam_gia,
             spct.gia_ban AS gia_ban_trc_giam,
             CASE
                 WHEN AVG(dgg.gia_tri_giam_gia) IS NOT NULL
                 THEN ROUND(spct.gia_ban * (1 - AVG(dgg.gia_tri_giam_gia) / 100), 0)
                 ELSE NULL
             END AS gia_ban_sau_giam,
             (
                 SELECT MAX(spct1.gia_ban)
                 FROM san_pham_chi_tiet spct1
                 WHERE spct1.san_pham_id = spct.san_pham_id
             ) AS max_gia_ban
          FROM san_pham_chi_tiet spct
          JOIN san_pham sp       ON sp.id  = spct.san_pham_id
          JOIN mau_sac ms        ON ms.id  = spct.mau_sac_id
          JOIN kich_co kc        ON kc.id  = spct.kich_co_id
          JOIN hinh_anh ha       ON ha.san_pham_chi_tiet_id = spct.id
          LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
          LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
                                               AND dgg.trang_thai = 0
                                               AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
          WHERE ha.la_anh_chinh = true
            AND spct.trang_thai = 0
            AND (
                :#{#request.tenOrMa} IS NULL
                OR sp.ten_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
                OR sp.ma_san_pham  LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
            )
            AND (:#{#request.mauSacId}   IS NULL OR ms.id        = :#{#request.mauSacId})
            AND (:#{#request.kichCoId}   IS NULL OR kc.id        = :#{#request.kichCoId})
            AND (:#{#request.donGiaFrom} IS NULL OR spct.gia_ban >= :#{#request.donGiaFrom})
            AND (:#{#request.donGiaTo}   IS NULL OR spct.gia_ban <= :#{#request.donGiaTo})
          GROUP BY
             spct.id,
             spct.ma_san_pham_chi_tiet,
             spct.ngay_tao,
             spct.so_luong,
             spct.gia_ban,
             spct.san_pham_id,
             ha.duong_dan_anh,
             sp.ten_san_pham,
             ms.ten_mau_sac,
             kc.ten_kich_co
          ORDER BY MAX(ctdgg.ngay_tao) DESC, spct.ngay_tao DESC
        """, countQuery = """
          SELECT COUNT(DISTINCT spct.id)
          FROM san_pham_chi_tiet spct
          JOIN san_pham sp       ON sp.id  = spct.san_pham_id
          JOIN mau_sac ms        ON ms.id  = spct.mau_sac_id
          JOIN kich_co kc        ON kc.id  = spct.kich_co_id
          JOIN hinh_anh ha       ON ha.san_pham_chi_tiet_id = spct.id
          LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
          LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
                                               AND dgg.trang_thai = 0
                                               AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
          WHERE ha.la_anh_chinh = true
            AND spct.trang_thai = 0
            AND (
                :#{#request.tenOrMa} IS NULL
                OR sp.ten_san_pham LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
                OR sp.ma_san_pham  LIKE CONCAT('%', :#{#request.tenOrMa}, '%')
            )
            AND (:#{#request.mauSacId}   IS NULL OR ms.id        = :#{#request.mauSacId})
            AND (:#{#request.kichCoId}   IS NULL OR kc.id        = :#{#request.kichCoId})
            AND (:#{#request.donGiaFrom} IS NULL OR spct.gia_ban >= :#{#request.donGiaFrom})
            AND (:#{#request.donGiaTo}   IS NULL OR spct.gia_ban <= :#{#request.donGiaTo})
        """, nativeQuery = true)
Page<ChonSanPhamResponse> getAllChonSanPhamChoGioHang(Pageable pageable, SearchSanPhamBanHangRequest request);
    @Query("""
                select new udpm.hn.server.core.admin.banhang.dto.response.DanhSachSanPhamGioHangResponse(
                       ROW_NUMBER() OVER (ORDER BY hdct.ngayTao DESC),
                    hdct.id,
                    ha.duongDanAnh,
                    spct.maSanPhamChiTiet,
                    sp.tenSanPham,
                    ms.tenMauSac,
                    kc.tenKichCo,
                    hdct.donGia,
                    hdct.soLuong,
                    hdct.thanhTien,
                    spct.soLuong,
                   spct.giaBan,
                   hdct.giaBanTruocGiam ,
                    (
                        SELECT AVG(dgg.giaTriGiamGia)
                        FROM ChiTietDotGiamGia ctdgg
                        JOIN ctdgg.dotGiamGia dgg
                        WHERE ctdgg.sanPhamChiTiet = spct
                        AND dgg.trangThaiDotGiamGia = 'ONGOING'
                    ),
                    hdct.ngayTao,
                    (
                                        SELECT listagg(dgg.id, ',')
                                        FROM ChiTietDotGiamGia ctdgg2
                                        JOIN ctdgg2.dotGiamGia dgg
                                        WHERE ctdgg2.sanPhamChiTiet = spct
                                        AND dgg.trangThaiDotGiamGia = 'ONGOING'
                                    )
                    
                )
                from HoaDonChiTiet hdct
                join HoaDon hd on hd = hdct.hoaDon
                join SanPhamChiTiet spct on hdct.sanPhamChiTiet = spct
                join SanPham sp on sp = spct.sanPham
                join HinhAnh ha on ha.sanPhamChiTiet = spct
                join MauSac ms on ms = spct.mauSac
                join KichCo kc on kc = spct.kichCo
                where ha.laAnhChinh = true
                and hd.id = :id
                order by hdct.ngayTao desc
            """)
    Page<DanhSachSanPhamGioHangResponse> getDanhSachSanPhamGioHang(
            Pageable pageable,
            @Param("id") String id,
            SearchSanPhamGioHangRequest request);

    @Query("SELECT SUM(hdct.thanhTien) FROM HoaDonChiTiet  hdct where hdct.hoaDon=:hoaDon")
    BigDecimal sumAllTotalAmount(HoaDon hoaDon);

    @Query("""
            SELECT new udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaThichHopResponse(
                pgg.id,
                pgg.maPhieuGiamGia,
                pgg.tenPhieuGiamGia,
                pgg.loaiGiamGia,
                pgg.doiTuongApDung,
                pgg.giaTriGiam,
                pgg.giamToiDa,
                pgg.giaTriGiamToiThieu,
                pgg.soLuong,
                pgg.thoiGianKetThuc,
                pgg.trangThaiPhieuGiamGia,
                  pgg.trangThai
            )
            FROM PhieuGiamGia pgg
            WHERE pgg.thoiGianBatDau <= :thoiGianHienTai
              AND pgg.thoiGianKetThuc >= :thoiGianHienTai
              AND pgg.giaTriGiamToiThieu <= :tongTien
            AND (pgg.soLuong IS NULL OR pgg.soLuong > 0)
               AND pgg.doiTuongApDung='TAT_CA'
              AND pgg.trangThaiPhieuGiamGia = 'DANG_AP_DUNG'
              AND pgg.trangThai=0
            """)
    List<PhieuGiamGiaThichHopResponse> findPhieuHopLe(
            @Param("tongTien") BigDecimal tongTien,
            @Param("thoiGianHienTai") LocalDateTime thoiGianHienTai);

    @Query("""
            SELECT new udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaGoiYResponse(
              pgg.id,
                pgg.maPhieuGiamGia,
                pgg.tenPhieuGiamGia,
                pgg.loaiGiamGia,
                pgg.doiTuongApDung,
                pgg.giaTriGiam,
                pgg.giamToiDa,
                pgg.giaTriGiamToiThieu,
                pgg.soLuong,
                pgg.thoiGianKetThuc,
                pgg.trangThaiPhieuGiamGia,
                pgg.trangThai
            )
            FROM PhieuGiamGia pgg
            WHERE pgg.thoiGianBatDau <= :thoiGianHienTai
              AND pgg.thoiGianKetThuc >= :thoiGianHienTai
              AND pgg.giaTriGiamToiThieu > :tongTien
              AND (pgg.soLuong IS NULL OR pgg.soLuong > 0)
              AND pgg.trangThaiPhieuGiamGia = 'DANG_AP_DUNG'
              AND pgg.doiTuongApDung='TAT_CA'
                 AND pgg.trangThai=0
            ORDER BY pgg.giaTriGiamToiThieu ASC
            
            """)
    List<PhieuGiamGiaGoiYResponse> findPhieuGoiY(
            @Param("tongTien") BigDecimal tongTien,
            @Param("thoiGianHienTai") LocalDateTime thoiGianHienTai);

    @Query("""
            SELECT new udpm.hn.server.core.admin.banhang.dto.response.PhuongThucThanhToanResponse(
              pttt.id,
                pttt.tenPhuongThuc,
                pttt.anhDaiDien
            )
            FROM PhuongThucThanhToan pttt
            WHERE pttt.trangThai=0
            order by  pttt.ngayTao asc

            """)
    List<PhuongThucThanhToanResponse> getAllPTTT();
}
