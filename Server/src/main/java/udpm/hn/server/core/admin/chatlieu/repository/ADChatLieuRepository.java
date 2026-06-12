package udpm.hn.server.core.admin.chatlieu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.chatlieu.dto.request.SearchChatLieuRequest;
import udpm.hn.server.core.admin.chatlieu.dto.response.ChatLieuResponse;
import udpm.hn.server.repository.ChatLieuRepository;

@Repository
public interface ADChatLieuRepository extends ChatLieuRepository {

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY cl.ngay_tao DESC) AS orderNumber,
              cl.id AS id,
              cl.ma_chat_lieu AS maChatLieu,
              cl.ten_chat_lieu AS tenChatLieu,
              cl.ngay_tao AS ngayTao,
              cl.nguoi_tao AS nguoiTao,
              cl.trang_thai AS trangThai
          FROM chat_lieu cl
          WHERE
              (
                  :#{#request.tenChatLieu} IS NULL
                  OR :#{#request.tenChatLieu} = ''
                  OR LOWER(cl.ten_chat_lieu) LIKE LOWER(CONCAT('%', :#{#request.tenChatLieu}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR cl.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(cl.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(cl.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY cl.ngay_tao DESC
          """,
      countQuery =
          """
          SELECT COUNT(*)
          FROM chat_lieu cl
          WHERE
              (
                  :#{#request.tenChatLieu} IS NULL
                  OR :#{#request.tenChatLieu} = ''
                  OR LOWER(cl.ten_chat_lieu) LIKE LOWER(CONCAT('%', :#{#request.tenChatLieu}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR cl.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(cl.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(cl.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          """,
      nativeQuery = true)
  Page<ChatLieuResponse> getAllChatLieu(SearchChatLieuRequest request, Pageable pageable);

  @Query(
      value =
          """
          SELECT
              ROW_NUMBER() OVER (ORDER BY cl.ngay_tao DESC) AS orderNumber,
              cl.id AS id,
              cl.ma_chat_lieu AS maChatLieu,
              cl.ten_chat_lieu AS tenChatLieu,
              cl.ngay_tao AS ngayTao,
              cl.nguoi_tao AS nguoiTao,
              cl.trang_thai AS trangThai
          FROM chat_lieu cl
          WHERE
              (
                  :#{#request.tenChatLieu} IS NULL
                  OR :#{#request.tenChatLieu} = ''
                  OR LOWER(cl.ten_chat_lieu) LIKE LOWER(CONCAT('%', :#{#request.tenChatLieu}, '%'))
              )
              AND (:#{#request.trangThai} IS NULL OR cl.trang_thai = :#{#request.trangThai})
              AND (
                  :#{#request.ngayTaoTu} IS NULL
                  OR :#{#request.ngayTaoTu} = ''
                  OR FROM_UNIXTIME(cl.ngay_tao / 1000, '%Y-%m-%d') >= :#{#request.ngayTaoTu}
              )
              AND (
                  :#{#request.ngayTaoDen} IS NULL
                  OR :#{#request.ngayTaoDen} = ''
                  OR FROM_UNIXTIME(cl.ngay_tao / 1000, '%Y-%m-%d') <= :#{#request.ngayTaoDen}
              )
          ORDER BY cl.ngay_tao DESC
          """,
      nativeQuery = true)
  List<ChatLieuResponse> getAllChatLieuForExport(SearchChatLieuRequest request);

  @Query(
      value =
          """
          SELECT
              1 AS orderNumber,
              cl.id AS id,
              cl.ma_chat_lieu AS maChatLieu,
              cl.ten_chat_lieu AS tenChatLieu,
              cl.ngay_tao AS ngayTao,
              cl.nguoi_tao AS nguoiTao,
              cl.trang_thai AS trangThai
          FROM chat_lieu cl
          WHERE cl.id = :id
          """,
      nativeQuery = true)
  Optional<ChatLieuResponse> getDetailById(String id);

  boolean existsByTenChatLieuIgnoreCase(String tenChatLieu);

  boolean existsByTenChatLieuIgnoreCaseAndIdNot(String tenChatLieu, String id);

  boolean existsByMaChatLieu(String maChatLieu);

  @Query(
      value =
          """
          SELECT COALESCE(MAX(CAST(SUBSTRING(cl.ma_chat_lieu, 3) AS UNSIGNED)), 0) + 1
          FROM chat_lieu cl
          WHERE cl.ma_chat_lieu REGEXP '^CL[0-9]+$'
          """,
      nativeQuery = true)
  Integer getNextMaChatLieuSequence();
}
