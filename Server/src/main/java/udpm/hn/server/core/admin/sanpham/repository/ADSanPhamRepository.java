package udpm.hn.server.core.admin.sanpham.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamDetailResponse;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamResponse;
import udpm.hn.server.repository.SanPhamRepository;

import udpm.hn.server.entity.SanPham;

@Repository
public interface ADSanPhamRepository extends SanPhamRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY sp.ngay_tao DESC) AS orderNumber,
              sp.id AS id,
              sp.ma_san_pham AS maSanPham,
              sp.ten_san_pham AS tenSanPham,
              th.id AS thuongHieuId,
              th.ten_thuong_hieu AS tenThuongHieu,
              cl.id AS chatLieuId,
              cl.ten_chat_lieu AS tenChatLieu,
              xx.id AS xuatXuId,
              xx.ten_xuat_xu AS tenXuatXu,
              COALESCE(SUM(spct.so_luong), 0) AS soLuongTon,
              MIN(spct.gia_ban) AS minGiaBan,
              MAX(spct.gia_ban) AS maxGiaBan,
              (
                  SELECT MAX(
                      COALESCE(
                          ROUND(
                              (discount_spct.gia_ban - ctdgg.gia_ban_sau_giam)
                              * 100 / NULLIF(discount_spct.gia_ban, 0),
                              0
                          ),
                          dgg.gia_tri_giam_gia
                      )
                  )
                  FROM san_pham_chi_tiet discount_spct
                  INNER JOIN chi_tiet_dot_giam_gia ctdgg
                      ON ctdgg.san_pham_chi_tiet_id = discount_spct.id
                  INNER JOIN dot_giam_gia dgg
                      ON dgg.id = ctdgg.dot_giam_gia_id
                  WHERE discount_spct.san_pham_id = sp.id
                    AND dgg.trang_thai = 0
                    AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                    AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
              ) AS giaTriGiamGia,
              (
                  SELECT GROUP_CONCAT(DISTINCT dgg.ten_dot_giam_gia ORDER BY dgg.ten_dot_giam_gia SEPARATOR ', ')
                  FROM san_pham_chi_tiet discount_spct
                  INNER JOIN chi_tiet_dot_giam_gia ctdgg
                      ON ctdgg.san_pham_chi_tiet_id = discount_spct.id
                  INNER JOIN dot_giam_gia dgg
                      ON dgg.id = ctdgg.dot_giam_gia_id
                  WHERE discount_spct.san_pham_id = sp.id
                    AND dgg.trang_thai = 0
                    AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                    AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
              ) AS tenDotGiamGia,
              sp.trang_thai AS trangThai
          FROM san_pham sp
          LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
          LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
          LEFT JOIN xuat_xu xx ON sp.xuat_xu_id = xx.id
          LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id
          WHERE
              (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                  OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
              AND (:#{#request.xuatXuId} IS NULL OR :#{#request.xuatXuId} = '' OR sp.xuat_xu_id = :#{#request.xuatXuId})
              AND (:#{#request.trangThai} IS NULL OR sp.trang_thai = :#{#request.trangThai})
          GROUP BY sp.id, sp.ma_san_pham, sp.ten_san_pham, th.id, th.ten_thuong_hieu,
                   cl.id, cl.ten_chat_lieu, xx.id, xx.ten_xuat_xu, sp.trang_thai, sp.ngay_tao
          ORDER BY sp.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(DISTINCT sp.id)
          FROM san_pham sp
          LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
          LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
          LEFT JOIN xuat_xu xx ON sp.xuat_xu_id = xx.id
          WHERE
              (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                  OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
              AND (:#{#request.xuatXuId} IS NULL OR :#{#request.xuatXuId} = '' OR sp.xuat_xu_id = :#{#request.xuatXuId})
              AND (:#{#request.trangThai} IS NULL OR sp.trang_thai = :#{#request.trangThai})
          """,
      nativeQuery = true)
  Page<SanPhamResponse> getAllSanPham(SearchSanPhamRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT COUNT(DISTINCT sp.id)
          FROM san_pham sp
          WHERE
              (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                  OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
              AND (:#{#request.xuatXuId} IS NULL OR :#{#request.xuatXuId} = '' OR sp.xuat_xu_id = :#{#request.xuatXuId})
              AND sp.trang_thai = :trangThai
          """,
      nativeQuery = true)
  Long countByFiltersAndTrangThai(
      SearchSanPhamRequest request, @Param("trangThai") Integer trangThai);

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY sp.ngay_tao DESC) AS orderNumber,
              sp.id AS id,
              sp.ma_san_pham AS maSanPham,
              sp.ten_san_pham AS tenSanPham,
              th.id AS thuongHieuId,
              th.ten_thuong_hieu AS tenThuongHieu,
              cl.id AS chatLieuId,
              cl.ten_chat_lieu AS tenChatLieu,
              xx.id AS xuatXuId,
              xx.ten_xuat_xu AS tenXuatXu,
              COALESCE(SUM(spct.so_luong), 0) AS soLuongTon,
              MIN(spct.gia_ban) AS minGiaBan,
              MAX(spct.gia_ban) AS maxGiaBan,
              (
                  SELECT MAX(
                      COALESCE(
                          ROUND(
                              (discount_spct.gia_ban - ctdgg.gia_ban_sau_giam)
                              * 100 / NULLIF(discount_spct.gia_ban, 0),
                              0
                          ),
                          dgg.gia_tri_giam_gia
                      )
                  )
                  FROM san_pham_chi_tiet discount_spct
                  INNER JOIN chi_tiet_dot_giam_gia ctdgg
                      ON ctdgg.san_pham_chi_tiet_id = discount_spct.id
                  INNER JOIN dot_giam_gia dgg
                      ON dgg.id = ctdgg.dot_giam_gia_id
                  WHERE discount_spct.san_pham_id = sp.id
                    AND dgg.trang_thai = 0
                    AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                    AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
              ) AS giaTriGiamGia,
              (
                  SELECT GROUP_CONCAT(DISTINCT dgg.ten_dot_giam_gia ORDER BY dgg.ten_dot_giam_gia SEPARATOR ', ')
                  FROM san_pham_chi_tiet discount_spct
                  INNER JOIN chi_tiet_dot_giam_gia ctdgg
                      ON ctdgg.san_pham_chi_tiet_id = discount_spct.id
                  INNER JOIN dot_giam_gia dgg
                      ON dgg.id = ctdgg.dot_giam_gia_id
                  WHERE discount_spct.san_pham_id = sp.id
                    AND dgg.trang_thai = 0
                    AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                    AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
              ) AS tenDotGiamGia,
              sp.trang_thai AS trangThai
          FROM san_pham sp
          LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
          LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
          LEFT JOIN xuat_xu xx ON sp.xuat_xu_id = xx.id
          LEFT JOIN san_pham_chi_tiet spct ON sp.id = spct.san_pham_id
          WHERE
              (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                  OR LOWER(sp.ma_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
              AND (:#{#request.xuatXuId} IS NULL OR :#{#request.xuatXuId} = '' OR sp.xuat_xu_id = :#{#request.xuatXuId})
              AND (:#{#request.trangThai} IS NULL OR sp.trang_thai = :#{#request.trangThai})
          GROUP BY sp.id, sp.ma_san_pham, sp.ten_san_pham, th.id, th.ten_thuong_hieu,
                   cl.id, cl.ten_chat_lieu, xx.id, xx.ten_xuat_xu, sp.trang_thai, sp.ngay_tao
          ORDER BY sp.ngay_tao DESC
          """,
      nativeQuery = true)
  List<SanPhamResponse> getAllSanPhamForExport(SearchSanPhamRequest request);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(sp.ma_san_pham, 3) AS UNSIGNED)), 0) + 1
          FROM san_pham sp
          WHERE sp.ma_san_pham REGEXP '^SP[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaSanPhamSequence();

  boolean existsByMaSanPham(String maSanPham);

  @Query(
      value =
          """
          SELECT sp.*
          FROM san_pham sp
          WHERE sp.trang_thai = 0
            AND sp.thuong_hieu_id = :thuongHieuId
            AND sp.xuat_xu_id = :xuatXuId
            AND sp.chat_lieu_id = :chatLieuId
            AND sp.co_ao_id = :coAoId
            AND sp.ong_tay_ao_id = :tayAoId
            AND sp.khoa_id = :khoaId
            AND sp.hoa_tiet_id = :hoaTietId
            AND sp.kieu_dang_id = :kieuDangId
          ORDER BY sp.ngay_tao DESC
          LIMIT 1
          """,
      nativeQuery = true)
  Optional<SanPham> findFirstByProductAttributes(
      @Param("thuongHieuId") String thuongHieuId,
      @Param("xuatXuId") String xuatXuId,
      @Param("chatLieuId") String chatLieuId,
      @Param("coAoId") String coAoId,
      @Param("tayAoId") String tayAoId,
      @Param("khoaId") String khoaId,
      @Param("hoaTietId") String hoaTietId,
      @Param("kieuDangId") String kieuDangId);

  @Query(
      value =
          """
          SELECT
              sp.id AS id,
              sp.ma_san_pham AS maSanPham,
              sp.ten_san_pham AS tenSanPham,
              sp.mo_ta AS moTa,
              th.id AS thuongHieuId,
              th.ten_thuong_hieu AS tenThuongHieu,
              xx.id AS xuatXuId,
              xx.ten_xuat_xu AS tenXuatXu,
              cl.id AS chatLieuId,
              cl.ten_chat_lieu AS tenChatLieu,
              ca.id AS coAoId,
              ca.ten_co_ao AS tenCoAo,
              ta.id AS tayAoId,
              ta.ten_tay_ao AS tenTayAo,
              k.id AS khoaId,
              k.ten_khoa AS tenKhoa,
              ht.id AS hoaTietId,
              ht.ten_hoa_tiet AS tenHoaTiet,
              kd.id AS kieuDangId,
              kd.ten_kieu_dang AS tenKieuDang,
              sp.trang_thai AS trangThai
          FROM san_pham sp
          LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
          LEFT JOIN xuat_xu xx ON sp.xuat_xu_id = xx.id
          LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
          LEFT JOIN co_ao ca ON sp.co_ao_id = ca.id
          LEFT JOIN ong_tay_ao ta ON sp.ong_tay_ao_id = ta.id
          LEFT JOIN khoa k ON sp.khoa_id = k.id
          LEFT JOIN hoa_tiet ht ON sp.hoa_tiet_id = ht.id
          LEFT JOIN kieu_dang kd ON sp.kieu_dang_id = kd.id
          WHERE sp.id = :id
          """,
      nativeQuery = true)
  Optional<SanPhamDetailResponse> getSanPhamDetail(String id);
}
