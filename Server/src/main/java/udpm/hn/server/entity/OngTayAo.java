package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "ong_tay_ao")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaTayAoListener.class)
public class OngTayAo extends PrimaryEntity implements Serializable {

    @Column(name = "ma_tay_ao")
    String maTayAo;
    @Column(name = "ten_tay_ao")
    String tenTayAo;
  }
