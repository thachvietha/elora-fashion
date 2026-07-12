package udpm.hn.server.core.admin.kichco.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.kichco.dto.request.SearchKichCoRequest;
import udpm.hn.server.core.admin.kichco.dto.response.KichCoResponse;
import udpm.hn.server.repository.KichCoRepository;

@Repository
public interface ADKichCoRepository extends KichCoRepository {

  @Query(
      value =
          """
      SELECT ROW_NUMBER() OVER (ORDER BY kc.ngay_tao DESC) AS orderNumber, kc.id AS id,
             kc.ma_kich_co AS maKichCo, kc.ten_kich_co AS tenKichCo,
             kc.ngay_tao AS ngayTao, kc.nguoi_tao AS nguoiTao, kc.trang_thai AS trangThai
      FROM kich_co kc
      WHERE (:#{#request.tenKichCo} IS NULL OR :#{#request.tenKichCo} = ''
             OR LOWER(kc.ten_kich_co) LIKE LOWER(CONCAT('%', :#{#request.tenKichCo}, '%')))
        AND (:#{#request.trangThai} IS NULL OR kc.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(kc.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(kc.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      ORDER BY kc.ngay_tao DESC
      """,
      countQuery =
          """
      SELECT COUNT(*) FROM kich_co kc
      WHERE (:#{#request.tenKichCo} IS NULL OR :#{#request.tenKichCo} = ''
             OR LOWER(kc.ten_kich_co) LIKE LOWER(CONCAT('%', :#{#request.tenKichCo}, '%')))
        AND (:#{#request.trangThai} IS NULL OR kc.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(kc.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(kc.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      """,
      nativeQuery = true)
  Page<KichCoResponse> getAllKichCo(SearchKichCoRequest request, Pageable pageable);

  @Query(
      value =
          """
      SELECT ROW_NUMBER() OVER (ORDER BY kc.ngay_tao DESC) AS orderNumber, kc.id AS id,
             kc.ma_kich_co AS maKichCo, kc.ten_kich_co AS tenKichCo,
             kc.ngay_tao AS ngayTao, kc.nguoi_tao AS nguoiTao, kc.trang_thai AS trangThai
      FROM kich_co kc
      WHERE (:#{#request.tenKichCo} IS NULL OR :#{#request.tenKichCo} = ''
             OR LOWER(kc.ten_kich_co) LIKE LOWER(CONCAT('%', :#{#request.tenKichCo}, '%')))
        AND (:#{#request.trangThai} IS NULL OR kc.trang_thai = :#{#request.trangThai})
        AND (:#{#request.ngayTaoTu} IS NULL OR :#{#request.ngayTaoTu} = ''
             OR FROM_UNIXTIME(kc.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu})
        AND (:#{#request.ngayTaoDen} IS NULL OR :#{#request.ngayTaoDen} = ''
             OR FROM_UNIXTIME(kc.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen})
      ORDER BY kc.ngay_tao DESC
      """,
      nativeQuery = true)
  List<KichCoResponse> getAllKichCoForExport(SearchKichCoRequest request);

  @Query(
      value =
          """
      SELECT 1 AS orderNumber, kc.id AS id, kc.ma_kich_co AS maKichCo,
             kc.ten_kich_co AS tenKichCo, kc.ngay_tao AS ngayTao,
             kc.nguoi_tao AS nguoiTao, kc.trang_thai AS trangThai
      FROM kich_co kc WHERE kc.id = :id
      """,
      nativeQuery = true)
  Optional<KichCoResponse> getDetailById(String id);

  boolean existsByTenKichCoIgnoreCase(String tenKichCo);

  boolean existsByTenKichCoIgnoreCaseAndIdNot(String tenKichCo, String id);

  boolean existsByMaKichCo(String maKichCo);

  @Query(
      value =
          """
      SELECT COALESCE(MAX(CAST(SUBSTRING(kc.ma_kich_co, 3) AS UNSIGNED)), 0) + 1
      FROM kich_co kc WHERE kc.ma_kich_co REGEXP '^KC[0-9]+$'
      """,
      nativeQuery = true)
  Integer getNextMaKichCoSequence();
}
