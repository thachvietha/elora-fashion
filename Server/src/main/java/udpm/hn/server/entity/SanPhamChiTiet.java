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
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "san_pham_chi_tiet")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaCaLamListener.class)
public class SanPhamChiTiet extends PrimaryEntity implements Serializable {

    @Column(name = "ma_san_pham_chi_tiet")
    String maSanPhamChiTiet;


    @Column(name = "so_luong")
    Long soLuong;


    @Column(name = "gia_niem_yet")
    BigDecimal giaNiemYet;

    @Column(name = "gia_ban")
    BigDecimal giaBan;


    @Column(name = "ghi chu")
    String ghiChu;


    @JoinColumn(name = "mau_sac_id")
    @ManyToOne
    MauSac mauSac;

    @JoinColumn(name = "kich_thuoc_id")
    @ManyToOne
    KichThuoc kichThuoc;

    @JoinColumn(name = "kieu_dang_id")
    @ManyToOne
    KieuDang   kieuDang;


    @JoinColumn(name = "hoa_tiet_id")
    @ManyToOne
    HoaTiet hoaTiet;



    @JoinColumn(name = "gioi_tinh_id")
    @ManyToOne
    GioiTinh gioiTinh;
}
