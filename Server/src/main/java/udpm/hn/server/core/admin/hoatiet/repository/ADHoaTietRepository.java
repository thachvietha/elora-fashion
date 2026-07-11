package udpm.hn.server.core.admin.hoatiet.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.hoatiet.dto.request.SearchHoaTietRequest;
import udpm.hn.server.core.admin.hoatiet.dto.response.HoaTietResponse;
import udpm.hn.server.repository.HoaTietRepository;

@Repository
public interface ADHoaTietRepository extends HoaTietRepository {

  @Query(
      value =
          """
      SELECT ROW_NUMBER() OVER (ORDER BY ht.ngay_tao DESC) AS orderNumber, ht.id AS id,
             ht.ma_hoa_tiet AS maHoaTiet, ht.ten_hoa_tiet AS tenHoaTiet,
             ht.ngay_tao AS ngayTao, ht.nguoi_tao AS nguoiTao, ht.trang_thai AS trangThai
      FROM hoa_tiet ht
      WHERE (:#{#request.tenHoaTiet} IS NULL OR :#{#request.tenHoaTiet} = ''
             OR LOWER(ht.ten_hoa_tiet) LIKE LOWER(CONCAT('%', :#{#request.tenHoaTiet}, '%')))
        AND (:#{#request.trangThai} IS NULL OR ht.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(ht.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(ht.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      ORDER BY ht.ngay_tao DESC
      """,
      countQuery =
          """
      SELECT COUNT(*) FROM hoa_tiet ht
      WHERE (:#{#request.tenHoaTiet} IS NULL OR :#{#request.tenHoaTiet} = ''
             OR LOWER(ht.ten_hoa_tiet) LIKE LOWER(CONCAT('%', :#{#request.tenHoaTiet}, '%')))
        AND (:#{#request.trangThai} IS NULL OR ht.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(ht.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(ht.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      """,
      nativeQuery = true)
  Page<HoaTietResponse> getAllHoaTiet(SearchHoaTietRequest request, Pageable pageable);

  @Query(
      value =
          """
      SELECT ROW_NUMBER() OVER (ORDER BY ht.ngay_tao DESC) AS orderNumber, ht.id AS id,
             ht.ma_hoa_tiet AS maHoaTiet, ht.ten_hoa_tiet AS tenHoaTiet,
             ht.ngay_tao AS ngayTao, ht.nguoi_tao AS nguoiTao, ht.trang_thai AS trangThai
      FROM hoa_tiet ht
      WHERE (:#{#request.tenHoaTiet} IS NULL OR :#{#request.tenHoaTiet} = ''
             OR LOWER(ht.ten_hoa_tiet) LIKE LOWER(CONCAT('%', :#{#request.tenHoaTiet}, '%')))
        AND (:#{#request.trangThai} IS NULL OR ht.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(ht.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(ht.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      ORDER BY ht.ngay_tao DESC
      """,
      nativeQuery = true)
  List<HoaTietResponse> getAllHoaTietForExport(SearchHoaTietRequest request);

  @Query(
      value =
          """
      SELECT 1 AS orderNumber, ht.id AS id, ht.ma_hoa_tiet AS maHoaTiet,
             ht.ten_hoa_tiet AS tenHoaTiet, ht.ngay_tao AS ngayTao,
             ht.nguoi_tao AS nguoiTao, ht.trang_thai AS trangThai
      FROM hoa_tiet ht WHERE ht.id = :id
      """,
      nativeQuery = true)
  Optional<HoaTietResponse> getDetailById(String id);

  boolean existsByTenHoaTietIgnoreCase(String tenHoaTiet);

  boolean existsByTenHoaTietIgnoreCaseAndIdNot(String tenHoaTiet, String id);

  boolean existsByMaHoaTiet(String maHoaTiet);

  @Query(
      value =
          """
      SELECT COALESCE(MAX(CAST(SUBSTRING(ht.ma_hoa_tiet, 3) AS UNSIGNED)), 0) + 1
      FROM hoa_tiet ht WHERE ht.ma_hoa_tiet REGEXP '^HT[0-9]+$'
      """,
      nativeQuery = true)
  Integer getNextMaHoaTietSequence();
}
