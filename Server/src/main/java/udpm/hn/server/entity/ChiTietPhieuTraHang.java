package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHang;
import udpm.hn.server.infrastructure.listener.CreateMaCaLamListener;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "chi_tiet_phieu_tra_hang")
@FieldDefaults(level = AccessLevel.PRIVATE)

public class ChiTietPhieuTraHang  extends PrimaryEntity implements Serializable {

    @Column(name = "so_luong_tra_hang")
    Long soLuongTraHang;

    @Column(name = "don_gia_goc")
    BigDecimal donGiaGoc;

    @Column(name = "trang_thai_hang")
    @Enumerated(EnumType.STRING)
    EntityTrangThaiHang trangThaiHang;


    @JoinColumn(name = "phieu_tra_hang_id")
    @ManyToOne
    PhieuTraHang phieuTraHang;

    @JoinColumn(name ="san_pham_chi_tiet_id")
    @ManyToOne
    SanPhamChiTiet sanPhamChiTiet;






}
