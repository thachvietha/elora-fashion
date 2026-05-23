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
@Table(name = "phan_cong_chat")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhanCongChat extends PrimaryEntity implements Serializable {

  @Column(name = "thoi_gian_phan_cong")
  LocalDateTime thoiGianPhanCong;

  @Column(name = "thoi_gian_bo_phan_cong")
  LocalDateTime thoiGianBoPhanCong;

  @Column(name = "da_xem_lich_su")
  Boolean daXemLichSu;

  @JoinColumn(name = "nhan_vien_id")
  @ManyToOne
  NhanVien nhanVien;

  @JoinColumn(name = "phien_chat_id")
  @ManyToOne
  PhienChat phienChat;
}
