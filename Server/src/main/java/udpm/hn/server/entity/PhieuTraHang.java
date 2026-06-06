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
import udpm.hn.server.infrastructure.constant.EntityLoai;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuTraHang;
import udpm.hn.server.infrastructure.listener.CreateMaPhieuTraHangListener;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "phieu_tra_hang")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaPhieuTraHangListener.class)
public class PhieuTraHang  extends PrimaryEntity implements Serializable {

    @Column(name = "ma_phieu_tra_hang")
    String maPhieuTraHang;


    @Column(name = "loai")
    @Enumerated(EnumType.STRING)
    EntityLoai loai;


    @Column(name = "ngay_tra")
    LocalDateTime ngayTra;

    @Column(name = "tong_tien")
    BigDecimal tongTien;

    @Column(name = "ly_do")
    String lyDo;


    @Column(name = "trang_thai_phieu_tra_hang")
    @Enumerated(EnumType.STRING)
    EntityTrangThaiPhieuTraHang trangThaiPhieuTraHang;

    @JoinColumn(name = "hoa_don_id")
    @ManyToOne
    HoaDon hoaDon;

}
