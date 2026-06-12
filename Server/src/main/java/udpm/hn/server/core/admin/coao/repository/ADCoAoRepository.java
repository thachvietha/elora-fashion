package udpm.hn.server.core.admin.coao.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.coao.dto.request.SearchCoAoRequest;
import udpm.hn.server.core.admin.coao.dto.response.CoAoResponse;
import udpm.hn.server.repository.CoAoRepository;

@Repository
public interface ADCoAoRepository extends CoAoRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY ca.ngay_tao DESC) AS orderNumber,
              ca.id AS id,
              ca.ma_co_ao AS maCoAo,
              ca.ten_co_ao AS tenCoAo,
              ca.ngay_tao AS ngayTao,
              ca.nguoi_tao AS nguoiTao,
              ca.trang_thai AS trangThai
          FROM co_ao ca
          WHERE
              (
                  :#{#request.tenCoAo} IS NULL
                  OR :#{#request.tenCoAo} = ''
                  OR LOWER(ca.ten_co_ao) LIKE LOWER(CONCAT('%', :#{#request.tenCoAo}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR ca.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(ca.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(ca.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY ca.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM co_ao ca
          WHERE
              (
                  :#{#request.tenCoAo} IS NULL
                  OR :#{#request.tenCoAo} = ''
                  OR LOWER(ca.ten_co_ao) LIKE LOWER(CONCAT('%', :#{#request.tenCoAo}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR ca.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(ca.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(ca.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          """,
      nativeQuery = true)
  Page<CoAoResponse> getAllCoAo(SearchCoAoRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              1 AS orderNumber,
              ca.id AS id,
              ca.ma_co_ao AS maCoAo,
              ca.ten_co_ao AS tenCoAo,
              ca.ngay_tao AS ngayTao,
              ca.nguoi_tao AS nguoiTao,
              ca.trang_thai AS trangThai
          FROM co_ao ca
          WHERE ca.id = :id
          """,
      nativeQuery = true)
  Optional<CoAoResponse> getDetailById(String id);

  boolean existsByTenCoAoIgnoreCase(String tenCoAo);

  boolean existsByTenCoAoIgnoreCaseAndIdNot(String tenCoAo, String id);

  boolean existsByMaCoAo(String maCoAo);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(ca.ma_co_ao, 4) AS UNSIGNED)), 0) + 1
          FROM co_ao ca
          WHERE ca.ma_co_ao REGEXP '^COA[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaCoAoSequence();
}
