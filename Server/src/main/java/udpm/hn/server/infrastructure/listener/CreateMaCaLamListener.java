package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.utils.Helper;

public class CreateMaCaLamListener {
    @PrePersist
    public void prePersist(CaLam entity) {
        entity.setMaCaLam(Helper.randomMaALLEntity("MCL"));
    }
}
