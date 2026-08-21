package udpm.hn.server.core.customer.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamBanHangOnlineRequest;
import udpm.hn.server.core.customer.dto.response.HienThiSanPhamOnlineResponse;
import udpm.hn.server.repository.HoaDonRepository;

public interface CustomerBanHangRepository extends HoaDonRepository {

  @Query(
      value =
          """
        SELECT
           ROW_NUMBER() OVER (ORDER BY MAX(ctdgg.ngay_tao) DESC, sp.ngay_tao DESC) AS orderNumber,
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
           (
               SELECT COALESCE(SUM(s.so_luong), 0)
               FROM san_pham_chi_tiet s
               WHERE s.san_pham_id = sp.id AND s.trang_thai = 0
           ) AS soLuong,
           sp.trang_thai AS trangThai,
           MIN(spct.gia_ban) AS minGiaBan,
           MAX(spct.gia_ban) AS maxGiaBan,
           MAX(dgg.gia_tri_giam_gia) AS giaTriGiamGia,
           MIN(COALESCE(
               (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                FROM chi_tiet_dot_giam_gia c
                JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                WHERE c.san_pham_chi_tiet_id = spct.id
                  AND c.trang_thai = 0 AND d.trang_thai = 0
                  AND d.trang_thai_dot_giam_gia = 'ONGOING'
                  AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
               spct.gia_ban)) AS minGiaBanSauGiam,
           MAX(COALESCE(
               (SELECT ROUND(AVG(c.gia_ban_sau_giam), 0)
                FROM chi_tiet_dot_giam_gia c
                JOIN dot_giam_gia d ON d.id = c.dot_giam_gia_id
                WHERE c.san_pham_chi_tiet_id = spct.id
                  AND c.trang_thai = 0 AND d.trang_thai = 0
                  AND d.trang_thai_dot_giam_gia = 'ONGOING'
                  AND CURRENT_TIMESTAMP BETWEEN d.ngay_bat_dau AND d.ngay_ket_thuc),
               spct.gia_ban)) AS maxGiaBanSauGiam
        FROM san_pham sp
        LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id AND spct.trang_thai = 0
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
        GROUP BY
           sp.id,
           sp.ma_san_pham,
           sp.ten_san_pham,
           sp.trang_thai,
           sp.ngay_tao
        ORDER BY MAX(ctdgg.ngay_tao) DESC, sp.ngay_tao DESC
      """,
      countQuery =
          """
        SELECT COUNT(DISTINCT sp.id)
        FROM san_pham sp
        WHERE sp.trang_thai = 0
          AND (
              :#{#request.tenOrMa} IS NULL
              OR :#{#request.tenOrMa} = ''
              OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.tenOrMa}, '%'))
              OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.tenOrMa}, '%'))
          )
      """,
      nativeQuery = true)
  Page<HienThiSanPhamOnlineResponse> getAllSanPhamOnline(
      Pageable pageable, SearchSanPhamBanHangOnlineRequest request);
}
