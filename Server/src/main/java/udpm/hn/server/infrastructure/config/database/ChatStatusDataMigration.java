package udpm.hn.server.infrastructure.config.database;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatStatusDataMigration {

  private final JdbcTemplate jdbcTemplate;

  @PostConstruct
  public void normalizeRemovedChatStatuses() {
    jdbcTemplate.update(
        """
        UPDATE phien_chat
        SET trang_thai_phien_chat = 'HE_THONG_KET_THUC'
        WHERE trang_thai_phien_chat IN (
          'KHACH_HANG_KET_THUC',
          'NHAN_VIEN_KET_THUC',
          'DA_HUY',
          'MO_LAI'
        )
        """);
  }
}
