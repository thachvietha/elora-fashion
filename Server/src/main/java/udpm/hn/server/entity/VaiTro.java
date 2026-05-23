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
@Table(name = "vai_tro")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VaiTro extends PrimaryEntity implements Serializable {

  @Column(name = "ma_vai_tro")
  String maVaiTro;

  @Column(name = "ten_vai_tro")
  String tenVaiTro;
}
