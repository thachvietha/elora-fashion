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
import udpm.hn.server.infrastructure.listener.CreateMaHoaDonChiTietListener;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "hoa_don_chi_tiet")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaHoaDonChiTietListener.class)
public class HoaDonChiTiet extends PrimaryEntity implements Serializable {

    @Column(name = "ma_hoa_don_chi_tiet")
    String maHoaDonChiTiet;
    @Column(name = "so_luong")
    Long soLuong;

    @Column(name = "gia_ban_truoc_giam")
    BigDecimal giaBanTruocGiam;

    @Column(name = "don_gia")
    BigDecimal donGia;

    @Column(name = "thanh_tien")
    BigDecimal thanhTien;

    @JoinColumn(name = "san_pham_chi_tiet_id")
    @ManyToOne
    SanPhamChiTiet sanPhamChiTiet;

    @JoinColumn(name = "hoa_don_id")
    @ManyToOne
    HoaDon hoaDon;
  }
