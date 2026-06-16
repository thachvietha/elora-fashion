package udpm.hn.server.infrastructure.Scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.dotgiamgia.service.ADDotGiamGiaService;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DotGiamGiaScheduler {

    private final ADDotGiamGiaService dotGiamGiaService;

    @Scheduled(cron = "*/5 * * * * *")
    @Transactional
    public void tuDongCapNhatTrangThaiDotGiamGia() {
        LocalDateTime now = LocalDateTime.now();
        log.info("[SCHEDULER DotGiamGia] Cập nhật trạng thái đợt giảm giá lúc: {}", now);
        try {
            dotGiamGiaService.tuDongCapNhatTrangThai();
            log.info("[SCHEDULER DotGiamGia] Cập nhật trạng thái thành công");
        } catch (Exception e) {
            log.error("[SCHEDULER DotGiamGia] Lỗi cập nhật trạng thái: {}", e.getMessage(), e);
        }
    }
}
