package udpm.hn.server.core.admin.hoadon.scheduler;

import jakarta.transaction.Transactional;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.hoadon.repository.ADHoaDonRepository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.LichSuHoaDonRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class HoaDonScheduler {

  ADHoaDonRepository adHoaDonRepository;
  LichSuHoaDonRepository lichSuHoaDonRepository;

  @Scheduled(fixedDelay = 30000) // Chạy 30 giây 1 lần
  @Transactional
  public void autoCompleteDeliveredOrders() {
    // Thời gian hiện tại trừ đi 3 ngày (tính bằng milliseconds)
    long thresholdMillis = System.currentTimeMillis() - (3L * 24 * 60 * 60 * 1000);
    List<EntityLoaiHoaDon> loaiHoaDons =
        java.util.Arrays.asList(EntityLoaiHoaDon.GIAO_HANG, EntityLoaiHoaDon.TRUC_TUYEN);

    List<HoaDon> deliveredOrders =
        adHoaDonRepository.findHoaDonToAutoComplete(
            EntityTrangThaiHoaDon.DA_GIAO_HANG, loaiHoaDons, thresholdMillis);

    if (deliveredOrders.isEmpty()) return;

    log.info(
        "[Hoàn thành đơn hàng] Tìm thấy {} hóa đơn Đã giao hàng quá 3 ngày",
        deliveredOrders.size());

    for (HoaDon hd : deliveredOrders) {
      hd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HOAN_THANH);
      adHoaDonRepository.save(hd);

      LichSuHoaDon lichSu = new LichSuHoaDon();
      lichSu.setHoaDon(hd);
      lichSu.setHanhDong("Đã hoàn thành");
      lichSu.setGhiChu("Hóa đơn đã giao hàng được 3 ngày mà không có khiếu nại");
      lichSu.setTenNguoiThucHien("Hệ thống tự động");
      lichSu.setLoaiNguoiThucHien(EntityLoaiNguoiThucHien.HE_THONG);
      lichSuHoaDonRepository.save(lichSu);
    }
  }
}
