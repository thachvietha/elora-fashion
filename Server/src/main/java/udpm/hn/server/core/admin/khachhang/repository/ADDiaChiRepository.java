package udpm.hn.server.core.admin.khachhang.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.response.ADDiaChiKhachHangResponse;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.repository.DiaChiRepository;

public interface ADDiaChiRepository extends DiaChiRepository {
  @Query(
      value =
          """
            SELECT
                ROW_NUMBER() OVER (
                    ORDER BY dc.dia_chi_mac_dinh DESC, dc.ngay_tao DESC
                ) AS orderNumber,
                dc.id,
                dc.dia_chi_chi_tiet,
                dc.ma_tinh_thanh,
                dc.tinh_thanh,
                dc.ma_phuong_xa,
                dc.phuong_xa,
                dc.dia_chi_mac_dinh,
                dc.trang_thai
            FROM dia_chi dc
            WHERE dc.khach_hang_id IS NULL
            AND (
                :#{#request.keyWord} IS NULL
                OR dc.tinh_thanh LIKE CONCAT('%', :#{#request.keyWord}, '%')
                OR dc.phuong_xa LIKE CONCAT('%', :#{#request.keyWord}, '%')
                OR dc.dia_chi_chi_tiet LIKE CONCAT('%', :#{#request.keyWord}, '%')
            )
            AND (
                :#{#request.trangThai} IS NULL
                OR dc.trang_thai = :#{#request.trangThai}
            )
            ORDER BY dc.dia_chi_mac_dinh DESC, dc.ngay_tao DESC
            """,
      countQuery =
          """
                    SELECT COUNT(*)
                    FROM dia_chi dc
                    WHERE dc.khach_hang_id IS NULL
                    AND (
                        :#{#request.keyWord} IS NULL
                        OR dc.tinh_thanh LIKE CONCAT('%', :#{#request.keyWord}, '%')
                        OR dc.phuong_xa LIKE CONCAT('%', :#{#request.keyWord}, '%')
                        OR dc.dia_chi_chi_tiet LIKE CONCAT('%', :#{#request.keyWord}, '%')
                    )
                    AND (
                        :#{#request.trangThai} IS NULL
                        OR dc.trang_thai = :#{#request.trangThai}
                    )
                    """,
      nativeQuery = true)
  Page<ADDiaChiKhachHangResponse> getAllDiaChiKhachHang(
      Pageable pageable, ADSearchDiaChiKhachHangRequest request);

  @Modifying
  @Query(
      """
                UPDATE DiaChi dc
                SET dc.diaChiMacDinh = false
                WHERE dc.khachHang.id is null  or dc.khachHang.id=:id
                AND dc.diaChiMacDinh = true
            """)
  void resetDiaChiMacDinh(@Param("id") String id);

  boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanh(
      String diaChiChiTiet, String maPhuongXa, String maTinhThanh);

  boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndKhachHangIdAndIdNot(
      String diaChiChiTiet, String maPhuongXa, String maTinhThanh, String khachHangId, String id);

  boolean existsByDiaChiChiTietIgnoreCaseAndMaPhuongXaAndMaTinhThanhAndIdNot(
      String diaChiChiTiet, String maPhuongXa, String maTinhThanh, String id);

  List<DiaChi> findByKhachHang_Id(String id);

  @Query(
      value =
          """
            SELECT
                ROW_NUMBER() OVER (
                    ORDER BY dc.dia_chi_mac_dinh DESC, dc.ngay_tao DESC
                ) AS orderNumber,
                dc.id,
                dc.dia_chi_chi_tiet,
                dc.ma_tinh_thanh,
                dc.tinh_thanh,
                dc.ma_phuong_xa,
                dc.phuong_xa,
                dc.dia_chi_mac_dinh,
                dc.trang_thai
            FROM dia_chi dc
            WHERE dc.khach_hang_id = :id
            AND (
                :#{#request.keyWord} IS NULL
                OR dc.tinh_thanh LIKE CONCAT('%', :#{#request.keyWord}, '%')
                OR dc.phuong_xa LIKE CONCAT('%', :#{#request.keyWord}, '%')
                OR dc.dia_chi_chi_tiet LIKE CONCAT('%', :#{#request.keyWord}, '%')
            )
            AND (
                :#{#request.trangThai} IS NULL
                OR dc.trang_thai = :#{#request.trangThai}
            )
            ORDER BY dc.dia_chi_mac_dinh DESC, dc.ngay_tao DESC
            """,
      countQuery =
          """
                    SELECT COUNT(*)
                    FROM dia_chi dc
                    WHERE (dc.khach_hang_id IS NULL OR dc.khach_hang_id = :id)
                    AND (
                        :#{#request.keyWord} IS NULL
                        OR dc.tinh_thanh LIKE CONCAT('%', :#{#request.keyWord}, '%')
                        OR dc.phuong_xa LIKE CONCAT('%', :#{#request.keyWord}, '%')
                        OR dc.dia_chi_chi_tiet LIKE CONCAT('%', :#{#request.keyWord}, '%')
                    )
                    AND (
                        :#{#request.trangThai} IS NULL
                        OR dc.trang_thai = :#{#request.trangThai}
                    )
                    """,
      nativeQuery = true)
  Page<ADDiaChiKhachHangResponse> getAllDiaChiKhachHangCoId(
      Pageable pageable, ADSearchDiaChiKhachHangRequest request, @Param("id") String id);
}
