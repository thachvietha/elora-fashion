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

    @Column(name = "so_tien_hoan")
    BigDecimal soTienHoan;

    @Column(name = "tong_tien")
    BigDecimal tongTien;

    @Column(name = "tien_mat_ban_giao")
    BigDecimal tienMatBanGiao;

    @Column(name = "tien_chuyen_khoan_ban_giao")
    BigDecimal tienChuyenKhoanBanGiao;

    @Column(name = "da_xac_nhan_tien_dau_ca")
    @Enumerated(EnumType.STRING)
    EntityDaXacNhanTienDauCa daXacNhanTienDauCa;

    @Column(name = "tien_dau_ca")
    BigDecimal tienDauCa;

    @Column(name = "tien_mat_he_thong")
    BigDecimal tienMatHeThong;

    @Column(name = "so_phut_ot")
    Integer soPhutOt;

    @Column(name = "force_closed")
    Boolean forceClosed;

    @Column(name = "force_closed_by")
    String forceClosedBy;

    @Column(name = "force_closed_at")
    LocalDateTime forceClosedAt;

    @Column(name = "force_close_reason")
    String forceCloseReason;

    @Column(name = "ghi_chu")
    String ghiChu;

    @Column(name = "da_xem_ket_ca")
    Boolean daXemKetCa;

    @Column(name = "trang_thai_giao_ca", length = 30)
    @Enumerated(EnumType.STRING)
    EntityTrangThaiGiaoCa trangThaiGiaoCa;

    @JoinColumn(name = "lich_lam_viec_id")
    @ManyToOne
    LichLamViec lichLamViec;

    @JoinColumn(name = "nhan_vien_id")
    @ManyToOne
    NhanVien nhanVien;
}
