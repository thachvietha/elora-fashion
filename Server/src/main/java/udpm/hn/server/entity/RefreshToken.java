package udpm.hn.server.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityUserType;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "refresh_token")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RefreshToken extends PrimaryEntity implements Serializable {
  @Column(name = "refresh_token", length = 8000)
  String refreshToken;

  @Column(name = "expired_at")
  Long expiredAt;

  @Column(name = "user_id")
  String userId;

  @Enumerated(EnumType.STRING)
  @Column(name = "user_type")
  EntityUserType userType;

  @Column(name = "revoked_at")
  Long revokedAt;
}
