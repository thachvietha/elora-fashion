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
@Table(name = "thuong_hieu")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaThuongHieuListener.class)
public class ThuongHieu extends PrimaryEntity implements Serializable {

    @Column(name = "ma_thuong_hieu")
    String maThuongHieu;
    @Column(name = "ten_thuong_hieu")
    String tenThuongHieu;
  }
