package udpm.hn.server.core.customer.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamFilterRequest;
import udpm.hn.server.core.customer.dto.response.CustomerSanPhamChiTietOnlineResponse;
import udpm.hn.server.core.customer.dto.response.CustomerSanPhamChiTietResponse;
import udpm.hn.server.core.customer.dto.response.HienThiSanPhamOnlineResponse;
import udpm.hn.server.repository.SanPhamRepository;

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
           MAX(dgg.gia_tri_giam_gia) AS giaTriGiamGia,
           COALESCE(
               MIN(CASE WHEN spct.so_luong > 0 THEN
                   CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END
               END),
               MIN(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END)
           ) AS minGiaBanSauGiam,
           COALESCE(
               MAX(CASE WHEN spct.so_luong > 0 THEN
                   CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END
               END),
               MAX(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END)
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
        LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id
        LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
        LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
                                             AND dgg.trang_thai = 0
                                             AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                             AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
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
          AND (:#{#request.hasKieuDangFilter()} = false OR sp.kieu_dang_id IN (:#{#request.getKieuDangIdsForQuery()}))
        GROUP BY
           sp.id,
           sp.ma_san_pham,
           sp.ten_san_pham,
           sp.trang_thai,
           sp.ngay_tao
        HAVING (:minGia IS NULL OR COALESCE(
                   MIN(CASE WHEN spct.so_luong > 0 THEN
                       CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                            THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                            ELSE spct.gia_ban END
                   END),
                   MIN(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                            THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                            ELSE spct.gia_ban END)
               ) >= :minGia)
           AND (:maxGia IS NULL OR COALESCE(
                   MAX(CASE WHEN spct.so_luong > 0 THEN
                       CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                            THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                            ELSE spct.gia_ban END
                   END),
                   MAX(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                            THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                            ELSE spct.gia_ban END)
               ) <= :maxGia)
        ) sp
       """,
      countQuery =
          """
        SELECT COUNT(*) FROM (
            SELECT sp.id
            FROM san_pham sp
            LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id
            LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
            LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
                                                 AND dgg.trang_thai = 0
                                                 AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                                 AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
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
              AND (:#{#request.hasKieuDangFilter()} = false OR sp.kieu_dang_id IN (:#{#request.getKieuDangIdsForQuery()}))
            GROUP BY sp.id
            HAVING (:minGia IS NULL OR COALESCE(
                       MIN(CASE WHEN spct.so_luong > 0 THEN
                           CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                                THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                                ELSE spct.gia_ban END
                       END),
                       MIN(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                                THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                                ELSE spct.gia_ban END)
                   ) >= :minGia)
               AND (:maxGia IS NULL OR COALESCE(
                       MAX(CASE WHEN spct.so_luong > 0 THEN
                           CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                                THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                                ELSE spct.gia_ban END
                       END),
                       MAX(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                                THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                                ELSE spct.gia_ban END)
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
            CASE
                WHEN dgg.gia_tri_giam_gia IS NOT NULL
                THEN COALESCE(ctdgg.gia_ban_sau_giam, ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0))
                ELSE spct.gia_ban
            END AS giaBanSauGiam,
            ms.id AS mauSacId,
            ms.ten_mau_sac AS tenMauSac,
            ms.ma_mau_hex AS maMauHex,
            kc.id AS kichCoId,
            kc.ten_kich_co AS tenKichCo
        FROM san_pham_chi_tiet spct
        LEFT JOIN mau_sac ms ON ms.id = spct.mau_sac_id
        LEFT JOIN kich_co kc ON kc.id = spct.kich_co_id
        LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
        LEFT JOIN dot_giam_gia dgg            ON dgg.id = ctdgg.dot_giam_gia_id
                                             AND dgg.trang_thai = 0
                                             AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                             AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
        WHERE spct.san_pham_id = :sanPhamId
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
                MAX(dgg.gia_tri_giam_gia) AS giaTriGiamGia,
                COALESCE(
                    MIN(CASE WHEN spct.so_luong > 0 THEN
                        CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END
                    END),
                    MIN(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END)
                ) AS minGiaBanSauGiam,
                COALESCE(
                    MAX(CASE WHEN spct.so_luong > 0 THEN
                        CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END
                    END),
                    MAX(CASE WHEN dgg.gia_tri_giam_gia IS NOT NULL
                        THEN ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0)
                        ELSE spct.gia_ban END)
                ) AS maxGiaBanSauGiam,
                COALESCE(
                    (SELECT SUM(hdct2.so_luong) 
                     FROM hoa_don_chi_tiet hdct2 
                     JOIN hoa_don hd2 ON hd2.id = hdct2.hoa_don_id 
                     WHERE hdct2.san_pham_chi_tiet_id IN (SELECT spct2.id FROM san_pham_chi_tiet spct2 WHERE spct2.san_pham_id = sp.id) 
                       AND hd2.trang_thai_hoa_don IN ('DA_HOAN_THANH', 'DA_GIAO_HANG')), 0
                ) AS tongDaBan,
                ROW_NUMBER() OVER (ORDER BY COALESCE(
                    (SELECT SUM(hdct2.so_luong) 
                     FROM hoa_don_chi_tiet hdct2 
                     JOIN hoa_don hd2 ON hd2.id = hdct2.hoa_don_id 
                     WHERE hdct2.san_pham_chi_tiet_id IN (SELECT spct2.id FROM san_pham_chi_tiet spct2 WHERE spct2.san_pham_id = sp.id) 
                       AND hd2.trang_thai_hoa_don IN ('DA_HOAN_THANH', 'DA_GIAO_HANG')), 0
                ) DESC) AS rn
            FROM san_pham sp
            LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id
            LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
            LEFT JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                                       AND dgg.trang_thai = 0
                                       AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                       AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
            WHERE sp.trang_thai = 0
            GROUP BY sp.id, sp.ma_san_pham, sp.ten_san_pham, sp.trang_thai
        ) ranked
        ORDER BY ranked.tongDaBan DESC
        LIMIT :limit
    """,
      nativeQuery = true)
  List<HienThiSanPhamOnlineResponse> getSanPhamBanChay(@Param("limit") int limit);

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
                CAST(COALESCE(SUM(spct.so_luong), 0) AS SIGNED) AS soLuong,
                sp.trang_thai AS trangThai,
                MIN(spct.gia_ban) AS minGiaBan,
                MAX(spct.gia_ban) AS maxGiaBan,
                MAX(dgg.gia_tri_giam_gia) AS giaTriGiamGia,
                MIN(COALESCE(ctdgg.gia_ban_sau_giam, ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0))) AS minGiaBanSauGiam,
                MAX(COALESCE(ctdgg.gia_ban_sau_giam, ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0))) AS maxGiaBanSauGiam,
                COALESCE(SUM(hdct.so_luong), 0) AS tongDaBan,
                ROW_NUMBER() OVER (ORDER BY MAX(dgg.gia_tri_giam_gia) DESC, sp.ngay_tao DESC) AS rn
            FROM san_pham sp
            JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id AND spct.so_luong > 0
            JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
            JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                                  AND dgg.trang_thai = 0
                                  AND (
                                      dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                      OR CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                                  )
            LEFT JOIN hoa_don_chi_tiet hdct ON hdct.san_pham_chi_tiet_id = spct.id
            LEFT JOIN hoa_don hd ON hd.id = hdct.hoa_don_id
                                 AND hd.trang_thai_hoa_don IN ('DA_HOAN_THANH', 'DA_GIAO_HANG')
            WHERE sp.trang_thai = 0
            GROUP BY sp.id, sp.ma_san_pham, sp.ten_san_pham, sp.trang_thai, sp.ngay_tao
        ) ranked
        ORDER BY ranked.giaTriGiamGia DESC, ranked.rn ASC
        LIMIT :limit
    """,
      nativeQuery = true)
  List<HienThiSanPhamOnlineResponse> getSanPhamDangGiamGia(@Param("limit") int limit);

  @Query(
      value =
          """
        SELECT
            ROW_NUMBER() OVER (ORDER BY filtered.giaBanSauGiam ASC, filtered.tenSanPham ASC) AS orderNumber,
            filtered.id AS id,
            filtered.sanPhamId AS sanPhamId,
            filtered.maSanPham AS maSanPham,
            filtered.tenSanPham AS tenSanPham,
            filtered.maSanPhamChiTiet AS maSanPhamChiTiet,
            filtered.duongDanAnh AS duongDanAnh,
            filtered.soLuong AS soLuong,
            filtered.giaBan AS giaBan,
            filtered.giaTriGiamGia AS giaTriGiamGia,
            filtered.giaBanSauGiam AS giaBanSauGiam,
            filtered.mauSacId AS mauSacId,
            filtered.tenMauSac AS tenMauSac,
            filtered.maMauHex AS maMauHex,
            filtered.kichCoId AS kichCoId,
            filtered.tenKichCo AS tenKichCo
        FROM (
            SELECT
                spct.id AS id,
                sp.id AS sanPhamId,
                sp.ma_san_pham AS maSanPham,
                sp.ten_san_pham AS tenSanPham,
                spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
                (
                    SELECT ha.duong_dan_anh
                    FROM hinh_anh ha
                    WHERE ha.san_pham_chi_tiet_id = spct.id AND ha.la_anh_chinh = true
                    LIMIT 1
                ) AS duongDanAnh,
                spct.so_luong AS soLuong,
                spct.gia_ban AS giaBan,
                dgg.gia_tri_giam_gia AS giaTriGiamGia,
                CASE
                    WHEN dgg.gia_tri_giam_gia IS NOT NULL
                    THEN COALESCE(ctdgg.gia_ban_sau_giam, ROUND(spct.gia_ban * (1 - dgg.gia_tri_giam_gia / 100), 0))
                    ELSE spct.gia_ban
                END AS giaBanSauGiam,
                ms.id AS mauSacId,
                ms.ten_mau_sac AS tenMauSac,
                ms.ma_mau_hex AS maMauHex,
                kc.id AS kichCoId,
                kc.ten_kich_co AS tenKichCo
            FROM san_pham_chi_tiet spct
            JOIN san_pham sp ON sp.id = spct.san_pham_id
            LEFT JOIN mau_sac ms ON ms.id = spct.mau_sac_id
            LEFT JOIN kich_co kc ON kc.id = spct.kich_co_id
            LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id AND ctdgg.trang_thai = 0
            LEFT JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                                       AND dgg.trang_thai = 0
                                       AND (
                                           dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                           OR CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                                       )
            WHERE sp.trang_thai = 0
              AND spct.so_luong > 0
        ) filtered
        WHERE (:minGia IS NULL OR filtered.giaBanSauGiam >= :minGia)
          AND (:maxGia IS NULL OR filtered.giaBanSauGiam <= :maxGia)
        ORDER BY filtered.giaBanSauGiam ASC, filtered.tenSanPham ASC
        LIMIT :limit
    """,
      nativeQuery = true)
  List<CustomerSanPhamChiTietOnlineResponse> getSanPhamChiTietTheoGia(
      @Param("minGia") BigDecimal minGia,
      @Param("maxGia") BigDecimal maxGia,
      @Param("limit") int limit);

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
            COUNT(DISTINCT ctdgg.san_pham_chi_tiet_id) AS soLuongSanPham,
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
        WHERE dgg.trang_thai = 0
          AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
          AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
        GROUP BY dgg.id
        ORDER BY dgg.ngay_ket_thuc ASC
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
}
