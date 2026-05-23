package udpm.hn.server.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.*;
import udpm.hn.server.infrastructure.listener.CreateMaPhieuGiamGiaEntityListener;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Table(name = "phieu_giam_gia")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EntityListeners(CreateMaPhieuGiamGiaEntityListener.class)
public class PhieuGiamGia extends PrimaryEntity implements Serializable {

  @Column(name = "ma_phieu_giam_gia", unique = true)
  private String maPhieuGiamGia;

  private String tenPhieuGiamGia;

  @Enumerated(EnumType.STRING)
  private EntityLoaiGiamGia loaiGiamGia;

  @Enumerated(EnumType.STRING)
  private EntityDoiTuongApDung doiTuongApDung;

  private BigDecimal giaTriGiam;
  private BigDecimal giamToiDa;
  private BigDecimal giaTriGiamToiThieu;

  private Integer soLuong;
  private Integer soLuongSuDung = 0;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
  private LocalDateTime thoiGianBatDau;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
  private LocalDateTime thoiGianKetThuc;

  // 4 trạng thái nghiệp vụ (tự động)
  @Enumerated(EnumType.STRING)
  private EntityTrangThaiPhieuGiamGia trangThaiPhieuGiamGia;

  // switch bật tắt
  @Enumerated(EnumType.STRING)
  @Column(name = "entity_status")
  private EntityStatus entityStatus = EntityStatus.ACTIVE;

  private String moTa;
}
