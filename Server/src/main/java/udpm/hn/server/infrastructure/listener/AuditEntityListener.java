package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.util.Calendar;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import udpm.hn.server.entity.base.AuditEntity;

public class AuditEntityListener {

  @PrePersist
  private void onCreate(AuditEntity entity) {
    long currentTime = getCurrentTime();
    String currentUser = getCurrentUsername();

    entity.setNgayTao(currentTime);
    entity.setNgayCapNhat(currentTime);
    entity.setNguoiTao(currentUser);
    entity.setNguoiCapNhat(currentUser);
  }

  @PreUpdate
  private void onUpdate(AuditEntity entity) {
    entity.setNgayCapNhat(getCurrentTime());
    entity.setNguoiCapNhat(getCurrentUsername());
  }

  private String getCurrentUsername() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null) {
      return "SYSTEM";
    }

    if (!authentication.isAuthenticated()) {
      return "SYSTEM";
    }

    Object principal = authentication.getPrincipal();

    if (principal == null || "anonymousUser".equals(principal)) {
      return "SYSTEM";
    }

    return authentication.getName();
  }

  private long getCurrentTime() {
    return Calendar.getInstance().getTimeInMillis();
  }
}
