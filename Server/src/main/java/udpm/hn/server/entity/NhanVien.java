package udpm.hn.server.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.AuthProvider;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;
import udpm.hn.server.infrastructure.listener.CreateMaKHEntityListener;
import udpm.hn.server.infrastructure.listener.CreateMaNhanVienEntityListener;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate

@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaNhanVienEntityListener.class)
@Table(name = "nhan_vien")
public class NhanVien extends PrimaryEntity implements Serializable {
  @Column(name = "ma_nhan_vien")
  String maNhanVien;

  @Column(name = "ho_va_ten")
  String hoVaTen;

  @Column(name = "gioi_tinh")
  @Enumerated(EnumType.STRING)
  EntityGioiTinh gioiTinh;

  @Column(name = "ngay_sinh")
  LocalDate ngaySinh;

  @Column(name = "dia_chi")
  String diaChi;

  @Column(name = "so_dien_thoai")
  String soDienThoai;

  @Column(name = "email")
  String email;

  @Column(name = "anh_nhan_vien")
  String anhNhanVien;

  @Column(name = "mat_khau")
  String matKhau;

  @Column(name = "provider")
  @Enumerated(EnumType.STRING)
  AuthProvider provider;

  @Column(name = "provider_id")
  String providerId;

  @Column(name = "first_login")
  Boolean firstLogin = true;

  @JoinColumn(name = "vai_tro_id")
  @ManyToOne
  VaiTro vaiTro;
}
