package udpm.hn.server.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.khachhang.dto.response.KhachHangSimpleResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADKhachHangPhieuResponse;
import udpm.hn.server.entity.KhachHang;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, String> {

  Optional<KhachHang> findByEmail(String email);

  @Query(
          """
            SELECT new udpm.hn.server.core.admin.phieugiamgia.dto.response.ADKhachHangPhieuResponse(
                kh.id,
                kh.maKhachHang,
                kh.hoVaTen,
                kh.soDienThoai,
                kh.email,
                CAST(kh.ngaySinh AS string),
                MAX(hd.ngayTao),
                COUNT(hd.id),
                SUM(hd.tongTienSauGiam)
            )
            FROM KhachHang kh
            LEFT JOIN HoaDon hd ON hd.khachHang.id = kh.id AND hd.trangThaiHoaDon = udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon.DA_HOAN_THANH
            WHERE
                kh.trangThai = udpm.hn.server.infrastructure.constant.EntityStatus.ACTIVE
                AND (:keyword IS NULL OR :keyword = ''
                 OR LOWER(kh.maKhachHang) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(kh.hoVaTen)     LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR kh.soDienThoai        LIKE CONCAT('%', :keyword, '%')
                 OR LOWER(kh.email)       LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            GROUP BY kh.id, kh.maKhachHang, kh.hoVaTen, kh.soDienThoai, kh.email, kh.ngaySinh, kh.ngayTao
            ORDER BY kh.ngayTao DESC
        """)
  Page<ADKhachHangPhieuResponse> searchKhachHangForPhieu(
          @Param("keyword") String keyword, Pageable pageable);

  Optional<KhachHang> findByProviderId(String providerId);


  @Query(value = "SELECT ma_khach_hang FROM khach_hang WHERE ma_khach_hang REGEXP '^KH[0-9]+$' ORDER BY CAST(SUBSTRING(ma_khach_hang, 3) AS UNSIGNED) DESC LIMIT 1", nativeQuery = true)
  String findLastMaKhachHang();

}