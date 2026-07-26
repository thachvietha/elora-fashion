package udpm.hn.server.core.customer.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangResponse;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangSanPhamResponse;
import udpm.hn.server.repository.HoaDonRepository;

public interface CustomerHoaDonRepository extends HoaDonRepository {

  @Query(
      value =
          """
            SELECT
                hd.id AS id,
                hd.ma_hoa_don AS maHoaDon,
                hd.ho_va_ten_khach_hang AS hoVaTen,
                hd.so_dien_thoai_khach_hang AS soDienThoai,
                hd.tong_tien_sau_giam AS tongTienSauGiam,
                hd.phi_van_chuyen AS phiVanChuyen,
                hd.trang_thai_hoa_don AS trangThaiHoaDon,
                hd.ngay_tao AS ngayTao,
                COUNT(hdct.id) AS soLuongSanPham
            FROM hoa_don hd
            LEFT JOIN hoa_don_chi_tiet hdct ON hdct.hoa_don_id = hd.id
            WHERE hd.trang_thai = 0
              AND hd.loai_hoa_don = 'TRUC_TUYEN'
              AND (
                (:khachHangId IS NOT NULL AND :khachHangId != '' AND hd.khach_hang_id = :khachHangId)
                OR hd.email_khach_hang = :email
              )
              AND (:maHoaDon IS NULL OR :maHoaDon = '' OR hd.ma_hoa_don LIKE CONCAT('%', :maHoaDon, '%'))
              AND (:trangThai IS NULL OR :trangThai = '' OR hd.trang_thai_hoa_don = :trangThai)
            GROUP BY hd.id
            ORDER BY hd.ngay_tao DESC
            """,
      countQuery =
          """
            SELECT COUNT(DISTINCT hd.id)
            FROM hoa_don hd
            WHERE hd.trang_thai = 0
              AND hd.loai_hoa_don = 'TRUC_TUYEN'
              AND (
                (:khachHangId IS NOT NULL AND :khachHangId != '' AND hd.khach_hang_id = :khachHangId)
                OR hd.email_khach_hang = :email
              )
              AND (:maHoaDon IS NULL OR :maHoaDon = '' OR hd.ma_hoa_don LIKE CONCAT('%', :maHoaDon, '%'))
              AND (:trangThai IS NULL OR :trangThai = '' OR hd.trang_thai_hoa_don = :trangThai)
            """,
      nativeQuery = true)
  Page<CustomerDonHangResponse> getDonHangByEmail(
      Pageable pageable,
      @Param("email") String email,
      @Param("khachHangId") String khachHangId,
      @Param("maHoaDon") String maHoaDon,
      @Param("trangThai") String trangThai);

  @Query(
      value =
          """
            SELECT
                hd.trang_thai_hoa_don AS trangThai,
                COUNT(hd.id) AS soLuong
            FROM hoa_don hd
            WHERE hd.trang_thai = 0
              AND hd.loai_hoa_don = 'TRUC_TUYEN'
              AND (
                (:khachHangId IS NOT NULL AND :khachHangId != '' AND hd.khach_hang_id = :khachHangId)
                OR hd.email_khach_hang = :email
              )
            GROUP BY hd.trang_thai_hoa_don
            """,
      nativeQuery = true)
  List<Object[]> countByTrangThai(
      @Param("email") String email, @Param("khachHangId") String khachHangId);

  @Query(
      value =
          """
            SELECT
                hd.id AS id,
                hd.ma_hoa_don AS maHoaDon,
                hd.ho_va_ten_khach_hang AS hoVaTen,
                hd.so_dien_thoai_khach_hang AS soDienThoai,
                hd.tong_tien_sau_giam AS tongTienSauGiam,
                hd.phi_van_chuyen AS phiVanChuyen,
                hd.trang_thai_hoa_don AS trangThaiHoaDon,
                hd.ngay_tao AS ngayTao,
                COUNT(hdct.id) AS soLuongSanPham
            FROM hoa_don hd
            LEFT JOIN hoa_don_chi_tiet hdct ON hdct.hoa_don_id = hd.id
            WHERE hd.trang_thai = 0
              AND hd.loai_hoa_don = 'TRUC_TUYEN'
              AND hd.khach_hang_id IS NULL
              AND (
                hd.so_dien_thoai_khach_hang = :searchTerm
                OR hd.ma_hoa_don LIKE CONCAT('%', :searchTerm, '%')
              )
            GROUP BY hd.id
            ORDER BY hd.ngay_tao DESC
            """,
      countQuery =
          """
            SELECT COUNT(DISTINCT hd.id)
            FROM hoa_don hd
            WHERE hd.trang_thai = 0
              AND hd.loai_hoa_don = 'TRUC_TUYEN'
              AND hd.khach_hang_id IS NULL
              AND (
                hd.so_dien_thoai_khach_hang = :searchTerm
                OR hd.ma_hoa_don LIKE CONCAT('%', :searchTerm, '%')
              )
            """,
      nativeQuery = true)
  Page<CustomerDonHangResponse> timKiemDonHangPublic(
      Pageable pageable,
      @Param("searchTerm") String searchTerm);

  @Query(
      value =
          """
            SELECT
                hdct.id AS hoaDonChiTietId,
                spct.id AS sanPhamChiTietId,
                sp.ten_san_pham AS tenSanPham,
                ms.ten_mau_sac AS tenMauSac,
                kc.ten_kich_co AS tenKichCo,
                hdct.so_luong AS soLuong,
                spct.so_luong AS soLuongTonKho,
                hdct.don_gia AS donGia,
                hdct.thanh_tien AS thanhTien,
                (SELECT ha.duong_dan_anh FROM hinh_anh ha
                 WHERE ha.san_pham_chi_tiet_id = spct.id AND ha.la_anh_chinh = 1 LIMIT 1) AS anhSanPham,
                sp.id AS sanPhamId
            FROM hoa_don_chi_tiet hdct
            JOIN san_pham_chi_tiet spct ON spct.id = hdct.san_pham_chi_tiet_id
            JOIN san_pham sp ON sp.id = spct.san_pham_id
            JOIN mau_sac ms ON ms.id = spct.mau_sac_id
            JOIN kich_co kc ON kc.id = spct.kich_co_id
            WHERE hdct.hoa_don_id = :hoaDonId
            """,
      nativeQuery = true)
  List<CustomerDonHangSanPhamResponse> getSanPhamByHoaDonId(@Param("hoaDonId") String hoaDonId);

  @Query(
      value =
          """
            SELECT hd.* FROM hoa_don hd
            WHERE hd.trang_thai = 0
              AND hd.loai_hoa_don = 'TRUC_TUYEN'
              AND hd.trang_thai_hoa_don = 'TAO_MOI'
              AND (hd.khach_hang_id = :khachHangId OR hd.email_khach_hang = :email)
            ORDER BY hd.ngay_tao DESC
            LIMIT 1
            """,
      nativeQuery = true)
  HoaDon findPendingCheckout(
      @Param("email") String email, @Param("khachHangId") String khachHangId);
}
