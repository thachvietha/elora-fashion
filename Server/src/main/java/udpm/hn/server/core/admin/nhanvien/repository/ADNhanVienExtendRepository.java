package udpm.hn.server.core.admin.nhanvien.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienExportExcelRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienRequest;
import udpm.hn.server.core.admin.nhanvien.dto.response.ADNhanVienResponse;
import udpm.hn.server.repository.NhanVienRepository;

public interface ADNhanVienExtendRepository extends NhanVienRepository {
  @Query(
      value =
          """
        SELECT
            ROW_NUMBER() OVER (ORDER BY nv.ngay_tao DESC) AS orderNumber,
            nv.id,
            nv.ma_nhan_vien,
            nv.ho_va_ten,
            nv.ngay_sinh,
            nv.gioi_tinh,
            nv.so_dien_thoai,
            nv.anh_nhan_vien,
            nv.email,
            nv.trang_thai,
            vt.ten_vai_tro,
            nv.cccd,
            nv.dia_chi
        FROM nhan_vien nv
        JOIN vai_tro vt ON nv.vai_tro_id = vt.id
        WHERE
            (:#{#request.hoVaTenSdtEmail} IS NULL
                OR nv.ho_va_ten LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                OR nv.so_dien_thoai LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                OR nv.email LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%'))

        AND (:#{#request.status} IS NULL
                OR nv.trang_thai = :#{#request.status})

        AND (:#{#request.gioiTinh} IS NULL
                OR nv.gioi_tinh = :#{#request.gioiTinh})

        AND (:#{#request.ngaySinh} IS NULL
                OR nv.ngay_sinh = :#{#request.ngaySinh})

        ORDER BY nv.ngay_tao DESC
        """,
      countQuery =
          """
        SELECT count(*)
        FROM nhan_vien nv
        JOIN vai_tro vt ON nv.vai_tro_id = vt.id
        WHERE
            (:#{#request.hoVaTenSdtEmail} IS NULL
                OR nv.ho_va_ten LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                OR nv.so_dien_thoai LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                OR nv.email LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%'))

        AND (:#{#request.status} IS NULL
                OR nv.trang_thai = :#{#request.status})

        AND (:#{#request.gioiTinh} IS NULL
                OR nv.gioi_tinh = :#{#request.gioiTinh})
         AND (:#{#request.ngaySinh} IS NULL
                OR nv.ngay_sinh = :#{#request.ngaySinh})
        """,
      nativeQuery = true)
  Page<ADNhanVienResponse> getAllNhanVien(
      Pageable pageable, @Param("request") ADSearchNhanVienRequest request);

  boolean existsByCccd(String cccd);

  boolean existsByCccdAndIdNot(String cccd, String id);

  boolean existsByEmailIgnoreCase(String email);

  boolean existsBySoDienThoai(String soDienThoai);

  boolean existsByEmailIgnoreCaseAndIdNot(String email, String id);

  boolean existsBySoDienThoaiAndIdNot(String soDienThoai, String id);

  @Query("""
SELECT COUNT(n)
FROM NhanVien n
WHERE n.maNhanVien LIKE CONCAT(:prefix, '%')
""")
  long countByPrefix(@Param("prefix") String prefix);

  @Query(
      value =
          """
                SELECT
                    ROW_NUMBER() OVER (ORDER BY nv.ngay_tao DESC) AS orderNumber,
                    nv.ma_nhan_vien,
                    nv.ho_va_ten,
                    nv.ngay_sinh,
                    nv.anh_nhan_vien,
                    nv.gioi_tinh,
                    nv.so_dien_thoai,
                    nv.email,
                    nv.trang_thai,
                    vt.ten_vai_tro,
                    nv.cccd,
                    nv.dia_chi
                FROM nhan_vien nv
                    JOIN vai_tro vt ON nv.vai_tro_id = vt.id
                    WHERE
                        (:#{#request.hoVaTenSdtEmail} IS NULL
                            OR nv.ho_va_ten LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                            OR nv.so_dien_thoai LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%')
                            OR nv.email LIKE CONCAT('%', :#{#request.hoVaTenSdtEmail}, '%'))

                    AND (:#{#request.status} IS NULL
                            OR nv.trang_thai = :#{#request.status})

                    AND (:#{#request.gioiTinh} IS NULL
                            OR nv.gioi_tinh = :#{#request.gioiTinh})

                        AND (:#{#request.ngaySinh} IS NULL
                OR nv.ngay_sinh = :#{#request.ngaySinh})

                    ORDER BY nv.ngay_tao DESC)
            """,
      nativeQuery = true)
  List<ADNhanVienResponse> searchForExport(
      @Param("request") ADSearchNhanVienExportExcelRequest request);
}
