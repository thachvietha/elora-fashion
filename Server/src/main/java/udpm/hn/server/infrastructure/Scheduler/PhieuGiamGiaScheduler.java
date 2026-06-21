// package udpm.hn.server.infrastructure.Scheduler;
//
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.scheduling.annotation.Scheduled;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;
// import udpm.hn.server.core.admin.phieugiamgia.repository.ADPhieuGiamGiaRepository;
// import udpm.hn.server.entity.PhieuGiamGia;
// import udpm.hn.server.entity.PhieuGiamGiaKhachHang;
// import udpm.hn.server.infrastructure.constant.EntityStatus;
// import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;
// import udpm.hn.server.infrastructure.email.AccountEmailService;
// import udpm.hn.server.repository.PhieuGiamGiaKhachHangRepository;
// import udpm.hn.server.repository.PhieuGiamGiaRepository;
//
// import java.time.LocalDateTime;
// import java.util.List;
//
// @Slf4j
// @Component
// @RequiredArgsConstructor
// public class PhieuGiamGiaScheduler {
//
//    private final ADPhieuGiamGiaRepository adPhieuGiamGiaRepository;
//    private final PhieuGiamGiaRepository phieuGiamGiaRepository;
//    private final PhieuGiamGiaKhachHangRepository phieuGiamGiaKhachHangRepository;
//    private final AccountEmailService accountEmailService;
//
//    @Scheduled(cron = "0 * * * * *")
//    @Transactional
//    public void tuDongBatDauPhieuGiamGia() {
//        LocalDateTime now = LocalDateTime.now();
//        log.info("[SCHEDULER] tuDongBatDau chạy lúc: {}", now);
//        List<PhieuGiamGia> danhSach = adPhieuGiamGiaRepository.findPhieuCanBatDau(now);
//        log.info("[SCHEDULER] Tìm thấy {} phiếu cần bắt đầu", danhSach.size());
//        for (PhieuGiamGia phieu : danhSach) {
//            log.info("[SCHEDULER] Xử lý phiếu: {} | batDau={} | trangThai={}",
//                    phieu.getMaPhieuGiamGia(), phieu.getThoiGianBatDau(),
// phieu.getTrangThaiPhieuGiamGia());
//            phieu.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG);
//            phieuGiamGiaRepository.save(phieu);
//            guiMailChoKhachHang(phieu, LoaiMailPGG.BAT_DAU);
//            log.info("[SCHEDULER] Phiếu {} → DANG_AP_DUNG, đã gửi mail",
// phieu.getMaPhieuGiamGia());
//        }
//    }
//
//    @Scheduled(cron = "0 * * * * *")
//    @Transactional
//    public void tuDongHetHanPhieuGiamGia() {
//        LocalDateTime now = LocalDateTime.now();
//        List<PhieuGiamGia> danhSach = adPhieuGiamGiaRepository.findPhieuCanHetHan(now);
//        for (PhieuGiamGia phieu : danhSach) {
//            phieu.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.HET_HAN);
//            phieu.setEntityStatus(EntityStatus.INACTIVE);
//            phieuGiamGiaRepository.save(phieu);
//            guiMailChoKhachHang(phieu, LoaiMailPGG.HET_HAN);
//            log.info("[SCHEDULER] Phiếu {} → HET_HAN", phieu.getMaPhieuGiamGia());
//        }
//    }
//
//    @Scheduled(cron = "0 * * * * *")
//    @Transactional
//    public void tuDongHetLuotPhieuGiamGia() {
//        List<PhieuGiamGia> danhSach = adPhieuGiamGiaRepository.findPhieuCanHetLuot();
//        for (PhieuGiamGia phieu : danhSach) {
//            phieu.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.HET_LUOT);
//            phieu.setEntityStatus(EntityStatus.INACTIVE);
//            phieuGiamGiaRepository.save(phieu);
//            guiMailChoKhachHang(phieu, LoaiMailPGG.HET_LUOT);
//            log.info("[SCHEDULER] Phiếu {} → HET_LUOT", phieu.getMaPhieuGiamGia());
//        }
//    }
//
//    private void guiMailChoKhachHang(PhieuGiamGia phieu, LoaiMailPGG loai) {
//        List<PhieuGiamGiaKhachHang> danhSachKH =
//                phieuGiamGiaKhachHangRepository.findByPhieuGiamGiaId(phieu.getId());
//        for (PhieuGiamGiaKhachHang pggkh : danhSachKH) {
//            if (pggkh.getKhachHang() == null) continue;
//            switch (loai) {
//                case TAO_MOI -> accountEmailService.sendPhieuGiamGiaEmail(pggkh.getKhachHang(),
// phieu);
//                case BAT_DAU ->
// accountEmailService.sendPhieuGiamGiaBatDauEmail(pggkh.getKhachHang(), phieu);
//                case HET_HAN, HET_LUOT ->
// accountEmailService.sendHuyPhieuGiamGiaEmail(pggkh.getKhachHang(), phieu);
//                case DOI_TRANG_THAI ->
// accountEmailService.sendCapNhatPhieuGiamGiaEmail(pggkh.getKhachHang(), phieu);
//            }
//        }
//    }
//
//    public enum LoaiMailPGG {
//        TAO_MOI, BAT_DAU, HET_HAN, HET_LUOT, DOI_TRANG_THAI
//    }
// }
package udpm.hn.server.infrastructure.Scheduler;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.phieugiamgia.repository.ADPhieuGiamGiaRepository;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.entity.PhieuGiamGiaKhachHang;
import udpm.hn.server.infrastructure.constant.EntityDoiTuongApDung;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;
import udpm.hn.server.infrastructure.email.AccountEmailService;
import udpm.hn.server.repository.PhieuGiamGiaKhachHangRepository;
import udpm.hn.server.repository.PhieuGiamGiaRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class PhieuGiamGiaScheduler {

  private final ADPhieuGiamGiaRepository adPhieuGiamGiaRepository;
  private final PhieuGiamGiaRepository phieuGiamGiaRepository;
  private final PhieuGiamGiaKhachHangRepository phieuGiamGiaKhachHangRepository;
  private final AccountEmailService accountEmailService;

  @Scheduled(cron = "0 * * * * *")
  @Transactional
  public void tuDongBatDauPhieuGiamGia() {
    LocalDateTime now = LocalDateTime.now();
    List<PhieuGiamGia> danhSach = adPhieuGiamGiaRepository.findPhieuCanBatDau(now);
    if (danhSach.isEmpty()) {
      return;
    }
    log.info("[SCHEDULER] Tìm thấy {} phiếu cần bắt đầu", danhSach.size());
    for (PhieuGiamGia phieu : danhSach) {
      log.info(
          "[SCHEDULER] Xử lý phiếu: {} | batDau={} | trangThai={}",
          phieu.getMaPhieuGiamGia(),
          phieu.getThoiGianBatDau(),
          phieu.getTrangThaiPhieuGiamGia());
      phieu.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG);
      phieuGiamGiaRepository.save(phieu);
      guiMailChoKhachHang(phieu, LoaiMailPGG.BAT_DAU);
      log.info("[SCHEDULER] Phiếu {} → DANG_AP_DUNG, đã gửi mail", phieu.getMaPhieuGiamGia());
    }
  }

  @Scheduled(cron = "0 * * * * *")
  @Transactional
  public void tuDongHetHanPhieuGiamGia() {
    LocalDateTime now = LocalDateTime.now();
    List<PhieuGiamGia> danhSach = adPhieuGiamGiaRepository.findPhieuCanHetHan(now);
    for (PhieuGiamGia phieu : danhSach) {
      phieu.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.HET_HAN);
      phieu.setTrangThai(EntityStatus.INACTIVE);
      phieuGiamGiaRepository.save(phieu);
      guiMailChoKhachHang(phieu, LoaiMailPGG.HET_HAN);
      log.info("[SCHEDULER] Phiếu {} → HET_HAN", phieu.getMaPhieuGiamGia());
    }
  }

  @Scheduled(cron = "0 * * * * *")
  @Transactional
  public void tuDongHetLuotPhieuGiamGia() {
    List<PhieuGiamGia> danhSach = adPhieuGiamGiaRepository.findPhieuCanHetLuot();
    for (PhieuGiamGia phieu : danhSach) {
      if (phieu.getDoiTuongApDung() == EntityDoiTuongApDung.CA_NHAN) {
        log.info(
            "[SCHEDULER] Bỏ qua tự động hết lượt phiếu cá nhân: {}",
            phieu.getMaPhieuGiamGia());
        continue;
      }
      phieu.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.HET_LUOT);
      phieu.setTrangThai(EntityStatus.INACTIVE);
      phieuGiamGiaRepository.save(phieu);
      guiMailChoKhachHang(phieu, LoaiMailPGG.HET_LUOT);
      log.info("[SCHEDULER] Phiếu {} → HET_LUOT", phieu.getMaPhieuGiamGia());
    }
  }

  private void guiMailChoKhachHang(PhieuGiamGia phieu, LoaiMailPGG loai) {
    List<PhieuGiamGiaKhachHang> danhSachKH =
        phieuGiamGiaKhachHangRepository.findByPhieuGiamGiaId(phieu.getId());
    for (PhieuGiamGiaKhachHang pggkh : danhSachKH) {
      if (pggkh.getKhachHang() == null) continue;
      switch (loai) {
        case TAO_MOI -> accountEmailService.sendPhieuGiamGiaEmail(pggkh.getKhachHang(), phieu);
        case BAT_DAU ->
            accountEmailService.sendPhieuGiamGiaBatDauEmail(pggkh.getKhachHang(), phieu);
        case HET_HAN -> accountEmailService.sendHuyPhieuGiamGiaEmail(pggkh.getKhachHang(), phieu);
        case HET_LUOT ->
            accountEmailService.sendHetLuotPhieuGiamGiaEmail(pggkh.getKhachHang(), phieu);
        case DOI_TRANG_THAI ->
            accountEmailService.sendCapNhatPhieuGiamGiaEmail(pggkh.getKhachHang(), phieu);
      }
    }
  }

  // ✅ Enum giữ lại đầy đủ
  public enum LoaiMailPGG {
    TAO_MOI,
    BAT_DAU,
    HET_HAN,
    HET_LUOT,
    DOI_TRANG_THAI
  }
}
