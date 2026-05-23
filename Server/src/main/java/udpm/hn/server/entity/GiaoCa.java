package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import udpm.hn.server.infrastructure.constant.EntityDaXacNhanTienDauCa;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "giao_ca")
@FieldDefaults(level = AccessLevel.PRIVATE)

public class GiaoCa extends PrimaryEntity implements Serializable {

    @Column(name = "giao_ca_truoc_id")
    String giaoCaTruocId;
    @Column(name = "thoi_gian_nhan_ca")
    LocalDateTime thoiGianNhanCa;
    @Column(name = "thoi_gian_ket_thuc_ca")
    LocalDateTime thoiGianKetThucCa;
    @Column(name = "tien_ban_giao_du_kien")
    BigDecimal tienBanGiaoDuKien;
    @Column(name = "tien_dau_ca_nhap")
    BigDecimal tienDauCaNhap;
    @Column(name = "da_xac_nhan_tien_dau_ca")
    @Enumerated(EnumType.STRING)
    EntityDaXacNhanTienDauCa daXacNhanTienDauCa;

    @Column(name = "ghi_chu")
    String ghiChu;

    @Column(name = "trang_thai_giao_ca")
    @Enumerated(EnumType.STRING)
    EntityTrangThaiGiaoCa trangThaiGiaoCa;

    @JoinColumn(name = "lich_lam_viec_id")
    @ManyToOne
    LichLamViec lichLamViec;


    @JoinColumn(name = "nhan_vien_id")
    @ManyToOne
    NhanVien nhanVien;
}
