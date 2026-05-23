package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Table(name = "dia_chi")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DiaChi extends PrimaryEntity implements Serializable {
  @JoinColumn(name = "khach_hang_id")
  @ManyToOne
  KhachHang khachHang;

  @Column(name = "ma_tinh_thanh")
  String maTinhThanh;

  @Column(name = "tinh_thanh")
  String tinhThanh;

  @Column(name = "ma_phuong_xa")
  String maPhuongXa;

  @Column(name = "phuong_xa")
  String phuongXa;

  @Column(name = "dia_chi_chi_tiet")
  String diaChiChiTiet;

  @Column(name = "dia_chi_mac_dinh")
  Boolean diaChiMacDinh;
}
