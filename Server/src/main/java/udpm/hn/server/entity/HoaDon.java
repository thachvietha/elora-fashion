package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityDaDoiDiaChi;
import udpm.hn.server.infrastructure.constant.EntityDaHoanPhi;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityProperties;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.listener.CreateHoanPhiListener;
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
@Table(name = "hoa_don")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateHoanPhiListener.class)
public class HoaDon extends PrimaryEntity implements Serializable {

  @Column(name = "ma_hoa_don")
  String maHoaDon;

  @Column(name = "ho_va_ten_khach_hang")
  String hoVaTenKhachHang;

  @Column(name = "so_dien_thoai_khach_hang")
  String soDienThoaiKhachHang;

  @Column(name = "dia_chi_khach_hang")
  String diaChiKhachHang;

  @Column(name = "email_khach_hang")
  String emailKhachHang;

  @Column(name = "loai_hoa_don")
  @Enumerated(EnumType.STRING)
  EntityLoaiHoaDon loaiHoaDon;

  @Column(name = "phi_van_chuyen")
  BigDecimal phiVanChuyen;

  @Column(name = "ghi_chu")
  String ghiChu;

  @Column(name = "tong_tien_truoc_giam")
  BigDecimal tongTienTruocGiam;

  @Column(name = "tong_tien_giam_gia")
  BigDecimal tongTienGiamGia;

  @Column(name = "tong_tien_sau_giam")
  BigDecimal tongTienSauGiam;

  @Column(name = "trang_thai_hoa_don")
  @Enumerated(EnumType.STRING)
  EntityTrangThaiHoaDon trangThaiHoaDon;

  @Column(name = "thoi_gian_thanh_toan")
  LocalDateTime thoiGianThanhToan;

  @Column(name = "da_hoan_phi")
  @Enumerated(EnumType.STRING)
  EntityDaHoanPhi daHoanPhi;

  @Column(name = "thoi_gian_hoan_thanh")
  LocalDateTime thoiGianHoanThanh;

  @Column(name = "da_doi_dia_chi")
  @Enumerated(EnumType.STRING)
  EntityDaDoiDiaChi daDoiDiaChi;

  @JoinColumn(name = "nhan_vien_id")
  @ManyToOne
  NhanVien nhanVien;

  @JoinColumn(name = "khach_hang_id")
  @ManyToOne
  KhachHang khachHang;

  @JoinColumn(name = "phieu_giam_gia_id")
  @ManyToOne
  PhieuGiamGia phieuGiamGia;
}
