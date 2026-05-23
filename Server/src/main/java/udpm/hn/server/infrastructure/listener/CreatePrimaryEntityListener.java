package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import java.util.UUID;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityStatus;

public class CreatePrimaryEntityListener {

  @PrePersist
  private void onCreate(PrimaryEntity entity) {
    entity.setId(UUID.randomUUID().toString());
    entity.setTrangThai(EntityStatus.ACTIVE);
  }
}
