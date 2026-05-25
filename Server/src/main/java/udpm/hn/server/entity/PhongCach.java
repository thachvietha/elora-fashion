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
@Table(name = "phong_cach")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaPhongCachListener.class)
public class PhongCach extends PrimaryEntity implements Serializable {

    @Column(name = "ma_phong_cach")
    String maPhongCach;
    @Column(name = "ten_phong_cach")
    String tenPhongCach;
  }
