package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;

import java.io.Serializable;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "kieu_dang")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaKieuDangListener.class)
public class KieuDang extends PrimaryEntity implements Serializable {

    @Column(name = "ma_kieu_dang")
    String maKieuDang;
    @Column(name = "ten_kieu_dang")
    String tenKieuDang;
  }
