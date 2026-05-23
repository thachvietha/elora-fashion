package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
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
@Table(name = "phieu_giam_gia_khach_hang")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhieuGiamGiaKhachHang extends PrimaryEntity implements Serializable {
  @Column(name = "so_luong_duoc_dung")
  Integer soLuongDuocDung;

  @Column(name = "so_luong_da_su_dung")
  Integer soLuongDaSuDung;

  @Column(name = "thoi_gian_su_dung")
  LocalDateTime thoiGianSuDung;

  @JoinColumn(name = "khach_hang_id")
  @ManyToOne
  KhachHang khachHang;

  @JoinColumn(name = "phieu_giam_gia_id")
  @ManyToOne
  PhieuGiamGia phieuGiamGia;
}
