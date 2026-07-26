package udpm.hn.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "thong_bao")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ThongBao extends PrimaryEntity implements Serializable {

  @Column(name = "ma_hoa_don")
  String maHoaDon;

  @Column(name = "ho_va_ten_khach_hang")
  String hoVaTenKhachHang;

  @Column(name = "tong_tien", precision = 18, scale = 2)
  BigDecimal tongTien;

  @Column(name = "da_xem")
  Boolean daXem;
}
