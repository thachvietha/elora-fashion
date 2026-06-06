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
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "chi_tiet_doi_hang")
@FieldDefaults(level = AccessLevel.PRIVATE)

public class ChiTietDoiHang extends PrimaryEntity implements Serializable {
    @Column(name = "so_luong")
    Long soLuong;

    @Column(name = "chenh_lech_gia")
    BigDecimal chenhLechGia;

    @JoinColumn(name = "phieu_tra_hang_id")
    @ManyToOne
    PhieuTraHang phieuTraHang;

    @JoinColumn(name ="san_pham_chi_tiet_cu_id")
    @ManyToOne
    SanPhamChiTiet sanPhamChiTietCu;

    @JoinColumn(name ="san_pham_chi_tiet_moi_id")
    @ManyToOne
    SanPhamChiTiet sanPhamChiTietMoi;
}
