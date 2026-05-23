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
import udpm.hn.server.infrastructure.listener.CreateMaCaLamListener;

import java.io.Serializable;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "ca_lam")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaCaLamListener.class)
public class CaLam extends PrimaryEntity implements Serializable {

    @Column(name = "ma_ca_lam")
    String maCaLam;
    @Column(name = "ten_ca_lam")
    String tenCaLam;
    @Column(name = "thoi_gian_bat_dau")
    LocalTime thoiGianBatDau;

    @Column(name = "thoi_gian_ket_thuc")
    LocalTime thoiGianKetThuc;

@Column(name = "ma_mau")
    String maMau;
}
