package udpm.hn.server.core.admin.mausac.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.mausac.dto.request.SearchMauSacRequest;
import udpm.hn.server.core.admin.mausac.dto.response.MauSacResponse;
import udpm.hn.server.repository.MauSacRepository;

@Repository
public interface ADMauSacRepository extends MauSacRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY ms.ngay_tao DESC) AS orderNumber,
              ms.id AS id,
              ms.ma_mau_sac AS maMauSac,
              ms.ten_mau_sac AS tenMauSac,
              ms.ma_mau_hex AS maMauHex,
              ms.ngay_tao AS ngayTao,
              ms.nguoi_tao AS nguoiTao,
              ms.trang_thai AS trangThai
          FROM mau_sac ms
          WHERE
              (
                  :#{#request.tenMauSac} IS NULL
                  OR :#{#request.tenMauSac} = ''
                  OR LOWER(ms.ten_mau_sac) LIKE LOWER(CONCAT('%', :#{#request.tenMauSac}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR ms.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(ms.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(ms.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY ms.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM mau_sac ms
          WHERE
              (
                  :#{#request.tenMauSac} IS NULL
                  OR :#{#request.tenMauSac} = ''
                  OR LOWER(ms.ten_mau_sac) LIKE LOWER(CONCAT('%', :#{#request.tenMauSac}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR ms.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(ms.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(ms.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          """,
      nativeQuery = true)
  Page<MauSacResponse> getAllMauSac(SearchMauSacRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              1 AS orderNumber,
              ms.id AS id,
              ms.ma_mau_sac AS maMauSac,
              ms.ten_mau_sac AS tenMauSac,
              ms.ma_mau_hex AS maMauHex,
              ms.ngay_tao AS ngayTao,
              ms.nguoi_tao AS nguoiTao,
              ms.trang_thai AS trangThai
          FROM mau_sac ms
          WHERE ms.id = :id
          """,
      nativeQuery = true)
  Optional<MauSacResponse> getDetailById(String id);

  boolean existsByTenMauSacIgnoreCase(String tenMauSac);

  boolean existsByTenMauSacIgnoreCaseAndIdNot(String tenMauSac, String id);

  boolean existsByMaMauHexIgnoreCase(String maMauHex);

  boolean existsByMaMauHexIgnoreCaseAndIdNot(String maMauHex, String id);

  boolean existsByMaMauSac(String maMauSac);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(ms.ma_mau_sac, 3) AS UNSIGNED)), 0) + 1
          FROM mau_sac ms
          WHERE ms.ma_mau_sac REGEXP '^MS[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaMauSacSequence();
}
