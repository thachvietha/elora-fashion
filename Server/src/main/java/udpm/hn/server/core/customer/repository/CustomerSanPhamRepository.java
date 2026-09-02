package udpm.hn.server.core.customer.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamFilterRequest;
import udpm.hn.server.core.customer.dto.response.CustomerSanPhamChiTietResponse;
import udpm.hn.server.core.customer.dto.response.HienThiSanPhamOnlineResponse;
import udpm.hn.server.repository.SanPhamRepository;

import udpm.hn.server.core.customer.dto.response.CustomerSanPhamChiTietAiResponse;

@Repository
public interface CustomerSanPhamRepository extends SanPhamRepository {

  @Query(
      value =
          """
        SELECT sp.* FROM (
        SELECT
           ROW_NUMBER() OVER (ORDER BY sp.ngay_tao DESC) AS orderNumber,
           sp.id AS id,
           sp.ma_san_pham AS maSanPham,
           (
               SELECT ha.duong_dan_anh
               FROM hinh_anh ha
               JOIN san_pham_chi_tiet spct_img ON ha.san_pham_chi_tiet_id = spct_img.id
               WHERE spct_img.san_pham_id = sp.id AND ha.la_anh_chinh = true
               LIMIT 1
           ) AS duongDanAnh,
           sp.ten_san_pham AS tenSanPham,
           SUM(CASE WHEN spct.so_luong > 0 THEN spct.so_luong ELSE 0 END) AS soLuong,
           sp.trang_thai AS trangThai,
           COALESCE(
               MIN(CASE WHEN spct.so_luong > 0 THEN spct.gia_ban END),
               MIN(spct.gia_ban)
           ) AS minGiaBan,
           COALESCE(
               MAX(CASE WHEN spct.so_luong > 0 THEN spct.gia_ban END),
               MAX(spct.gia_ban)
           ) AS maxGiaBan,
           (
               SELECT MAX(d2.gia_tri_giam_gia)
               FROM chi_tiet_dot_giam_gia c2
               JOIN dot_giam_gia d2 ON d2.id = c2.dot_giam_gia_id
               JOIN san_pham_chi_tiet s2 ON s2.id = c2.san_pham_chi_tiet_id
               WHERE s2.san_pham_id = sp.id
                 AND c2.trang_thai = 0
                 AND d2.trang_thai = 0
                 AND d2.trang_thai_dot_giam_gia = 'ONGOING'
                 AND CURRENT_TIMESTAMP BETWEEN d2.ngay_bat_dau AND d2.ngay_ket_thuc
           ) AS giaTriGiamGia,
           COALESCE(
               MIN(CASE WHEN spct.so_luong > 0 THEN
                   COALESCE(
                       (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                        FROM chi_tiet_dot_giam_gia c
                        JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                        WHERE c.san_pham_chi_tiet_id = spct.id
                          AND c.trang_thai = 0 AND d.trang_thai = 0
                          AND d.trang_thai_dot_giam_gia = 'ONGOING'
                          AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                       spct.gia_ban)
               END),
               MIN(COALESCE(
                   (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                    FROM chi_tiet_dot_giam_gia c
                    JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                    WHERE c.san_pham_chi_tiet_id = spct.id
                      AND c.trang_thai = 0 AND d.trang_thai = 0
                      AND d.trang_thai_dot_giam_gia = 'ONGOING'
                      AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                   spct.gia_ban))
           ) AS minGiaBanSauGiam,
           COALESCE(
               MAX(CASE WHEN spct.so_luong > 0 THEN
                   COALESCE(
                       (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                        FROM chi_tiet_dot_giam_gia c
                        JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                        WHERE c.san_pham_chi_tiet_id = spct.id
                          AND c.trang_thai = 0 AND d.trang_thai = 0
                          AND d.trang_thai_dot_giam_gia = 'ONGOING'
                          AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                       spct.gia_ban)
               END),
               MAX(COALESCE(
                   (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                    FROM chi_tiet_dot_giam_gia c
                    JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                    WHERE c.san_pham_chi_tiet_id = spct.id
                      AND c.trang_thai = 0 AND d.trang_thai = 0
                      AND d.trang_thai_dot_giam_gia = 'ONGOING'
                      AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                   spct.gia_ban))
           ) AS maxGiaBanSauGiam,
           sp.ngay_tao AS ngayTao,
           COALESCE(
               (SELECT SUM(hdct.so_luong) 
                FROM hoa_don_chi_tiet hdct 
                JOIN hoa_don hd ON hd.id = hdct.hoa_don_id 
                WHERE hdct.san_pham_chi_tiet_id IN (SELECT spct2.id FROM san_pham_chi_tiet spct2 WHERE spct2.san_pham_id = sp.id) 
                  AND hd.trang_thai_hoa_don IN ('DA_HOAN_THANH', 'DA_GIAO_HANG')), 0
           ) AS tongDaBan
        FROM san_pham sp
        LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id AND spct.trang_thai = 0
        WHERE sp.trang_thai = 0
          AND (
              :#{#request.tenOrMa} IS NULL
              OR :#{#request.tenOrMa} = ''
              OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.tenOrMa}, '%'))
              OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.tenOrMa}, '%'))
          )
          AND (:#{#request.hasThuongHieuFilter()} = false OR sp.thuong_hieu_id IN (:#{#request.getThuongHieuIdsForQuery()}))
          AND (:#{#request.hasChatLieuFilter()} = false OR sp.chat_lieu_id IN (:#{#request.getChatLieuIdsForQuery()}))
          AND (:#{#request.hasCoAoFilter()} = false OR sp.co_ao_id IN (:#{#request.getCoAoIdsForQuery()}))
          AND (:#{#request.hasTayAoFilter()} = false OR sp.ong_tay_ao_id IN (:#{#request.getTayAoIdsForQuery()}))
          AND (:#{#request.hasKichCoFilter()} = false OR (spct.kich_co_id IN (:#{#request.getKichCoIdsForQuery()}) AND spct.so_luong > 0))
          AND (:#{#request.hasMauSacFilter()} = false OR (spct.mau_sac_id IN (:#{#request.getMauSacIdsForQuery()}) AND spct.so_luong > 0))
          AND (
              :#{#request.dotGiamGiaId} IS NULL
              OR :#{#request.dotGiamGiaId} = ''
              OR EXISTS (
                  SELECT 1 FROM chi_tiet_dot_giam_gia c2
                  JOIN san_pham_chi_tiet spct2 ON spct2.id = c2.san_pham_chi_tiet_id
                  WHERE spct2.san_pham_id = sp.id
                    AND c2.dot_giam_gia_id = :#{#request.dotGiamGiaId}
                    AND c2.trang_thai = 0
              )
          )
          AND (:#{#request.hasKieuDangFilter()} = false OR sp.kieu_dang_id IN (:#{#request.getKieuDangIdsForQuery()}))
        GROUP BY
           sp.id,
           sp.ma_san_pham,
           sp.ten_san_pham,
           sp.trang_thai,
           sp.ngay_tao
        HAVING (:minGia IS NULL OR minGiaBanSauGiam >= :minGia)
           AND (:maxGia IS NULL OR maxGiaBanSauGiam <= :maxGia)
        ) sp
        ORDER BY sp.ngayTao DESC, sp.id
       """,
      countQuery =
          """
        SELECT COUNT(*) FROM (
            SELECT sp.id
            FROM san_pham sp
            LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id AND spct.trang_thai = 0
            WHERE sp.trang_thai = 0
              AND (
                  :#{#request.tenOrMa} IS NULL
                  OR :#{#request.tenOrMa} = ''
                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.tenOrMa}, '%'))
                  OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.tenOrMa}, '%'))
              )
              AND (:#{#request.hasThuongHieuFilter()} = false OR sp.thuong_hieu_id IN (:#{#request.getThuongHieuIdsForQuery()}))
              AND (:#{#request.hasChatLieuFilter()} = false OR sp.chat_lieu_id IN (:#{#request.getChatLieuIdsForQuery()}))
              AND (:#{#request.hasCoAoFilter()} = false OR sp.co_ao_id IN (:#{#request.getCoAoIdsForQuery()}))
              AND (:#{#request.hasTayAoFilter()} = false OR sp.ong_tay_ao_id IN (:#{#request.getTayAoIdsForQuery()}))
              AND (:#{#request.hasKichCoFilter()} = false OR (spct.kich_co_id IN (:#{#request.getKichCoIdsForQuery()}) AND spct.so_luong > 0))
              AND (:#{#request.hasMauSacFilter()} = false OR (spct.mau_sac_id IN (:#{#request.getMauSacIdsForQuery()}) AND spct.so_luong > 0))
              AND (
                  :#{#request.dotGiamGiaId} IS NULL
                  OR :#{#request.dotGiamGiaId} = ''
                  OR EXISTS (
                      SELECT 1 FROM chi_tiet_dot_giam_gia c2
                      JOIN san_pham_chi_tiet spct2 ON spct2.id = c2.san_pham_chi_tiet_id
                      WHERE spct2.san_pham_id = sp.id
                        AND c2.dot_giam_gia_id = :#{#request.dotGiamGiaId}
                        AND c2.trang_thai = 0
                  )
              )
              AND (:#{#request.hasKieuDangFilter()} = false OR sp.kieu_dang_id IN (:#{#request.getKieuDangIdsForQuery()}))
            GROUP BY sp.id
            HAVING (:minGia IS NULL OR COALESCE(
                       MIN(CASE WHEN spct.so_luong > 0 THEN
                           COALESCE(
                               (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                                FROM chi_tiet_dot_giam_gia c
                                JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                                WHERE c.san_pham_chi_tiet_id = spct.id
                                  AND c.trang_thai = 0 AND d.trang_thai = 0
                                  AND d.trang_thai_dot_giam_gia = 'ONGOING'
                                  AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                               spct.gia_ban)
                       END),
                       MIN(COALESCE(
                           (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                            FROM chi_tiet_dot_giam_gia c
                            JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                            WHERE c.san_pham_chi_tiet_id = spct.id
                              AND c.trang_thai = 0 AND d.trang_thai = 0
                              AND d.trang_thai_dot_giam_gia = 'ONGOING'
                              AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                           spct.gia_ban))
                   ) >= :minGia)
               AND (:maxGia IS NULL OR COALESCE(
                       MAX(CASE WHEN spct.so_luong > 0 THEN
                           COALESCE(
                               (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                                FROM chi_tiet_dot_giam_gia c
                                JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                                WHERE c.san_pham_chi_tiet_id = spct.id
                                  AND c.trang_thai = 0 AND d.trang_thai = 0
                                  AND d.trang_thai_dot_giam_gia = 'ONGOING'
                                  AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                               spct.gia_ban)
                       END),
                       MAX(COALESCE(
                           (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                            FROM chi_tiet_dot_giam_gia c
                            JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                            WHERE c.san_pham_chi_tiet_id = spct.id
                              AND c.trang_thai = 0 AND d.trang_thai = 0
                              AND d.trang_thai_dot_giam_gia = 'ONGOING'
                              AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                           spct.gia_ban))
                   ) <= :maxGia)
        ) AS count_tmp
       """,
      nativeQuery = true)
  Page<HienThiSanPhamOnlineResponse> searchSanPhamOnline(
      Pageable pageable,
      @Param("request") SearchSanPhamFilterRequest request,
      @Param("minGia") BigDecimal minGia,
      @Param("maxGia") BigDecimal maxGia);

  @Query(
      value =
          """
        SELECT
            spct.id AS id,
            spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
            spct.so_luong AS soLuong,
            spct.gia_ban AS giaBan,
            COALESCE(
                (
                    SELECT ROUND(AVG(ctdgg.gia_ban_sau_giam), 0)
                    FROM chi_tiet_dot_giam_gia ctdgg
                    JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                    WHERE ctdgg.san_pham_chi_tiet_id = spct.id
                      AND ctdgg.trang_thai = 0
                      AND dgg.trang_thai = 0
                      AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                      AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                ),
                spct.gia_ban
            ) AS giaBanSauGiam,
            ms.id AS mauSacId,
            ms.ten_mau_sac AS tenMauSac,
            ms.ma_mau_hex AS maMauHex,
            kc.id AS kichCoId,
            kc.ten_kich_co AS tenKichCo
        FROM san_pham_chi_tiet spct
        LEFT JOIN mau_sac ms ON ms.id = spct.mau_sac_id
        LEFT JOIN kich_co kc ON kc.id = spct.kich_co_id
        WHERE spct.san_pham_id = :sanPhamId
          AND spct.trang_thai = 0
    """,
      nativeQuery = true)
  List<CustomerSanPhamChiTietResponse> getChiTietVariantsBySanPhamId(
      @Param("sanPhamId") String sanPhamId);

  @Query(
      value =
          """
        SELECT DISTINCT ha.duong_dan_anh
        FROM hinh_anh ha
        JOIN san_pham_chi_tiet spct ON ha.san_pham_chi_tiet_id = spct.id
        WHERE spct.san_pham_id = :sanPhamId
    """,
      nativeQuery = true)
  List<String> getImagesBySanPhamId(@Param("sanPhamId") String sanPhamId);

  @Query(
      value =
          """
        SELECT ha.san_pham_chi_tiet_id, ha.duong_dan_anh
        FROM hinh_anh ha
        JOIN san_pham_chi_tiet spct ON spct.id = ha.san_pham_chi_tiet_id
        WHERE spct.san_pham_id = :sanPhamId
          AND ha.danh_gia_id IS NULL
        ORDER BY ha.la_anh_chinh DESC, ha.ngay_tao ASC
    """,
      nativeQuery = true)
  List<Object[]> getImagesBySanPhamIdGroupedByVariant(@Param("sanPhamId") String sanPhamId);

  @Query(
      value =
          """
        SELECT
            ranked.id          AS id,
            ranked.maSanPham   AS maSanPham,
            ranked.tenSanPham  AS tenSanPham,
            ranked.duongDanAnh AS duongDanAnh,
            ranked.soLuong     AS soLuong,
            ranked.trangThai   AS trangThai,
            ranked.minGiaBan   AS minGiaBan,
            ranked.maxGiaBan   AS maxGiaBan,
            ranked.giaTriGiamGia     AS giaTriGiamGia,
            ranked.minGiaBanSauGiam  AS minGiaBanSauGiam,
            ranked.maxGiaBanSauGiam  AS maxGiaBanSauGiam,
            ranked.rn AS orderNumber,
            ranked.tongDaBan AS tongDaBan
        FROM (
            SELECT
                sp.id AS id,
                sp.ma_san_pham AS maSanPham,
                sp.ten_san_pham AS tenSanPham,
                (
                    SELECT ha.duong_dan_anh
                    FROM hinh_anh ha
                    JOIN san_pham_chi_tiet si ON ha.san_pham_chi_tiet_id = si.id
                    WHERE si.san_pham_id = sp.id AND ha.la_anh_chinh = true
                    LIMIT 1
                ) AS duongDanAnh,
                CAST(COALESCE(SUM(CASE WHEN spct.so_luong > 0 THEN spct.so_luong ELSE 0 END), 0) AS SIGNED) AS soLuong,
                sp.trang_thai AS trangThai,
                COALESCE(
                    MIN(CASE WHEN spct.so_luong > 0 THEN spct.gia_ban END),
                    MIN(spct.gia_ban)
                ) AS minGiaBan,
                COALESCE(
                    MAX(CASE WHEN spct.so_luong > 0 THEN spct.gia_ban END),
                    MAX(spct.gia_ban)
                ) AS maxGiaBan,
                (
                    SELECT MAX(d2.gia_tri_giam_gia)
                    FROM chi_tiet_dot_giam_gia c2
                    JOIN dot_giam_gia d2 ON d2.id = c2.dot_giam_gia_id
                    JOIN san_pham_chi_tiet s2 ON s2.id = c2.san_pham_chi_tiet_id
                    WHERE s2.san_pham_id = sp.id
                      AND c2.trang_thai = 0 AND d2.trang_thai = 0
                      AND d2.trang_thai_dot_giam_gia = 'ONGOING'
                      AND CURRENT_TIMESTAMP BETWEEN d2.ngay_bat_dau AND d2.ngay_ket_thuc
                ) AS giaTriGiamGia,
                COALESCE(
                    MIN(CASE WHEN spct.so_luong > 0 THEN
                        COALESCE(
                            (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                             FROM chi_tiet_dot_giam_gia c
                             JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                             WHERE c.san_pham_chi_tiet_id = spct.id
                               AND c.trang_thai = 0 AND d.trang_thai = 0
                               AND d.trang_thai_dot_giam_gia = 'ONGOING'
                               AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                            spct.gia_ban)
                    END),
                    MIN(COALESCE(
                        (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                         FROM chi_tiet_dot_giam_gia c
                         JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                         WHERE c.san_pham_chi_tiet_id = spct.id
                           AND c.trang_thai = 0 AND d.trang_thai = 0
                           AND d.trang_thai_dot_giam_gia = 'ONGOING'
                           AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                        spct.gia_ban))
                ) AS minGiaBanSauGiam,
                COALESCE(
                    MAX(CASE WHEN spct.so_luong > 0 THEN
                        COALESCE(
                            (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                             FROM chi_tiet_dot_giam_gia c
                             JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                             WHERE c.san_pham_chi_tiet_id = spct.id
                               AND c.trang_thai = 0 AND d.trang_thai = 0
                               AND d.trang_thai_dot_giam_gia = 'ONGOING'
                               AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                            spct.gia_ban)
                    END),
                    MAX(COALESCE(
                        (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                         FROM chi_tiet_dot_giam_gia c
                         JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                         WHERE c.san_pham_chi_tiet_id = spct.id
                           AND c.trang_thai = 0 AND d.trang_thai = 0
                           AND d.trang_thai_dot_giam_gia = 'ONGOING'
                           AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
                        spct.gia_ban))
                ) AS maxGiaBanSauGiam,
                COALESCE(
                    (SELECT SUM(hdct2.so_luong) 
                     FROM hoa_don_chi_tiet hdct2 
                     JOIN hoa_don hd2 ON hd2.id = hdct2.hoa_don_id 
                     WHERE hdct2.san_pham_chi_tiet_id IN (SELECT spct2.id FROM san_pham_chi_tiet spct2 WHERE spct2.san_pham_id = sp.id) 
                       AND hd2.trang_thai_hoa_don IN ('DA_HOAN_THANH', 'DA_GIAO_HANG')), 0
                ) AS tongDaBan,
                sp.ngay_tao AS ngayTao,
                ROW_NUMBER() OVER (ORDER BY COALESCE(
                    (SELECT SUM(hdct2.so_luong) 
                     FROM hoa_don_chi_tiet hdct2 
                     JOIN hoa_don hd2 ON hd2.id = hdct2.hoa_don_id 
                     WHERE hdct2.san_pham_chi_tiet_id IN (SELECT spct2.id FROM san_pham_chi_tiet spct2 WHERE spct2.san_pham_id = sp.id) 
                       AND hd2.trang_thai_hoa_don IN ('DA_HOAN_THANH', 'DA_GIAO_HANG')), 0
                ) DESC) AS rn
            FROM san_pham sp
            LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id AND spct.trang_thai = 0
            WHERE sp.trang_thai = 0
            GROUP BY sp.id, sp.ma_san_pham, sp.ten_san_pham, sp.trang_thai
        ) ranked
        ORDER BY ranked.tongDaBan DESC, ranked.ngayTao DESC
        LIMIT :limit
    """,
      nativeQuery = true)
  List<HienThiSanPhamOnlineResponse> getSanPhamBanChay(@Param("limit") int limit);

  @Query(
      value =
          """
        SELECT
            dgg.id AS id,
            dgg.ma_dot_giam_gia AS maDotGiamGia,
            dgg.ten_dot_giam_gia AS tenDotGiamGia,
            dgg.gia_tri_giam_gia AS giaTriGiamGia,
            dgg.ngay_bat_dau AS ngayBatDau,
            dgg.ngay_ket_thuc AS ngayKetThuc,
            dgg.mo_ta AS moTa,
            COUNT(DISTINCT spctDem.san_pham_id) AS soLuongSanPham,
            (
                SELECT ha.duong_dan_anh
                FROM hinh_anh ha
                JOIN san_pham_chi_tiet spct ON ha.san_pham_chi_tiet_id = spct.id
                JOIN chi_tiet_dot_giam_gia c ON c.san_pham_chi_tiet_id = spct.id AND c.dot_giam_gia_id = dgg.id
                WHERE ha.la_anh_chinh = true
                LIMIT 1
            ) AS duongDanAnh
        FROM dot_giam_gia dgg
        LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.dot_giam_gia_id = dgg.id AND ctdgg.trang_thai = 0
        LEFT JOIN san_pham_chi_tiet spctDem ON spctDem.id = ctdgg.san_pham_chi_tiet_id
        WHERE dgg.trang_thai = 0
          AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
          AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
        GROUP BY dgg.id
        ORDER BY dgg.ngay_ket_thuc ASC, dgg.ngay_tao DESC
        LIMIT 5
    """,
      nativeQuery = true)
  List<DotGiamGiaProjection> getActiveDotGiamGia();

  interface DotGiamGiaProjection {
    String getId();

    String getMaDotGiamGia();

    String getTenDotGiamGia();

    java.math.BigDecimal getGiaTriGiamGia();

    java.time.LocalDateTime getNgayBatDau();

    java.time.LocalDateTime getNgayKetThuc();

    String getMoTa();

    Integer getSoLuongSanPham();

    String getDuongDanAnh();
  }

  @Query(
      value =
          """
        SELECT
            sp.id AS sanPhamId,
            sp.ten_san_pham AS tenSanPham,
            sp.ma_san_pham AS maSanPham,
            spct.id AS id,
            spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
            spct.so_luong AS soLuong,
            spct.gia_ban AS giaBan,
            COALESCE(
                (
                    SELECT ROUND(AVG(ctdgg.gia_ban_sau_giam), 0)
                    FROM chi_tiet_dot_giam_gia ctdgg
                    JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                    WHERE ctdgg.san_pham_chi_tiet_id = spct.id
                      AND ctdgg.trang_thai = 0
                      AND dgg.trang_thai = 0
                      AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                      AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                ),
                spct.gia_ban
            ) AS giaBanSauGiam,
            (
                SELECT MAX(dgg.gia_tri_giam_gia)
                FROM chi_tiet_dot_giam_gia ctdgg
                JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                WHERE ctdgg.san_pham_chi_tiet_id = spct.id
                  AND ctdgg.trang_thai = 0
                  AND dgg.trang_thai = 0
                  AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                  AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
            ) AS giaTriGiamGia,
            ms.ten_mau_sac AS tenMauSac,
            kc.ten_kich_co AS tenKichCo,
            (
                SELECT ha.duong_dan_anh
                FROM hinh_anh ha
                WHERE ha.san_pham_chi_tiet_id = spct.id AND ha.la_anh_chinh = true
                LIMIT 1
            ) AS duongDanAnh
        FROM san_pham_chi_tiet spct
        JOIN san_pham sp ON sp.id = spct.san_pham_id
        LEFT JOIN mau_sac ms ON ms.id = spct.mau_sac_id
        LEFT JOIN kich_co kc ON kc.id = spct.kich_co_id
        WHERE spct.trang_thai = 0 AND sp.trang_thai = 0
          AND (:maxGia IS NULL OR 
               COALESCE(
                   (
                       SELECT ROUND(AVG(ctdgg.gia_ban_sau_giam), 0)
                       FROM chi_tiet_dot_giam_gia ctdgg
                       JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                       WHERE ctdgg.san_pham_chi_tiet_id = spct.id
                         AND ctdgg.trang_thai = 0
                         AND dgg.trang_thai = 0
                         AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                         AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                   ),
                   spct.gia_ban
               ) <= :maxGia)
        ORDER BY spct.ngay_tao DESC
        LIMIT :limit
    """,
      nativeQuery = true)
  List<CustomerSanPhamChiTietAiResponse> getAllSanPhamChiTietForAi(
      @Param("maxGia") java.math.BigDecimal maxGia, 
      @Param("limit") int limit);
}
