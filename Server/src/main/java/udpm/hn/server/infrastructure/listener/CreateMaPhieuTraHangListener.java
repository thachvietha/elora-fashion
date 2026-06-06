package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import udpm.hn.server.entity.PhieuTraHang;
import udpm.hn.server.utils.Helper;

public class CreateMaPhieuTraHangListener {
    @PrePersist
    public void prePersist(PhieuTraHang phieuTraHang){
       phieuTraHang.setMaPhieuTraHang(Helper.randomMaALLEntity("PTH"));
    }
}
