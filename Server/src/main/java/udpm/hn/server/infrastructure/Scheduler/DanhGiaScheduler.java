package udpm.hn.server.infrastructure.Scheduler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.entity.DanhGia;
import udpm.hn.server.infrastructure.constant.TrangThaiDanhGia;
import udpm.hn.server.repository.DanhGiaRepository;
import udpm.hn.server.repository.SanPhamRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class DanhGiaScheduler {

  private final DanhGiaRepository danhGiaRepository;
  private final SanPhamRepository sanPhamRepository;

  @Scheduled(cron = "0 0 3 * * *")
  @Transactional
  public void autoDeleteHiddenReviews() {
    log.info("[SCHEDULER DanhGia] Bắt đầu xoá đánh giá AN (SPAM/BAD)");

    try {
      List<DanhGia> hiddenReviews =
          danhGiaRepository.findByTrangThaiDanhGia(TrangThaiDanhGia.AN);

      if (hiddenReviews.isEmpty()) {
        log.info("[SCHEDULER DanhGia] Không có đánh giá AN nào để xoá");
        return;
      }

      Set<String> sanPhamIds =
          hiddenReviews.stream()
              .map(dg -> dg.getSanPham().getId())
              .collect(Collectors.toSet());

      danhGiaRepository.deleteAll(hiddenReviews);
      log.info(
          "[SCHEDULER DanhGia] Đã xoá {} đánh giá AN, cập nhật lại điểm cho {} sản phẩm",
          hiddenReviews.size(),
          sanPhamIds.size());

      for (String sanPhamId : sanPhamIds) {
        capNhatDiemSanPham(sanPhamId);
      }

    } catch (Exception e) {
      log.error("[SCHEDULER DanhGia] Lỗi xoá đánh giá AN: {}", e.getMessage(), e);
    }
  }

  private void capNhatDiemSanPham(String sanPhamId) {
    Object[] stats = danhGiaRepository.getThongKeBySanPhamId(sanPhamId);

    Double avgDouble = null;
    Long count = 0L;
    if (stats != null && stats.length >= 2) {
      avgDouble = (Double) stats[0];
      count = (Long) stats[1];
    }

    BigDecimal diem =
        avgDouble != null
            ? BigDecimal.valueOf(avgDouble).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
    int soLuong = count != null ? count.intValue() : 0;

    sanPhamRepository
        .findById(sanPhamId)
        .ifPresent(
            sp -> {
              sp.setDiemTrungBinh(diem);
              sp.setSoLuongDanhGia(soLuong);
              sanPhamRepository.save(sp);
            });
  }
}
