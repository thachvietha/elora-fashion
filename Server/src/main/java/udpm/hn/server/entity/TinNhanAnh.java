package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityLoaiFile;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "tin_nhan_anh")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TinNhanAnh extends PrimaryEntity implements Serializable {

  @Enumerated(EnumType.STRING)
  @Column(name = "loai_file")
  EntityLoaiFile loaiFile;

  @Column(name = "duong_dan_file")
  String duongDanFile;

  @Column(name = "thu_thu")
  Integer thuThu;

  @JoinColumn(name = "tin_nhan_id")
  @ManyToOne
  TinNhan tinNhan;
}
