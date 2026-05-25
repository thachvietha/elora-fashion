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
@Table(name = "hoa_tiet")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaHoaTietListener.class)
public class MauSac extends PrimaryEntity implements Serializable {

    @Column(name = "ma_mau_sac")
    String maMauSac;
    @Column(name = "ten_mau_sac")
    String tenMauSac;
    @Column(name = "ma_mau_hex")
    String maMauHex;
  }
