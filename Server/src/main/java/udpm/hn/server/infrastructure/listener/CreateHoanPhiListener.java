package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.infrastructure.constant.EntityDaDoiDiaChi;
import udpm.hn.server.infrastructure.constant.EntityDaHoanPhi;
import udpm.hn.server.utils.Helper;

public class CreateHoanPhiListener {
  @PrePersist
  public void prePersist(HoaDon hoaDon) {
    hoaDon.setMaHoaDon(Helper.randomMaALLEntity("HD"));
    hoaDon.setDaHoanPhi(EntityDaHoanPhi.CHUA_HOAN_PHI);
    hoaDon.setDaDoiDiaChi(EntityDaDoiDiaChi.CHUA_DOI);
  }
}
