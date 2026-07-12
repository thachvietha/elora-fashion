package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;
import udpm.hn.server.entity.LichSuHoaDon;

public class CreateThoiGianHanhDongListener {
  @PrePersist
  public void prePersist(LichSuHoaDon lichSuHoaDon) {
    lichSuHoaDon.setThoiGianHanhDong(LocalDateTime.now());
  }
}
