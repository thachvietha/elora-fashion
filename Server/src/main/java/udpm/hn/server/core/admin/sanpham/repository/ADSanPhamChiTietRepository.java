package udpm.hn.server.core.admin.sanpham.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamChiTietDetailResponse;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamChiTietResponse;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.SanPhamChiTietRepository;

@Repository
public interface ADSanPhamChiTietRepository extends SanPhamChiTietRepository {

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(spct.ma_san_pham_chi_tiet, 5) AS UNSIGNED)), 0) + 1
          FROM san_pham_chi_tiet spct
          WHERE spct.ma_san_pham_chi_tiet REGEXP '^SPCT[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaSanPhamChiTietSequence();

  boolean existsByMaSanPhamChiTiet(String maSanPhamChiTiet);

  @Query(
      """
      SELECT spct
      FROM SanPhamChiTiet spct
      LEFT JOIN spct.sanPham sp
      WHERE spct.trangThai = :trangThai
        AND sp.trangThai = :trangThai
        AND spct.soLuong < :threshold
      ORDER BY spct.soLuong ASC, spct.ngayTao DESC
      """)
  List<SanPhamChiTiet> findLowStockDetails(
      @Param("threshold") Long threshold, @Param("trangThai") EntityStatus trangThai);

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY CASE WHEN dgg_info.giaTriGiamGia IS NOT NULL THEN 1 ELSE 0 END DESC, spct.ngay_tao DESC) AS orderNumber,
              spct.id AS id,
              spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
              sp.id AS sanPhamId,
              sp.ma_san_pham AS maSanPham,
              sp.ten_san_pham AS tenSanPham,
              ms.id AS mauSacId,
              ms.ten_mau_sac AS tenMauSac,
              kc.id AS kichCoId,
              kc.ten_kich_co AS tenKichCo,
              spct.so_luong AS soLuong,
              spct.gia_ban AS giaBan,
              (
                  SELECT ha.duong_dan_anh
                  FROM hinh_anh ha
                  WHERE ha.san_pham_chi_tiet_id = spct.id
                  ORDER BY ha.la_anh_chinh DESC, ha.ngay_tao ASC
                  LIMIT 1
              ) AS anhSanPham,
              spct.trang_thai AS trangThai,
              dgg_info.giaTriGiamGia AS giaTriGiamGia,
              dgg_info.giaSauGiam AS giaSauGiam,
              dgg_info.tenDotGiamGia AS tenDotGiamGia
          FROM san_pham_chi_tiet spct
          LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
          LEFT JOIN mau_sac ms ON spct.mau_sac_id = ms.id
          LEFT JOIN kich_co kc ON spct.kich_co_id = kc.id
          LEFT JOIN (
              SELECT
                  ctdgg.san_pham_chi_tiet_id,
                  COALESCE(
                      ROUND(
                          (inner_spct.gia_ban - ctdgg.gia_ban_sau_giam)
                          * 100 / NULLIF(inner_spct.gia_ban, 0),
                          0
                      ),
                      dgg.gia_tri_giam_gia
                  ) AS giaTriGiamGia,
                  ctdgg.gia_ban_sau_giam AS giaSauGiam,
                  dgg.ten_dot_giam_gia AS tenDotGiamGia
              FROM chi_tiet_dot_giam_gia ctdgg
              INNER JOIN dot_giam_gia dgg ON ctdgg.dot_giam_gia_id = dgg.id
              INNER JOIN san_pham_chi_tiet inner_spct ON inner_spct.id = ctdgg.san_pham_chi_tiet_id
              WHERE dgg.trang_thai = 0
                AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
          ) dgg_info ON spct.id = dgg_info.san_pham_chi_tiet_id
          WHERE
              spct.san_pham_id = :#{#request.sanPhamId}
              AND (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR spct.mau_sac_id = :#{#request.mauSacId})
              AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR spct.kich_co_id = :#{#request.kichCoId})
              AND (:#{#request.trangThai} IS NULL OR spct.trang_thai = :#{#request.trangThai})
              AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
              AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
          ORDER BY CASE WHEN dgg_info.giaTriGiamGia IS NOT NULL THEN 1 ELSE 0 END DESC, spct.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM san_pham_chi_tiet spct
          WHERE
              spct.san_pham_id = :#{#request.sanPhamId}
              AND (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR spct.mau_sac_id = :#{#request.mauSacId})
              AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR spct.kich_co_id = :#{#request.kichCoId})
              AND (:#{#request.trangThai} IS NULL OR spct.trang_thai = :#{#request.trangThai})
              AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
              AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
          """,
      nativeQuery = true)
  Page<SanPhamChiTietResponse> getAllSanPhamChiTiet(
      SearchSanPhamChiTietRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              spct.id AS id,
              spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
              sp.id AS sanPhamId,
              sp.ma_san_pham AS maSanPham,
              sp.ten_san_pham AS tenSanPham,
              th.id AS thuongHieuId,
              th.ten_thuong_hieu AS tenThuongHieu,
              cl.id AS chatLieuId,
              cl.ten_chat_lieu AS tenChatLieu,
              ca.id AS coAoId,
              ca.ten_co_ao AS tenCoAo,
              ta.id AS tayAoId,
              ta.ten_tay_ao AS tenTayAo,
              xx.id AS xuatXuId,
              xx.ten_xuat_xu AS tenXuatXu,
              k.id AS khoaId,
              k.ten_khoa AS tenKhoa,
              kd.id AS kieuDangId,
              kd.ten_kieu_dang AS tenKieuDang,
              ht.id AS hoaTietId,
              ht.ten_hoa_tiet AS tenHoaTiet,
              ms.id AS mauSacId,
              ms.ten_mau_sac AS tenMauSac,
              kc.id AS kichCoId,
              kc.ten_kich_co AS tenKichCo,
              spct.gia_ban AS giaBan,
              spct.so_luong AS soLuong,
              sp.mo_ta AS moTa,
              (
                  SELECT ha.duong_dan_anh
                  FROM hinh_anh ha
                  WHERE ha.san_pham_chi_tiet_id = spct.id
                  ORDER BY ha.la_anh_chinh DESC, ha.ngay_tao ASC
                  LIMIT 1
              ) AS anhSanPham,
              spct.trang_thai AS trangThai
          FROM san_pham_chi_tiet spct
          LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
          LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
          LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
          LEFT JOIN co_ao ca ON sp.co_ao_id = ca.id
          LEFT JOIN ong_tay_ao ta ON sp.ong_tay_ao_id = ta.id
          LEFT JOIN xuat_xu xx ON sp.xuat_xu_id = xx.id
          LEFT JOIN khoa k ON sp.khoa_id = k.id
          LEFT JOIN kieu_dang kd ON sp.kieu_dang_id = kd.id
          LEFT JOIN hoa_tiet ht ON sp.hoa_tiet_id = ht.id
          LEFT JOIN mau_sac ms ON spct.mau_sac_id = ms.id
          LEFT JOIN kich_co kc ON spct.kich_co_id = kc.id
          WHERE spct.id = :id
          """,
      nativeQuery = true)
  Optional<SanPhamChiTietDetailResponse> getSanPhamChiTietDetail(String id);

  //  @Query(
  //      value =
  //          """
  //          SELECT
  //              ROW_NUMBER() OVER (ORDER BY spct.ngay_tao DESC) AS orderNumber,
  //              spct.id AS id,
  //              spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
  //              sp.id AS sanPhamId,
  //              sp.ma_san_pham AS maSanPham,
  //              sp.ten_san_pham AS tenSanPham,
  //              ms.id AS mauSacId,
  //              ms.ten_mau_sac AS tenMauSac,
  //              kc.id AS kichCoId,
  //              kc.ten_kich_co AS tenKichCo,
  //              spct.so_luong AS soLuong,
  //              spct.gia_ban AS giaBan,
  //              (
  //                  SELECT ha.duong_dan_anh
  //                  FROM hinh_anh ha
  //                  WHERE ha.san_pham_chi_tiet_id = spct.id
  //                  ORDER BY ha.la_anh_chinh DESC, ha.ngay_tao ASC
  //                  LIMIT 1
  //              ) AS anhSanPham,
  //              spct.trang_thai AS trangThai,
  //              dgg_info.giaTriGiamGia AS giaTriGiamGia,
  //              dgg_info.giaSauGiam AS giaSauGiam,
  //              dgg_info.tenDotGiamGia AS tenDotGiamGia
  //          FROM san_pham_chi_tiet spct
  //          LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
  //          LEFT JOIN mau_sac ms ON spct.mau_sac_id = ms.id
  //          LEFT JOIN kich_co kc ON spct.kich_co_id = kc.id
  //          LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
  //          LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
  //          LEFT JOIN (
  //              SELECT
  //                  ctdgg.san_pham_chi_tiet_id,
  //                  COALESCE(
  //                      ROUND(
  //                          (inner_spct.gia_ban - ctdgg.gia_ban_sau_giam)
  //                          * 100 / NULLIF(inner_spct.gia_ban, 0),
  //                          0
  //                      ),
  //                      dgg.gia_tri_giam_gia
  //                  ) AS giaTriGiamGia,
  //                  ctdgg.gia_ban_sau_giam AS giaSauGiam,
  //                  dgg.ten_dot_giam_gia AS tenDotGiamGia
  //              FROM chi_tiet_dot_giam_gia ctdgg
  //              INNER JOIN dot_giam_gia dgg ON ctdgg.dot_giam_gia_id = dgg.id
  //              INNER JOIN san_pham_chi_tiet inner_spct ON inner_spct.id =
  // ctdgg.san_pham_chi_tiet_id
  //              WHERE dgg.trang_thai = 0
  //                AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
  //                AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
  //          ) dgg_info ON spct.id = dgg_info.san_pham_chi_tiet_id
  //          WHERE
  //              (
  //                  :#{#request.keyword} IS NULL
  //                  OR :#{#request.keyword} = ''
  //                  OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%',
  // :#{#request.keyword}, '%'))
  //                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
  //              )
  //              AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR
  // spct.mau_sac_id = :#{#request.mauSacId})
  //              AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR
  // spct.kich_co_id = :#{#request.kichCoId})
  //              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR
  // sp.thuong_hieu_id = :#{#request.thuongHieuId})
  //              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR
  // sp.chat_lieu_id = :#{#request.chatLieuId})
  //              AND (:#{#request.trangThai} IS NULL OR spct.trang_thai = :#{#request.trangThai})
  //              AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
  //              AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
  //          ORDER BY spct.ngay_tao DESC
  //          """,
  //      countQuery =
  //          """
  //          SELECT COUNT(*)
  //          FROM san_pham_chi_tiet spct
  //          LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
  //          WHERE
  //              (
  //                  :#{#request.keyword} IS NULL
  //                  OR :#{#request.keyword} = ''
  //                  OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%',
  // :#{#request.keyword}, '%'))
  //                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
  //              )
  //              AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR
  // spct.mau_sac_id = :#{#request.mauSacId})
  //              AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR
  // spct.kich_co_id = :#{#request.kichCoId})
  //              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR
  // sp.thuong_hieu_id = :#{#request.thuongHieuId})
  //              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR
  // sp.chat_lieu_id = :#{#request.chatLieuId})
  //              AND (:#{#request.trangThai} IS NULL OR spct.trang_thai = :#{#request.trangThai})
  //              AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
  //              AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
  //          """,
  //      nativeQuery = true)
  //  Page<SanPhamChiTietResponse> getToanBoSanPhamChiTiet(SearchSanPhamChiTietRequest request,
  // Pageable pageable);

  @Query(
      value =
          """
                  SELECT
                      ROW_NUMBER() OVER (ORDER BY CASE WHEN AVG(dgg.gia_tri_giam_gia) IS NOT NULL THEN 1 ELSE 0 END DESC, spct.ngay_tao DESC) AS orderNumber,
                      spct.id AS id,
                      spct.ma_san_pham_chi_tiet AS maSanPhamChiTiet,
                      sp.id AS sanPhamId,
                      sp.ma_san_pham AS maSanPham,
                      sp.ten_san_pham AS tenSanPham,
                      ms.id AS mauSacId,
                      ms.ten_mau_sac AS tenMauSac,
                      kc.id AS kichCoId,
                      kc.ten_kich_co AS tenKichCo,
                      spct.so_luong AS soLuong,
                      spct.gia_ban AS giaBan,
                      (
                          SELECT ha.duong_dan_anh
                          FROM hinh_anh ha
                          WHERE ha.san_pham_chi_tiet_id = spct.id
                          ORDER BY ha.la_anh_chinh DESC, ha.ngay_tao ASC
                          LIMIT 1
                      ) AS anhSanPham,
                      spct.trang_thai AS trangThai,
                      AVG(dgg.gia_tri_giam_gia) AS giaTriGiamGia,
                      CASE
                         WHEN AVG(dgg.gia_tri_giam_gia) IS NOT NULL
                         THEN ROUND(spct.gia_ban * (1 - AVG(dgg.gia_tri_giam_gia) / 100), 0)
                         ELSE NULL
                      END AS giaSauGiam,
                      GROUP_CONCAT(DISTINCT dgg.ten_dot_giam_gia SEPARATOR ', ') AS tenDotGiamGia
                  FROM san_pham_chi_tiet spct
                  LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
                  LEFT JOIN mau_sac ms ON spct.mau_sac_id = ms.id
                  LEFT JOIN kich_co kc ON spct.kich_co_id = kc.id
                  LEFT JOIN thuong_hieu th ON sp.thuong_hieu_id = th.id
                  LEFT JOIN chat_lieu cl ON sp.chat_lieu_id = cl.id
                  LEFT JOIN chi_tiet_dot_giam_gia ctdgg ON ctdgg.san_pham_chi_tiet_id = spct.id
                  LEFT JOIN dot_giam_gia dgg ON dgg.id = ctdgg.dot_giam_gia_id
                                             AND dgg.trang_thai = 0
                                             AND dgg.trang_thai_dot_giam_gia = 'ONGOING'
                                             AND CURRENT_TIMESTAMP BETWEEN dgg.ngay_bat_dau AND dgg.ngay_ket_thuc
                  WHERE
                      (
                          :#{#request.keyword} IS NULL
                          OR :#{#request.keyword} = ''
                          OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                          OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                      )
                      AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR spct.mau_sac_id = :#{#request.mauSacId})
                      AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR spct.kich_co_id = :#{#request.kichCoId})
                      AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
                      AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
                      AND (:#{#request.trangThai} IS NULL OR spct.trang_thai = :#{#request.trangThai})
                      AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
                      AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
                  GROUP BY
                      spct.id,
                      spct.ma_san_pham_chi_tiet,
                      sp.id,
                      sp.ma_san_pham,
                      sp.ten_san_pham,
                      ms.id,
                      ms.ten_mau_sac,
                      kc.id,
                      kc.ten_kich_co,
                      spct.so_luong,
                      spct.gia_ban,
                      spct.trang_thai,
                      spct.ngay_tao
                  ORDER BY CASE WHEN AVG(dgg.gia_tri_giam_gia) IS NOT NULL THEN 1 ELSE 0 END DESC, spct.ngay_tao DESC
                  """,
      countQuery =
          """
                  SELECT COUNT(DISTINCT spct.id)
                  FROM san_pham_chi_tiet spct
                  LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
                  WHERE
                      (
                          :#{#request.keyword} IS NULL
                          OR :#{#request.keyword} = ''
                          OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                          OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                      )
                      AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR spct.mau_sac_id = :#{#request.mauSacId})
                      AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR spct.kich_co_id = :#{#request.kichCoId})
                      AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
                      AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
                      AND (:#{#request.trangThai} IS NULL OR spct.trang_thai = :#{#request.trangThai})
                      AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
                      AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
                  """,
      nativeQuery = true)
  Page<SanPhamChiTietResponse> getToanBoSanPhamChiTiet(
      SearchSanPhamChiTietRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT COUNT(*)
          FROM san_pham_chi_tiet spct
          WHERE
              spct.san_pham_id = :#{#request.sanPhamId}
              AND (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR spct.mau_sac_id = :#{#request.mauSacId})
              AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR spct.kich_co_id = :#{#request.kichCoId})
              AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
              AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
              AND spct.trang_thai = :trangThai
          """,
      nativeQuery = true)
  Long countBienTheByFiltersAndTrangThai(
      SearchSanPhamChiTietRequest request, @Param("trangThai") Integer trangThai);

  @Query(
      value =
          """
          SELECT COUNT(DISTINCT spct.id)
          FROM san_pham_chi_tiet spct
          LEFT JOIN san_pham sp ON spct.san_pham_id = sp.id
          WHERE
              (
                  :#{#request.keyword} IS NULL
                  OR :#{#request.keyword} = ''
                  OR LOWER(spct.ma_san_pham_chi_tiet) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
                  OR LOWER(sp.ten_san_pham) LIKE LOWER(CONCAT('%', :#{#request.keyword}, '%'))
              )
              AND (:#{#request.mauSacId} IS NULL OR :#{#request.mauSacId} = '' OR spct.mau_sac_id = :#{#request.mauSacId})
              AND (:#{#request.kichCoId} IS NULL OR :#{#request.kichCoId} = '' OR spct.kich_co_id = :#{#request.kichCoId})
              AND (:#{#request.thuongHieuId} IS NULL OR :#{#request.thuongHieuId} = '' OR sp.thuong_hieu_id = :#{#request.thuongHieuId})
              AND (:#{#request.chatLieuId} IS NULL OR :#{#request.chatLieuId} = '' OR sp.chat_lieu_id = :#{#request.chatLieuId})
              AND (:#{#request.giaMin} IS NULL OR spct.gia_ban >= :#{#request.giaMin})
              AND (:#{#request.giaMax} IS NULL OR spct.gia_ban <= :#{#request.giaMax})
              AND spct.trang_thai = :trangThai
          """,
      nativeQuery = true)
  Long countToanBoBienTheByFiltersAndTrangThai(
      SearchSanPhamChiTietRequest request, @Param("trangThai") Integer trangThai);

  @Query(
      value =
          "SELECT COALESCE(MAX(spct.gia_ban), 0) FROM san_pham_chi_tiet spct WHERE spct.san_pham_id = :sanPhamId",
      nativeQuery = true)
  BigDecimal getMaxGiaBanBySanPhamId(@Param("sanPhamId") String sanPhamId);

  @Query(
      value = "SELECT COALESCE(MAX(spct.gia_ban), 0) FROM san_pham_chi_tiet spct",
      nativeQuery = true)
  BigDecimal getMaxGiaBan();
}
