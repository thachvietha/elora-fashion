package udpm.hn.server.core.admin.khoa.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.khoa.dto.request.SearchKhoaRequest;
import udpm.hn.server.core.admin.khoa.dto.response.KhoaResponse;
import udpm.hn.server.repository.KhoaRepository;

@Repository
public interface ADKhoaRepository extends KhoaRepository {

  @Query(
      value =
          """
      SELECT ROW_NUMBER() OVER (ORDER BY k.ngay_tao DESC) AS orderNumber, k.id AS id,
             k.ma_khoa AS maKhoa, k.ten_khoa AS tenKhoa,
             k.ngay_tao AS ngayTao, k.nguoi_tao AS nguoiTao, k.trang_thai AS trangThai
      FROM khoa k
      WHERE (:#{#request.tenKhoa} IS NULL OR :#{#request.tenKhoa} = ''
             OR LOWER(k.ten_khoa) LIKE LOWER(CONCAT('%', :#{#request.tenKhoa}, '%')))
        AND (:#{#request.trangThai} IS NULL OR k.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(k.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(k.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      ORDER BY k.ngay_tao DESC
      """,
      countQuery =
          """
      SELECT COUNT(*) FROM khoa k
      WHERE (:#{#request.tenKhoa} IS NULL OR :#{#request.tenKhoa} = ''
             OR LOWER(k.ten_khoa) LIKE LOWER(CONCAT('%', :#{#request.tenKhoa}, '%')))
        AND (:#{#request.trangThai} IS NULL OR k.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(k.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(k.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      """,
      nativeQuery = true)
  Page<KhoaResponse> getAllKhoa(SearchKhoaRequest request, Pageable pageable);

  @Query(
      value =
          """
      SELECT ROW_NUMBER() OVER (ORDER BY k.ngay_tao DESC) AS orderNumber, k.id AS id,
             k.ma_khoa AS maKhoa, k.ten_khoa AS tenKhoa,
             k.ngay_tao AS ngayTao, k.nguoi_tao AS nguoiTao, k.trang_thai AS trangThai
      FROM khoa k
      WHERE (:#{#request.tenKhoa} IS NULL OR :#{#request.tenKhoa} = ''
             OR LOWER(k.ten_khoa) LIKE LOWER(CONCAT('%', :#{#request.tenKhoa}, '%')))
        AND (:#{#request.trangThai} IS NULL OR k.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(k.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(k.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      ORDER BY k.ngay_tao DESC
      """,
      nativeQuery = true)
  List<KhoaResponse> getAllKhoaForExport(SearchKhoaRequest request);

  @Query(
      value =
          """
      SELECT 1 AS orderNumber, k.id AS id, k.ma_khoa AS maKhoa,
             k.ten_khoa AS tenKhoa, k.ngay_tao AS ngayTao,
             k.nguoi_tao AS nguoiTao, k.trang_thai AS trangThai
      FROM khoa k WHERE k.id = :id
      """,
      nativeQuery = true)
  Optional<KhoaResponse> getDetailById(String id);

  boolean existsByTenKhoaIgnoreCase(String tenKhoa);

  boolean existsByTenKhoaIgnoreCaseAndIdNot(String tenKhoa, String id);

  boolean existsByMaKhoa(String maKhoa);

  @Query(
      value =
          """
      SELECT COALESCE(MAX(CAST(SUBSTRING(k.ma_khoa, 3) AS UNSIGNED)), 0) + 1
      FROM khoa k WHERE k.ma_khoa REGEXP '^KH[0-9]+$'
      """,
      nativeQuery = true)
  Integer getNextMaKhoaSequence();
}
