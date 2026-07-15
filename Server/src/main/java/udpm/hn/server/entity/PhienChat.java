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
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "phien_chat")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhienChat extends PrimaryEntity implements Serializable {
    @Column(name = "ten_khach_hang")
    String tenKhachHang;

    @Column(name = "anh_khach_hang")
    String anhKhachHang;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_phien_chat")
    EntityLoaiPhienChat loaiPhienChat;

    @Column(name = "thoi_gian_bat_dau")
    LocalDateTime thoiGianBatDau;

    @Column(name = "thoi_gian_ket_thuc")
    LocalDateTime thoiGianKetThuc;

    @Column(name = "lan_cuoi_hoat_dong")
    Long lanCuoiHoatDong;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_phien_chat")
    EntityTrangThaiPhienChat trangThaiPhienChat;

    @JoinColumn(name = "khach_hang_id")
    @ManyToOne
    KhachHang khachHang;

    @JoinColumn(name = "nhan_vien_id")
    @ManyToOne
    NhanVien nhanVien;
}
