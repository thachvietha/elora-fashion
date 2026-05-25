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
@Table(name = "khoa")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaKhoaListener.class)
public class Khoa extends PrimaryEntity implements Serializable {

    @Column(name = "ma_khoa")
    String maKhoa;
    @Column(name = "ten_khoa")
    String tenKhoa;
  }
