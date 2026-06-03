package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.utils.Helper;

public class CreateMaKHEntityListener {
  @PrePersist
  public void prePersist(KhachHang entity) {
    entity.setMaKhachHang(Helper.randomMaALLEntity("KH001"));
  }
}
