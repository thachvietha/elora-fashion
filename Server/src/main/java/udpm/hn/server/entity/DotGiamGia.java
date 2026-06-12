package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import udpm.hn.server.infrastructure.listener.CreateMaDotGiamGiaEntityListener;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "dot_giam_gia")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(udpm.hn.server.infrastructure.listener.CreateMaDotGiamGiaEntityListener.class)
public class DotGiamGia extends PrimaryEntity implements Serializable {

    @Column(name = "ma_dot_giam_gia")
    String maDotGiamGia;

    @Column(name = "ten_dot_giam_gia")
    String tenDotGiamGia;

    @Column(name = "gia_tri_giam_gia")
    BigDecimal giaTriGiamGia;

    @Column(name = "ngay_bat_dau")
    LocalDateTime ngayBatDau;

    @Column(name = "ngay_ket_thuc")
    LocalDateTime ngayKetThuc;

    @Column(name = "trang_thai_dot_giam_gia")
    @Enumerated(EnumType.STRING)
    EntityTrangThaiDotGiamGia trangThaiDotGiamGia;

    @Column(name = "mo_ta")
    String moTa;
}
