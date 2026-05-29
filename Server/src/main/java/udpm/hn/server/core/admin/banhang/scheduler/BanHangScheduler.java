package udpm.hn.server.core.admin.banhang.scheduler;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class BanHangScheduler {
    ADBanHangRepository adBanHangRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;
    SanPhamChiTietRepository sanPhamChiTietRepository;

    @Scheduled(cron = "0 50 23 * * ?")
    @Transactional
    public void expireOverdueGiuCho() {
        List<HoaDon> listHoaDonCho = adBanHangRepository.findByTrangThaiHoaDonAndTrangThai(
                EntityTrangThaiHoaDon.TAO_MOI,EntityStatus.ACTIVE
        );
        if (listHoaDonCho.isEmpty())
            return;

        log.info("[Hết hạn  ] Tìm thấy {} hóa đơn chờ", listHoaDonCho.size());
        Map<String,Long>slspHoaDonCho=new HashMap<>();
        for (HoaDon hd : listHoaDonCho) {

            List<HoaDonChiTiet>hoaDonChiTiets=hoaDonChiTietRepository.findByHoaDon(hd);
            if(hoaDonChiTiets.isEmpty()){
                hd.setTrangThai(EntityStatus.INACTIVE);
                adBanHangRepository.save(hd);
            }
            else{
                for (HoaDonChiTiet hdct : hoaDonChiTiets) {
                    slspHoaDonCho.put(hdct.getSanPhamChiTiet().getId(), hdct.getSoLuong());
                }
                for (Map.Entry<String, Long> entry : slspHoaDonCho.entrySet()) {
                    Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(entry.getKey());
                    if (!sanPhamChiTietOptional.isPresent()) {
                        throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm chi tiết");
                    }
                    SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
                    sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + entry.getValue());
                    sanPhamChiTietRepository.save(sanPhamChiTiet);
                }
                hd.setTrangThai(EntityStatus.INACTIVE);
                adBanHangRepository.save(hd);
            }
        }
    }

}
