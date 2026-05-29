package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import udpm.hn.server.entity.LichSuHoaDon;

import java.time.LocalDateTime;

public class CreateThoiGianHanhDongListener {
    @PrePersist
    public void prePersist(LichSuHoaDon lichSuHoaDon) {
        lichSuHoaDon.setThoiGianHanhDong(LocalDateTime.now());
    }
}
