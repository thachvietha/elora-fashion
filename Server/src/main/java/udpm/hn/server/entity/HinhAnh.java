package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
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
@Table(name = "hinh_anh")
@FieldDefaults(level = AccessLevel.PRIVATE)
// @EntityListeners(CreateMaCaLamListener.class)
public class HinhAnh extends PrimaryEntity implements Serializable {
  @JoinColumn(name = "san_pham_chi_tiet_id")
  @ManyToOne
  SanPhamChiTiet sanPhamChiTiet;

  @JoinColumn(name = "danh_gia_id")
  @ManyToOne
  DanhGia danhGia;

  @Column(name = "duong_dan_anh", nullable = false, length = 1000)
  String duongDanAnh;

  @Column(name = "la_anh_chinh")
  Boolean laAnhChinh;
}
