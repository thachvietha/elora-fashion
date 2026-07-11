package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "san_pham")
@FieldDefaults(level = AccessLevel.PRIVATE)
// @EntityListeners(CreateMaCaLamListener.class)
public class SanPham extends PrimaryEntity implements Serializable {

  @Column(name = "ma_san_pham")
  String maSanPham;

  @Column(name = "ten_san_pham")
  String tenSanPham;

  @Column(name = "mo_ta")
  String moTa;

  @Column(name = "diem_trung_binh", precision = 3, scale = 2)
  BigDecimal diemTrungBinh = BigDecimal.ZERO;

  @Column(name = "so_luong_danh_gia")
  Integer soLuongDanhGia = 0;

  @JoinColumn(name = "thuong_hieu_id")
  @ManyToOne
  ThuongHieu thuongHieu;

  @JoinColumn(name = "xuat_xu_id")
  @ManyToOne
  XuatXu xuatXu;

  @JoinColumn(name = "phong_cach_id")
  @ManyToOne
  PhongCach phongCach;

  @JoinColumn(name = "chat_lieu_id")
  @ManyToOne
  ChatLieu chatLieu;

  @JoinColumn(name = "ong_tay_ao_id")
  @ManyToOne
  OngTayAo ongTayAo;

  @JoinColumn(name = "co_ao_id")
  @ManyToOne
  CoAo coAo;

  @JoinColumn(name = "khoa_id")
  @ManyToOne
  Khoa khoa;

  @JoinColumn(name = "gioi_tinh_id")
  @ManyToOne
  GioiTinh gioiTinh;

  @JoinColumn(name = "kieu_dang_id")
  @ManyToOne
  KieuDang kieuDang;

  @JoinColumn(name = "hoa_tiet_id")
  @ManyToOne
  HoaTiet hoaTiet;
}
