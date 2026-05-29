package udpm.hn.server.core.admin.banhang.repository;

import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.HoaDonRepository;

import java.util.List;

public interface ADBanHangRepository extends HoaDonRepository {
    Long countByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon trangThaiHoaDon,EntityStatus entityStatus);
    List<HoaDon>findByTrangThaiHoaDon(EntityTrangThaiHoaDon trangThaiHoaDon);
    List<HoaDon>findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon trangThaiHoaDon, EntityStatus trangThai);

}
