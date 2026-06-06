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
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiLoaiGiaoDich;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;
import udpm.hn.server.infrastructure.listener.CreateMaCaLamListener;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "hinh_thuc_thanh_toan")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaCaLamListener.class)
public class HinhThucThanhToan extends PrimaryEntity implements Serializable {

    @Column(name = "ma_giao_dich")
    String maGiaoDich;

    @Column(name = "so_tien")
    BigDecimal soTien;

    @Column(name = "thoi_gian_thanh_toan")
    LocalDateTime thoiGianThanhToan;

    @Column(name = "ghi_chu")
    String ghiChu;


    @Column(name = "trang_thai_thanh_toan")
    @Enumerated(EnumType.STRING)
    EntityTrangThaiThanhToan trangThaiThanhToan;


    @Column(name = "trang_thai_loai_giao_dich")
    @Enumerated(EnumType.STRING)
    EntityTrangThaiLoaiGiaoDich trangThaiLoaiGiaoDich;

    @JoinColumn(name = "phuong_thuc_thanh_toan_id")
    @ManyToOne
    PhuongThucThanhToan phuongThucThanhToan;

    @JoinColumn(name = "hoa_don_id")
    @ManyToOne
    HoaDon hoaDon;

    @JoinColumn(name = "phieu_tra_hang_id")
    @ManyToOne
    PhieuTraHang phieuTraHang;
}
