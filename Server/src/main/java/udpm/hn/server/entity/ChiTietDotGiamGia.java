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


import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "chi_tiet_dot_giam_gia")
@FieldDefaults(level = AccessLevel.PRIVATE)
//@EntityListeners(CreateMaCaLamListener.class)
public class ChiTietDotGiamGia extends PrimaryEntity implements Serializable {

    @Column(name = "so_luong_ap_dung")
    Long soLuongApDung;

    @Column(name = "gia_tri_giam_rieng")
    BigDecimal giaTriGiamRieng;

    @Column(name = "so_tien_doi_da_giam_rieng")
    BigDecimal soTienDoiDaGiamRieng;

    @Column(name = "gia_ban_trc_giam")
    BigDecimal giaTrcGiamGia;

    @Column(name = "gia_ban_sau_giam")
    BigDecimal giaSauGiam;

    @Column(name = "ghi_chu")
    String ghiChu;


    @JoinColumn(name = "dot_giam_gia_id")
    @ManyToOne
    DotGiamGia dotGiamGia;


    @JoinColumn(name = "san_pham_chi_tiet_id")
    @ManyToOne
    SanPhamChiTiet sanPhamChiTiet;
}

