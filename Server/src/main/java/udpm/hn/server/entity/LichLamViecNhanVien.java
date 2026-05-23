package udpm.hn.server.entity;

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

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "lich_lam_viec_nhan_vien")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LichLamViecNhanVien extends PrimaryEntity implements Serializable {

    @JoinColumn(name = "nhan_vien_id")
    @ManyToOne
    NhanVien nhanVien;

    @JoinColumn(name = "lich_lam_viec_id")
    @ManyToOne
    LichLamViec lichLamViec;

}
