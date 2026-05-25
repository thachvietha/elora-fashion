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
@Table(name = "xuat_xu")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaXuatXuListener.class)
public class XuatXu extends PrimaryEntity implements Serializable {

    @Column(name = "ma_xuat_xu")
    String maXuatXu;
    @Column(name = "ten_xuat_xu")
    String tenXuatXu;
  }
