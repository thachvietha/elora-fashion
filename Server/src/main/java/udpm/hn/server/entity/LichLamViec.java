package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
import java.time.LocalDate;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "lich_lam_viec")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LichLamViec extends PrimaryEntity implements Serializable {
    @Column(name = "ngay_lam_viec")
    LocalDate ngayLamViec;
    @Column(name = "mo_ta")
    String moTa;
    @JoinColumn(name = "ca_lam_id")
    @ManyToOne
    CaLam caLam;


}
