package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "hoa_tiet")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HoaTiet extends PrimaryEntity implements Serializable {

  @Column(name = "ma_hoa_tiet")
  String maHoaTiet;

  @Column(name = "ten_hoa_tiet")
  String tenHoaTiet;
}
