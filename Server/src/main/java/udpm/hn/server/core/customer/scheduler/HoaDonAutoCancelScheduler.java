package udpm.hn.server.core.customer.scheduler;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.LichSuHoaDonRepository;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class HoaDonAutoCancelScheduler {

  HoaDonRepository hoaDonRepository;
  LichSuHoaDonRepository lichSuHoaDonRepository;

  @Scheduled(fixedRate = 60_000)
  public void autoCancelPendingCheckout() {
    try {
      Long deadline = System.currentTimeMillis() - 5 * 60 * 1000L;
      List<HoaDon> pendingList =
          hoaDonRepository.findPendingAutoCancel(EntityTrangThaiHoaDon.TAO_MOI, deadline);

      for (HoaDon hd : pendingList) {
        hd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
        hoaDonRepository.save(hd);

        LichSuHoaDon ls = new LichSuHoaDon();
        ls.setHoaDon(hd);
        ls.setHanhDong("Đã hủy");
        ls.setThoiGianHanhDong(LocalDateTime.now());
        ls.setLoaiNguoiThucHien(EntityLoaiNguoiThucHien.HE_THONG);
        ls.setTenNguoiThucHien("Hệ thống");
        ls.setGhiChu("Tự động huỷ do quá thời gian thanh toán (5 phút)");
        lichSuHoaDonRepository.save(ls);

        log.info(
            "Auto-cancelled pending order: {} (created: {})", hd.getMaHoaDon(), hd.getNgayTao());
      }
    } catch (Exception e) {
      log.error("Auto-cancel scheduler error", e);
    }
  }
}
