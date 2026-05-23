package udpm.hn.server.core.admin.calam.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.calam.dto.request.SearchCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.response.CaLamResponse;
import udpm.hn.server.repository.CaLamRepository;

import java.time.LocalTime;

@Repository
public interface ADCaLamRepository extends CaLamRepository {
    @Query(value = """
            SELECT
                ROW_NUMBER() OVER (ORDER BY cl.ngay_tao DESC) AS orderNumber,
                cl.id AS id,
                cl.ma_ca_lam AS ma_ca_lam,
                cl.ten_ca_lam AS ten_ca_lam,
                cl.thoi_gian_bat_dau AS thoi_gian_bat_dau,
                cl.thoi_gian_ket_thuc AS thoi_gian_ket_thuc,
                cl.ma_mau as ma_mau,
                cl.trang_thai AS trang_thai
            FROM ca_lam cl
            WHERE
                (
                    :#{#request.maOrTen} IS NULL
                    OR LOWER(cl.ma_ca_lam) LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                    OR LOWER(cl.ten_ca_lam) LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                )
                AND
                (
                    :#{#request.trangThai} IS NULL
                    OR cl.trang_thai = :#{#request.trangThai}
                )
            ORDER BY cl.ngay_tao DESC
            """,

            countQuery = """
            SELECT COUNT(*)
            FROM ca_lam cl
            WHERE
                (
                    :#{#request.maOrTen} IS NULL
                    OR LOWER(cl.ma_ca_lam) LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                    OR LOWER(cl.ten_ca_lam) LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                )
                AND
                (
                    :#{#request.trangThai} IS NULL
                    OR cl.trang_thai = :#{#request.trangThai}
                )
            """,

            nativeQuery = true
    )
    Page<CaLamResponse> getAllCaLam(
            SearchCaLamRequest request,
            Pageable pageable
    );


    boolean existsByThoiGianBatDauAndThoiGianKetThuc(LocalTime thoiGianBatDau, LocalTime thoiGianKetThuc);
    boolean existsByTenCaLamIgnoreCase(String tenCaLam);
    boolean existsByThoiGianBatDauAndThoiGianKetThucAndIdNot(LocalTime thoiGianBatDau, LocalTime thoiGianKetThuc,String id);
    boolean existsByTenCaLamIgnoreCaseAndIdNot(String tenCaLam,String id);
    boolean existsByMaMauIgnoreCase(String maMau);
    boolean existsByMaMauIgnoreCaseAndIdNot(String maMau,String id);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CaLam c " +
            "WHERE c.thoiGianBatDau < :endTime " +
            "AND c.thoiGianKetThuc > :startTime " +
            "AND c.id != :id")
    boolean isOverlappingCaLamForUpdate(
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("id") String id
    );


    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CaLam c " +
            "WHERE c.thoiGianBatDau < :endTime " +
            "AND c.thoiGianKetThuc > :startTime")
    boolean isOverlappingCaLamForCreate(
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

}
