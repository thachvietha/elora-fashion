package udpm.hn.server.core.admin.thuonghieu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.thuonghieu.dto.request.SearchThuongHieuRequest;
import udpm.hn.server.core.admin.thuonghieu.dto.response.ThuongHieuResponse;
import udpm.hn.server.repository.ThuongHieuRepository;

@Repository
public interface ADThuongHieuRepository extends ThuongHieuRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY th.ngay_tao DESC) AS orderNumber,
              th.id AS id,
              th.ma_thuong_hieu AS maThuongHieu,
              th.ten_thuong_hieu AS tenThuongHieu,
              th.ngay_tao AS ngayTao,
              th.nguoi_tao AS nguoiTao,
              th.trang_thai AS trangThai
          FROM thuong_hieu th
          WHERE
              (
                  :#{#request.tenThuongHieu} IS NULL
                  OR :#{#request.tenThuongHieu} = ''
                  OR LOWER(th.ten_thuong_hieu) LIKE LOWER(CONCAT('%', :#{#request.tenThuongHieu}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR th.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(th.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(th.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY th.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM thuong_hieu th
          WHERE
              (
                  :#{#request.tenThuongHieu} IS NULL
                  OR :#{#request.tenThuongHieu} = ''
                  OR LOWER(th.ten_thuong_hieu) LIKE LOWER(CONCAT('%', :#{#request.tenThuongHieu}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR th.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(th.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(th.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          """,
      nativeQuery = true)
  Page<ThuongHieuResponse> getAllThuongHieu(SearchThuongHieuRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY th.ngay_tao DESC) AS orderNumber,
              th.id AS id,
              th.ma_thuong_hieu AS maThuongHieu,
              th.ten_thuong_hieu AS tenThuongHieu,
              th.ngay_tao AS ngayTao,
              th.nguoi_tao AS nguoiTao,
              th.trang_thai AS trangThai
          FROM thuong_hieu th
          WHERE
              (
                  :#{#request.tenThuongHieu} IS NULL
                  OR :#{#request.tenThuongHieu} = ''
                  OR LOWER(th.ten_thuong_hieu) LIKE LOWER(CONCAT('%', :#{#request.tenThuongHieu}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR th.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(th.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(th.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY th.ngay_tao DESC
          """,
      nativeQuery = true)
  List<ThuongHieuResponse> getAllThuongHieuForExport(SearchThuongHieuRequest request);

  @Query(
      value =
          """
          SELECT
              1 AS orderNumber,
              th.id AS id,
              th.ma_thuong_hieu AS maThuongHieu,
              th.ten_thuong_hieu AS tenThuongHieu,
              th.ngay_tao AS ngayTao,
              th.nguoi_tao AS nguoiTao,
              th.trang_thai AS trangThai
          FROM thuong_hieu th
          WHERE th.id = :id
          """,
      nativeQuery = true)
  Optional<ThuongHieuResponse> getDetailById(String id);

  boolean existsByTenThuongHieuIgnoreCase(String tenThuongHieu);

  boolean existsByTenThuongHieuIgnoreCaseAndIdNot(String tenThuongHieu, String id);

  boolean existsByMaThuongHieu(String maThuongHieu);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(th.ma_thuong_hieu, 3) AS UNSIGNED)), 0) + 1
          FROM thuong_hieu th
          WHERE th.ma_thuong_hieu REGEXP '^TH[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaThuongHieuSequence();
}
