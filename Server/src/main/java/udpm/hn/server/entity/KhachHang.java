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

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "khach_hang")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaKHEntityListener.class)
public class KhachHang extends PrimaryEntity implements Serializable {
  @Column(name = "ma_khach_hang")
  String maKhachHang;

  @Column(name = "ho_va_ten")
  String hoVaTen;

  @Column(name = "gioi_tinh")
  @Enumerated(EnumType.STRING)
  EntityGioiTinh gioiTinh;

  @Column(name = "ngay_sinh")
  LocalDate ngaySinh;

  @Column(name = "so_dien_thoai")
  String soDienThoai;

  @Column(name = "email")
  String email;

  @Column(name = "tai_khoan")
  String taiKhoan;

  @Column(name = "mat_khau")
  String matKhau;

  @Column(name = "anh_khach_hang")
  String anhKhachHang;

  @Column(name = "provider")
  @Enumerated(EnumType.STRING)
  AuthProvider provider;

  @Column(name = "provider_id")
  String providerId;
}
