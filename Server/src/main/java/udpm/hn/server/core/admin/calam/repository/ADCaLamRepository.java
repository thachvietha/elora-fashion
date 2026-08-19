package udpm.hn.server.core.admin.calam.repository;

import java.time.LocalTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.calam.dto.request.SearchCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.response.CaLamResponse;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.repository.CaLamRepository;

@Repository
public interface ADCaLamRepository extends CaLamRepository {

  // -------------------------------------------------------------------------
  // QUERY LẤY DANH SÁCH CA LÀM (có phân trang + bộ lọc)
  // -------------------------------------------------------------------------
  @Query(
      value =
          """
            SELECT
                ROW_NUMBER() OVER (ORDER BY cl.ngay_tao DESC) AS orderNumber,
                cl.id                  AS id,
                cl.ma_ca_lam           AS ma_ca_lam,
                cl.ten_ca_lam          AS ten_ca_lam,
                cl.thoi_gian_bat_dau   AS thoi_gian_bat_dau,
                cl.thoi_gian_ket_thuc  AS thoi_gian_ket_thuc,
                cl.ma_mau              AS ma_mau,
                cl.trang_thai          AS trang_thai
            FROM ca_lam cl
            WHERE
                (
                    :#{#request.maOrTen} IS NULL
                    OR LOWER(cl.ma_ca_lam)  LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                    OR LOWER(cl.ten_ca_lam) LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                )
                AND (
                    :#{#request.trangThai} IS NULL
                    OR cl.trang_thai = :#{#request.trangThai}
                )
                AND (
                    :#{#request.tuGio} IS NULL
                    OR cl.thoi_gian_bat_dau >= :#{#request.tuGio}
                )
                AND (
                    :#{#request.denGio} IS NULL
                    OR cl.thoi_gian_ket_thuc <= :#{#request.denGio}
                )
            ORDER BY cl.ngay_tao DESC
            """,
      countQuery =
          """
            SELECT COUNT(*)
            FROM ca_lam cl
            WHERE
                (
                    :#{#request.maOrTen} IS NULL
                    OR LOWER(cl.ma_ca_lam)  LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                    OR LOWER(cl.ten_ca_lam) LIKE LOWER(CONCAT('%', :#{#request.maOrTen}, '%'))
                )
                AND (
                    :#{#request.trangThai} IS NULL
                    OR cl.trang_thai = :#{#request.trangThai}
                )
                AND (
                    :#{#request.tuGio} IS NULL
                    OR cl.thoi_gian_bat_dau >= :#{#request.tuGio}
                )
                AND (
                    :#{#request.denGio} IS NULL
                    OR cl.thoi_gian_ket_thuc <= :#{#request.denGio}
                )
            """,
      nativeQuery = true)
  Page<CaLamResponse> getAllCaLam(SearchCaLamRequest request, Pageable pageable);

  // -------------------------------------------------------------------------
  // CHECK TRÙNG TÊN
  // -------------------------------------------------------------------------
  boolean existsByTenCaLamIgnoreCase(String tenCaLam);

  Optional<CaLam> findByTenCaLamIgnoreCase(String tenCaLam);

  boolean existsByTenCaLamIgnoreCaseAndIdNot(String tenCaLam, String id);

  // -------------------------------------------------------------------------
  // CHECK OVERLAP THỜI GIAN — dùng khi THÊM mới
  //
  // Công thức overlap chuẩn: A.start < B.end AND A.end > B.start
  // (Ca liền kề tuyệt đối, VD: ca A kết thúc 17:00:00 và ca B bắt đầu
  // đúng 17:00:00, KHÔNG bị coi là trùng — ca A đã hết thì có thể tạo
  // ca mới ngay sau đó, không cần khoảng nghỉ giữa 2 ca.)
  // Chỉ check với ca đang ACTIVE (trang_thai = 0) để tránh bị chặn bởi
  // các ca đã bị vô hiệu hóa (logic nghiệp vụ: ca inactive không chiếm slot).
  // -------------------------------------------------------------------------
  // LƯU Ý: trả về Long (không phải boolean) vì MySQL trả "COUNT(*) > 0" dưới
  // dạng BIGINT (0/1), không phải kiểu BOOLEAN thật. Spring Data JPA ép
  // sang Boolean sẽ bị ClassCastException (Long cannot be cast to Boolean).
  // So sánh "> 0" được thực hiện ở phía Java (xem CaLamServiceImpl).
  @Query(
      value =
          """
            SELECT COUNT(*)
            FROM ca_lam cl
            WHERE cl.trang_thai = 0
              AND cl.thoi_gian_bat_dau  < :thoiGianKetThuc
              AND cl.thoi_gian_ket_thuc > :thoiGianBatDau
            """,
      nativeQuery = true)
  Long existsOverlappingCaLam(
      @Param("thoiGianBatDau") LocalTime thoiGianBatDau,
      @Param("thoiGianKetThuc") LocalTime thoiGianKetThuc);

  // -------------------------------------------------------------------------
  // CHECK OVERLAP THỜI GIAN — dùng khi CẬP NHẬT (loại trừ chính ca đó)
  // -------------------------------------------------------------------------
  // LƯU Ý: trả về Long (xem giải thích ở existsOverlappingCaLam phía trên)
  @Query(
      value =
          """
            SELECT COUNT(*)
            FROM ca_lam cl
            WHERE cl.trang_thai = 0
              AND cl.id            != :excludeId
              AND cl.thoi_gian_bat_dau  < :thoiGianKetThuc
              AND cl.thoi_gian_ket_thuc > :thoiGianBatDau
            """,
      nativeQuery = true)
  Long existsOverlappingCaLamExcludeId(
      @Param("thoiGianBatDau") LocalTime thoiGianBatDau,
      @Param("thoiGianKetThuc") LocalTime thoiGianKetThuc,
      @Param("excludeId") String excludeId);

  // -------------------------------------------------------------------------
  // CHECK OVERLAP THỜI GIAN — dùng khi BẬT LẠI (ACTIVE) một ca đang INACTIVE.
  //
  // Bắt buộc phải có vì: trong lúc ca này bị tắt, có thể đã có ca khác
  // được tạo trùng giờ với nó. Nếu không check lại khi bật, hệ thống
  // sẽ tồn tại 2 ca ACTIVE trùng giờ mà không bị phát hiện.
  // -------------------------------------------------------------------------
  // LƯU Ý: trả về Long (xem giải thích ở existsOverlappingCaLam phía trên)
  @Query(
      value =
          """
            SELECT COUNT(*)
            FROM ca_lam cl
            JOIN ca_lam target ON target.id = :id
            WHERE cl.trang_thai = 0
              AND cl.id != :id
              AND cl.thoi_gian_bat_dau  < target.thoi_gian_ket_thuc
              AND cl.thoi_gian_ket_thuc > target.thoi_gian_bat_dau
            """,
      nativeQuery = true)
  Long existsOverlappingCaLamForReactivate(@Param("id") String id);
}
