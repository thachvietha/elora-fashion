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
@Table(name = "phuong_thuc_thanh_toan")
@FieldDefaults(level = AccessLevel.PRIVATE)
// @EntityListeners(CreateMaCaLamListener.class)
public class PhuongThucThanhToan extends PrimaryEntity implements Serializable {
  @Column(name = "ma_phuong_thuc")
  String maPhuongThuc;

  @Column(name = "ten_phuong_thuc")
  String tenPhuongThuc;

  @Column(name = "anh_dai_dien")
  String anhDaiDien;

  @Column(name = "mo_ta")
  String moTa;
}
