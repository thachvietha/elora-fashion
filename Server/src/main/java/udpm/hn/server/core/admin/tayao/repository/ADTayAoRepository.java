package udpm.hn.server.core.admin.tayao.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.tayao.dto.request.SearchTayAoRequest;
import udpm.hn.server.core.admin.tayao.dto.response.TayAoResponse;
import udpm.hn.server.repository.OngTayAoRepository;

@Repository
public interface ADTayAoRepository extends OngTayAoRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY ta.ngay_tao DESC) AS orderNumber,
              ta.id AS id,
              ta.ma_tay_ao AS maTayAo,
              ta.ten_tay_ao AS tenTayAo,
              ta.ngay_tao AS ngayTao,
              ta.nguoi_tao AS nguoiTao,
              ta.trang_thai AS trangThai
          FROM ong_tay_ao ta
          WHERE
              (
                  :#{#request.tenTayAo} IS NULL
                  OR :#{#request.tenTayAo} = ''
                  OR LOWER(ta.ten_tay_ao) LIKE LOWER(CONCAT('%', :#{#request.tenTayAo}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR ta.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(ta.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(ta.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY ta.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM ong_tay_ao ta
          WHERE
              (
                  :#{#request.tenTayAo} IS NULL
                  OR :#{#request.tenTayAo} = ''
                  OR LOWER(ta.ten_tay_ao) LIKE LOWER(CONCAT('%', :#{#request.tenTayAo}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR ta.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(ta.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(ta.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          """,
      nativeQuery = true)
  Page<TayAoResponse> getAllTayAo(SearchTayAoRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              1 AS orderNumber,
              ta.id AS id,
              ta.ma_tay_ao AS maTayAo,
              ta.ten_tay_ao AS tenTayAo,
              ta.ngay_tao AS ngayTao,
              ta.nguoi_tao AS nguoiTao,
              ta.trang_thai AS trangThai
          FROM ong_tay_ao ta
          WHERE ta.id = :id
          """,
      nativeQuery = true)
  Optional<TayAoResponse> getDetailById(String id);

  boolean existsByTenTayAoIgnoreCase(String tenTayAo);

  boolean existsByTenTayAoIgnoreCaseAndIdNot(String tenTayAo, String id);

  boolean existsByMaTayAo(String maTayAo);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(ta.ma_tay_ao, 3) AS UNSIGNED)), 0) + 1
          FROM ong_tay_ao ta
          WHERE ta.ma_tay_ao REGEXP '^TA[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaTayAoSequence();
}
