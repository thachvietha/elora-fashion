package udpm.hn.server.infrastructure.listener;

import jakarta.persistence.PrePersist;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.utils.Helper;

public class CreateMaHoaDonChiTietListener {
    @PrePersist
    public void prePersist(HoaDonChiTiet hoaDonChiTiet){
        hoaDonChiTiet.setMaHoaDonChiTiet(Helper.randomMaALLEntity("HDCT"));

    }
}
