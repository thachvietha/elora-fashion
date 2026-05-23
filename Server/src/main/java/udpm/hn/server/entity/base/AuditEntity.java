package udpm.hn.server.entity.base;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.infrastructure.listener.AuditEntityListener;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditEntityListener.class)
public abstract class AuditEntity {

  @Column(name = "ngay_tao", updatable = false)
  private Long ngayTao;

  @Column(name = "nguoi_tao")
  private String nguoiTao;

  @Column(name = "ngay_cap_nhat")
  private Long ngayCapNhat;

  @Column(name = "nguoi_cap_nhat")
  private String nguoiCapNhat;
}
