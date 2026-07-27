package udpm.hn.server.core.admin.kieudang.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.kieudang.dto.request.SearchKieuDangRequest;
import udpm.hn.server.core.admin.kieudang.dto.response.KieuDangResponse;
import udpm.hn.server.repository.KieuDangRepository;

@Repository
public interface ADKieuDangRepository extends KieuDangRepository {

    @Query(
        value =
            """
            SELECT
                ROW_NUMBER() OVER (ORDER BY kd.ngay_tao DESC) AS orderNumber,
                kd.id AS id,
                kd.ma_kieu_dang AS maKieuDang,
                kd.ten_kieu_dang AS tenKieuDang,
                kd.ngay_tao AS ngayTao,
                kd.trang_thai AS trangThai
            FROM kieu_dang kd
            WHERE
                (
                    :#{#request.tenKieuDang} IS NULL
                    OR :#{#request.tenKieuDang} = ''
                    OR LOWER(kd.ten_kieu_dang) LIKE LOWER(CONCAT('%', :#{#request.tenKieuDang}, '%'))
                )
                AND (:#{#request.trangThai} IS NULL OR kd.trang_thai = :#{#request.trangThai})
                AND (
                    :#{#request.ngayTaoTu} IS NULL
                    OR :#{#request.ngayTaoTu} = ''
                    OR FROM_UNIXTIME(kd.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
                )
                AND (
                    :#{#request.ngayTaoDen} IS NULL
                    OR :#{#request.ngayTaoDen} = ''
                    OR FROM_UNIXTIME(kd.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
                )
            ORDER BY kd.ngay_tao DESC
            """,
        countQuery =
            """
            SELECT COUNT(*)
            FROM kieu_dang kd
            WHERE
                (
                    :#{#request.tenKieuDang} IS NULL
                    OR :#{#request.tenKieuDang} = ''
                    OR LOWER(kd.ten_kieu_dang) LIKE LOWER(CONCAT('%', :#{#request.tenKieuDang}, '%'))
                )
                AND (:#{#request.trangThai} IS NULL OR kd.trang_thai = :#{#request.trangThai})
                AND (
                    :#{#request.ngayTaoTu} IS NULL
                    OR :#{#request.ngayTaoTu} = ''
                    OR FROM_UNIXTIME(kd.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
                )
                AND (
                    :#{#request.ngayTaoDen} IS NULL
                    OR :#{#request.ngayTaoDen} = ''
                    OR FROM_UNIXTIME(kd.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
                )
            """,
        nativeQuery = true)
    Page<KieuDangResponse> getAllKieuDang(SearchKieuDangRequest request, Pageable pageable);

    @Query(
        value =
            """
            SELECT
                1 AS orderNumber,
                kd.id AS id,
                kd.ma_kieu_dang AS maKieuDang,
                kd.ten_kieu_dang AS tenKieuDang,
                kd.ngay_tao AS ngayTao,
                kd.trang_thai AS trangThai
            FROM kieu_dang kd
            WHERE kd.id = :id
            """,
        nativeQuery = true)
    Optional<KieuDangResponse> getDetailById(String id);

    boolean existsByTenKieuDangIgnoreCase(String tenKieuDang);

    boolean existsByTenKieuDangIgnoreCaseAndIdNot(String tenKieuDang, String id);

    boolean existsByMaKieuDang(String maKieuDang);

    @Query(
        value =
            """
            SELECT COALESCE(MAX(CAST(SUBSTRING(kd.ma_kieu_dang, 3) AS UNSIGNED)), 0) + 1
            FROM kieu_dang kd
            WHERE kd.ma_kieu_dang REGEXP '^KD[0-9]+$'
            """,
        nativeQuery = true)
    Integer getNextMaKieuDangSequence();
}
