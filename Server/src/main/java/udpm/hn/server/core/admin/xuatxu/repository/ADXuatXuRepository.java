package udpm.hn.server.core.admin.xuatxu.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.xuatxu.dto.request.SearchXuatXuRequest;
import udpm.hn.server.core.admin.xuatxu.dto.response.XuatXuResponse;
import udpm.hn.server.repository.XuatXuRepository;

@Repository
public interface ADXuatXuRepository extends XuatXuRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY xx.ngay_tao DESC) AS orderNumber,
              xx.id AS id,
              xx.ma_xuat_xu AS maXuatXu,
              xx.ten_xuat_xu AS tenXuatXu,
              xx.ngay_tao AS ngayTao,
              xx.nguoi_tao AS nguoiTao,
              xx.trang_thai AS trangThai
          FROM xuat_xu xx
          WHERE
              (
                  :#{#request.tenXuatXu} IS NULL
                  OR :#{#request.tenXuatXu} = ''
                  OR LOWER(xx.ten_xuat_xu) LIKE LOWER(CONCAT('%', :#{#request.tenXuatXu}, '%'))
              )
              AND (
                  :#{#request.trangThai} IS NULL
                  OR xx.trang_thai = :#{#request.trangThai}
              )
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(xx.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(xx.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY xx.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM xuat_xu xx
          WHERE
              (
                  :#{#request.tenXuatXu} IS NULL
                  OR :#{#request.tenXuatXu} = ''
                  OR LOWER(xx.ten_xuat_xu) LIKE LOWER(CONCAT('%', :#{#request.tenXuatXu}, '%'))
              )
              AND (
                  :#{#request.trangThai} IS NULL
                  OR xx.trang_thai = :#{#request.trangThai}
              )
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(xx.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(xx.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          """,
      nativeQuery = true)
  Page<XuatXuResponse> getAllXuatXu(SearchXuatXuRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY xx.ngay_tao DESC) AS orderNumber,
              xx.id AS id,
              xx.ma_xuat_xu AS maXuatXu,
              xx.ten_xuat_xu AS tenXuatXu,
              xx.ngay_tao AS ngayTao,
              xx.nguoi_tao AS nguoiTao,
              xx.trang_thai AS trangThai
          FROM xuat_xu xx
          WHERE
              (
                  :#{#request.tenXuatXu} IS NULL
                  OR :#{#request.tenXuatXu} = ''
                  OR LOWER(xx.ten_xuat_xu) LIKE LOWER(CONCAT('%', :#{#request.tenXuatXu}, '%'))
              )
              AND (
                  :#{#request.trangThai} IS NULL
                  OR xx.trang_thai = :#{#request.trangThai}
              )
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(xx.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(xx.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY xx.ngay_tao DESC
          """,
      nativeQuery = true)
  List<XuatXuResponse> getAllXuatXuForExport(SearchXuatXuRequest request);

  @Query(
      value =
          """
          SELECT
              1 AS orderNumber,
              xx.id AS id,
              xx.ma_xuat_xu AS maXuatXu,
              xx.ten_xuat_xu AS tenXuatXu,
              xx.ngay_tao AS ngayTao,
              xx.nguoi_tao AS nguoiTao,
              xx.trang_thai AS trangThai
          FROM xuat_xu xx
          WHERE xx.id = :id
          """,
      nativeQuery = true)
  Optional<XuatXuResponse> getDetailById(String id);

  boolean existsByTenXuatXuIgnoreCase(String tenXuatXu);

  boolean existsByTenXuatXuIgnoreCaseAndIdNot(String tenXuatXu, String id);

  boolean existsByMaXuatXu(String maXuatXu);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(xx.ma_xuat_xu, 3) AS UNSIGNED)), 0) + 1
          FROM xuat_xu xx
          WHERE xx.ma_xuat_xu REGEXP '^XX[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaXuatXuSequence();
}
