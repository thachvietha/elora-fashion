package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
import udpm.hn.server.infrastructure.listener.CreateMaCaLamListener;

import java.io.Serializable;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "hinh_anh")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaCaLamListener.class)
public class HinhAnh extends PrimaryEntity implements Serializable {
    @JoinColumn(name = "san_pham_chi_tiet_id")
    @ManyToOne
    SanPhamChiTiet sanPhamChiTiet;

    @Column(name = "duong_dan_anh", nullable = false, length = 1000)
    String duongDanAnh;

    @Column(name = "la_anh_chinh")
    Boolean laAnhChinh;
}
