package udpm.hn.server.core.admin.khachhang.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangExportExcelRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchLichSuKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.response.ADKhachHangResponse;
import udpm.hn.server.core.admin.khachhang.dto.response.ADLichSuKhachHangResponse;
import udpm.hn.server.repository.KhachHangRepository;

public interface ADKhachHangRepository extends KhachHangRepository {

  @Query(
          value =
                  """
                          SELECT
                              ROW_NUMBER() OVER (ORDER BY kh.ngay_tao DESC) AS orderNumber,
                              kh.id,
                              kh.ma_khach_hang,
                              kh.ho_va_ten,
                              kh.ngay_sinh,
                              kh.gioi_tinh,
                              kh.so_dien_thoai,
                              kh.anh_khach_hang,
                              kh.email,
                              kh.trang_thai,
                              dc.id AS diaChiId,
                              dc.dia_chi_chi_tiet,
                              dc.ma_tinh_thanh,
                              dc.tinh_thanh,
                              dc.ma_phuong_xa,
                              dc.phuong_xa,
                              dc.dia_chi_mac_dinh
                          FROM khach_hang kh
                          LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id AND dc.dia_chi_mac_dinh = true
                          WHERE 1=1
        
                          AND (
                              :#{#request.hoVaTenSdtEmail} IS NULL
                              OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                              OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                              OR kh.email LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                          )
        
                          AND (
                              :#{#request.gioiTinh} IS NULL
                              OR kh.gioi_tinh = :#{#request.gioiTinh}
                          )
        
                          AND (
                              :#{#request.status} IS NULL
                              OR kh.trang_thai = :#{#request.status}
                          )
        
                          AND (
                              (:#{#request.ngaySinh} IS NULL OR kh.ngay_sinh = :#{#request.ngaySinh})
                          )
        
                          ORDER BY kh.ngay_tao DESC
                                  """,
          countQuery =
                  """
        SELECT count(*)
        FROM khach_hang kh
        LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id AND dc.dia_chi_mac_dinh = true
        WHERE 1=1
        
        AND (
            :#{#request.hoVaTenSdtEmail} IS NULL
            OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
            OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
            OR kh.email LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
        )
        
        AND (
            :#{#request.gioiTinh} IS NULL
            OR kh.gioi_tinh = :#{#request.gioiTinh}
        )
        
        AND (
            :#{#request.status} IS NULL
            OR kh.trang_thai = :#{#request.status}
        )
        
        AND (
            (:#{#request.ngaySinh} IS NULL OR kh.ngay_sinh = :#{#request.ngaySinh})
        )
        
        ORDER BY kh.ngay_tao DESC
                """,
          nativeQuery = true)
  Page<ADKhachHangResponse> getAllKhachHang(Pageable pageable, ADSearchKhachHangRequest request);

  boolean existsKhachHangByEmailIgnoreCase(String email);

  boolean existsKhachHangBySoDienThoai(String sdt);

  boolean existsKhachHangByEmailIgnoreCaseAndIdNot(String email, String id);

  boolean existsKhachHangBySoDienThoaiAndIdNot(String soDienThoai, String id);

  @Query(
          value =
                  "SELECT "
                          + "    ROW_NUMBER() OVER (ORDER BY hd.thoi_gian_hoan_thanh DESC) AS orderNumber, "
                          + "    hd.ma_hoa_don, "
                          + "    hd.id, "
                          + "    hd.loai_hoa_don, "
                          + "    hd.tong_tien_truoc_giam, "
                          + "    hd.tong_tien_giam_gia, "
                          + "    hd.tong_tien_sau_giam, "
                          + "    hd.trang_thai_hoa_don, "
                          + "    hd.thoi_gian_hoan_thanh AS ngayXuatHoaDon "
                          + "FROM hoa_don hd "
                          + "JOIN khach_hang kh ON kh.id = hd.khach_hang_id "
                          + "WHERE hd.khach_hang_id = :id "
                          + "    AND (:#{#request.loaiHoaDon} IS NULL "
                          + "         OR hd.loai_hoa_don = :#{#request.loaiHoaDon}) "
                          + "    AND (:#{#request.trangThaiHoaDon} IS NULL "
                          + "         OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon}) "
                          + "    AND (:#{#request.ngayXuatFrom} IS NULL "
                          + "         OR hd.thoi_gian_hoan_thanh >= :#{#request.ngayXuatFrom}) "
                          + "    AND (:#{#request.ngayXuatTo} IS NULL "
                          + "         OR hd.thoi_gian_hoan_thanh <= :#{#request.ngayXuatTo}) "
                          + "    AND (:#{#request.tongCong} IS NULL "
                          + "         OR hd.tong_tien_sau_giam <= :#{#request.tongCong}) "
                          + "ORDER BY hd.thoi_gian_hoan_thanh DESC",
          countQuery =
                  "SELECT COUNT(*) "
                          + "FROM hoa_don hd "
                          + "JOIN khach_hang kh ON kh.id = hd.khach_hang_id "
                          + "WHERE hd.khach_hang_id = :id "
                          + "    AND (:#{#request.loaiHoaDon} IS NULL "
                          + "         OR hd.loai_hoa_don = :#{#request.loaiHoaDon}) "
                          + "    AND (:#{#request.trangThaiHoaDon} IS NULL "
                          + "         OR hd.trang_thai_hoa_don = :#{#request.trangThaiHoaDon}) "
                          + "    AND (:#{#request.ngayXuatFrom} IS NULL "
                          + "         OR hd.thoi_gian_hoan_thanh >= :#{#request.ngayXuatFrom}) "
                          + "    AND (:#{#request.ngayXuatTo} IS NULL "
                          + "         OR hd.thoi_gian_hoan_thanh <= :#{#request.ngayXuatTo}) "
                          + "    AND (:#{#request.tongCong} IS NULL "
                          + "         OR hd.tong_tien_sau_giam <= :#{#request.tongCong})",
          nativeQuery = true)
  Page<ADLichSuKhachHangResponse> getAllLichSuKhachHang(
          Pageable pageable, ADSearchLichSuKhachHangRequest request, @Param("id") String id);

  @Query(
          value =
                  "SELECT "
                          + "ROW_NUMBER() OVER (ORDER BY kh.ngay_tao DESC) AS orderNumber, "
                          + "kh.id, "
                          + "kh.ma_khach_hang, "
                          + "kh.ho_va_ten, "
                          + "kh.ngay_sinh, "
                          + "kh.gioi_tinh, "
                          + "kh.so_dien_thoai, "
                          + "kh.anh_khach_hang, "
                          + "kh.email, "
                          + "kh.trang_thai, "
                          + "dc.id AS diaChiId, "
                          + "dc.dia_chi_chi_tiet, "
                          + "dc.ma_tinh_thanh, "
                          + "dc.tinh_thanh, "
                          + "dc.ma_phuong_xa, "
                          + "dc.phuong_xa, "
                          + "dc.dia_chi_mac_dinh "
                          + "FROM khach_hang kh "
                          + "LEFT JOIN dia_chi dc ON dc.khach_hang_id = kh.id AND dc.dia_chi_mac_dinh = true "
                          + "WHERE 1=1 "
                          + "AND ( "
                          + "(:#{#request.hoVaTenSdtEmail} IS NULL OR :#{#request.hoVaTenSdtEmail} = '') "
                          + "OR kh.ho_va_ten LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%') "
                          + "OR kh.so_dien_thoai LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%') "
                          + "OR kh.email LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%') "
                          + ") "
                          + "AND ( "
                          + "(:#{#request.gioiTinh} IS NULL OR :#{#request.gioiTinh} = '') "
                          + "OR kh.gioi_tinh = :#{#request.gioiTinh} "
                          + ") "
                          + "AND ( "
                          + "(:#{#request.status} IS NULL OR :#{#request.status} = '') "
                          + "OR kh.trang_thai = :#{#request.status} "
                          + ") "
                          + "AND ( "
                          + "(:#{#request.ngaySinh} IS NULL OR :#{#request.ngaySinh} = '' OR (kh.ngay_sinh) = :#{#request.ngaySinh}) "
                          + ") "
                          + "ORDER BY kh.ngay_tao DESC",
          nativeQuery = true)
  List<ADKhachHangResponse> searchForExport(
          @Param("request") ADSearchKhachHangExportExcelRequest request);

}