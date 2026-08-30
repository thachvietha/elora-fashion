package udpm.hn.server.core.admin.giaoca.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.giaoca.model.request.KetCaRequest;
import udpm.hn.server.core.admin.giaoca.model.request.NhanCaRequest;
import udpm.hn.server.core.admin.giaoca.model.response.GiaoCaResponse;
import udpm.hn.server.core.admin.giaoca.service.GiaoCaService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.GiaoCa;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.entity.LichLamViecNhanVien;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.PhanCongChat;
import udpm.hn.server.entity.PhienChat;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.LichLamViecNhanVienRepository;
import udpm.hn.server.repository.LichLamViecRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.PhanCongChatRepository;
import udpm.hn.server.repository.PhienChatRepository;
import udpm.hn.server.repository.TinNhanAnhRepository;
import udpm.hn.server.repository.TinNhanRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class GiaoCaServiceImpl implements GiaoCaService {

  private static final ZoneId STORE_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

  private final GiaoCaRepository giaoCaRepository;
  private final NhanVienRepository nhanVienRepository;
  private final HoaDonRepository hoaDonRepository;
  private final LichLamViecRepository lichLamViecRepository;
  private final LichLamViecNhanVienRepository lichLamViecNhanVienRepository;
  private final PhienChatRepository phienChatRepository;
  private final PhanCongChatRepository phanCongChatRepository;
  private final TinNhanRepository tinNhanRepository;
  private final TinNhanAnhRepository tinNhanAnhRepository;
  private final SimpMessagingTemplate messagingTemplate;

  @Override
  public ResponseObject<GiaoCaResponse> getCurrentGiaoCa(String nhanVienId) {
    Optional<GiaoCa> optionalGiaoCa =
        giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(
            nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);

    GiaoCaResponse response = new GiaoCaResponse();

    Optional<GiaoCa> previousGiaoCa =
        giaoCaRepository.findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(
            EntityTrangThaiGiaoCa.DA_KET_CA);

    if (optionalGiaoCa.isPresent()) {
      // Đang có ca DANG_LAM
      GiaoCa giaoCa = optionalGiaoCa.get();
      HandoverAmounts handoverAmounts =
          calculateExpectedHandoverAmounts(
              previousGiaoCa,
              giaoCa.getThoiGianNhanCa() != null
                  ? giaoCa.getThoiGianNhanCa()
                  : currentDateTime());
      response.setTienMatBanGiaoCaTruoc(handoverAmounts.tienMat());
      response.setTienChuyenKhoanBanGiaoCaTruoc(handoverAmounts.tienChuyenKhoan());
      mapToResponse(giaoCa, response);
      calculateTemporaryRevenue(giaoCa, response);
      response.setTienMatHeThong(calculateTienMatHeThong(giaoCa, response));
    } else {
      // Chưa nhận ca - tìm lịch làm việc hôm nay của nhân viên này
      response.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.CHUA_NHAN);
      HandoverAmounts handoverAmounts =
          calculateExpectedHandoverAmounts(previousGiaoCa, currentDateTime());
      response.setTienMatBanGiaoCaTruoc(handoverAmounts.tienMat());
      response.setTienChuyenKhoanBanGiaoCaTruoc(handoverAmounts.tienChuyenKhoan());

      // Tìm LichLamViec của nhân viên này cho ngày hôm nay
      List<LichLamViec> todaySchedules =
          lichLamViecRepository.findTodaySchedulesByNhanVienId(nhanVienId, currentDate());

      Optional<LichLamViec> selectedSchedule =
          resolveTodaySchedule(todaySchedules, currentTime(), nhanVienId);
      if (selectedSchedule.isPresent()) {
        LichLamViec llv = selectedSchedule.get();
        Optional<GiaoCa> existedGiaoCa =
            giaoCaRepository.findFirstByNhanVien_IdAndLichLamViec_IdOrderByNgayTaoDesc(
                nhanVienId, llv.getId());
        if (existedGiaoCa.isPresent()) {
          mapToResponse(existedGiaoCa.get(), response);
          calculateTemporaryRevenue(existedGiaoCa.get(), response);
          return ResponseObject.successForward(response, "Lấy thông tin giao ca thành công");
        }
        applyScheduleToResponse(llv, response);
      }
    }

    return ResponseObject.successForward(response, "Lấy thông tin giao ca thành công");
  }

  private Optional<LichLamViec> resolveTodaySchedule(
      List<LichLamViec> schedules, LocalTime now, String nhanVienId) {
    if (schedules == null || schedules.isEmpty()) {
      return Optional.empty();
    }

    if (schedules.size() > 1) {
      log.warn(
          "Nhan vien {} co {} lich lam viec trong ngay hom nay, chon ca phu hop theo thoi gian hien tai",
          nhanVienId,
          schedules.size());
    }

    Optional<LichLamViec> activeSchedule =
        schedules.stream()
            .filter(this::hasValidShiftTime)
            .filter(
                schedule -> {
                  LocalTime startTime = schedule.getCaLam().getThoiGianBatDau();
                  LocalTime endTime = schedule.getCaLam().getThoiGianKetThuc();
                  if (!startTime.isAfter(endTime)) {
                    return !now.isBefore(startTime) && !now.isAfter(endTime);
                  } else {
                    return !now.isBefore(startTime) || !now.isAfter(endTime);
                  }
                })
            .findFirst();

    if (activeSchedule.isPresent()) {
      return activeSchedule;
    }

    Optional<LichLamViec> upcomingSchedule =
        schedules.stream()
            .filter(this::hasValidShiftTime)
            .filter(schedule -> schedule.getCaLam().getThoiGianBatDau().isAfter(now))
            .findFirst();

    if (upcomingSchedule.isPresent()) {
      return upcomingSchedule;
    }

    return schedules.stream()
        .filter(schedule -> schedule.getCaLam() != null)
        .reduce((previous, current) -> current)
        .or(() -> schedules.stream().findFirst());
  }

  private boolean hasValidShiftTime(LichLamViec schedule) {
    return schedule.getCaLam() != null
        && schedule.getCaLam().getThoiGianBatDau() != null
        && schedule.getCaLam().getThoiGianKetThuc() != null;
  }

  @Override
  @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
  public ResponseObject<GiaoCaResponse> nhanCa(String nhanVienId, NhanCaRequest request) {
    NhanVien nhanVien =
        nhanVienRepository
            .findById(nhanVienId)
            .orElseThrow(() -> AppException.notFound("Không tìm thấy nhân viên"));

    Optional<GiaoCa> currentGiaoCa =
        giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(
            nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);
    if (currentGiaoCa.isPresent()) {
      throw AppException.badRequest("Bạn đang có một ca làm việc chưa kết thúc!");
    }

    long activeShiftsCount =
        giaoCaRepository.countByTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
    if (activeShiftsCount > 0) {
      throw AppException.badRequest("Cửa hàng đang có ca chưa kết thúc, vui lòng liên hệ quản lý.");
    }

    LocalDateTime now = currentDateTime();
    List<LichLamViec> todaySchedules =
        lichLamViecRepository.findTodaySchedulesByNhanVienId(nhanVienId, now.toLocalDate());
    LichLamViec lichLamViec =
        resolveTodaySchedule(todaySchedules, now.toLocalTime(), nhanVienId)
            .orElseThrow(
                () -> AppException.badRequest("Bạn không có lịch làm việc trong hôm nay."));
    validateCanReceiveSchedule(lichLamViec, now.toLocalTime());

    Optional<GiaoCa> existedGiaoCa =
        giaoCaRepository.findFirstByNhanVien_IdAndLichLamViec_IdOrderByNgayTaoDesc(
            nhanVienId, lichLamViec.getId());
    if (existedGiaoCa.isPresent()) {
      if (existedGiaoCa.get().getTrangThaiGiaoCa() == EntityTrangThaiGiaoCa.DA_KET_CA) {
        throw AppException.badRequest("Ca này đã kết thúc, không thể nhận lại ca.");
      }
      throw AppException.badRequest("Ca này đã được nhận trước đó.");
    }

    Optional<GiaoCa> previousGiaoCa =
        giaoCaRepository.findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(
            EntityTrangThaiGiaoCa.DA_KET_CA);
    HandoverAmounts handoverAmounts =
        calculateExpectedHandoverAmounts(previousGiaoCa, now);
    BigDecimal expectedTienDauCa = handoverAmounts.tienMat();
    BigDecimal expectedTienChuyenKhoanDauCa = handoverAmounts.tienChuyenKhoan();

    if (request.getTienMat() == null || request.getTienMat().compareTo(expectedTienDauCa) != 0) {
      throw AppException.badRequest(
          "Số tiền mặt đầu ca không khớp với số tiền bàn giao từ ca trước.");
    }
    if (request.getTienChuyenKhoan() == null
        || request.getTienChuyenKhoan().compareTo(expectedTienChuyenKhoanDauCa) != 0) {
      throw AppException.badRequest(
          "Số tiền chuyển khoản đầu ca không khớp với số tiền bàn giao từ ca trước.");
    }

    GiaoCa newGiaoCa = new GiaoCa();
    newGiaoCa.setNhanVien(nhanVien);
    newGiaoCa.setLichLamViec(lichLamViec);
    newGiaoCa.setThoiGianNhanCa(now);
    newGiaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
    newGiaoCa.setTienDauCa(request.getTienMat());
    if (previousGiaoCa.isPresent()) {
      newGiaoCa.setGiaoCaTruocId(previousGiaoCa.get().getId());
    }

    giaoCaRepository.save(newGiaoCa);

    GiaoCaResponse response = new GiaoCaResponse();
    mapToResponse(newGiaoCa, response);
    response.setTienMatBanGiaoCaTruoc(expectedTienDauCa);
    response.setTienChuyenKhoanBanGiaoCaTruoc(expectedTienChuyenKhoanDauCa);
    publishShiftChange(nhanVienId);

    return ResponseObject.successForward(response, "Nhận ca thành công");
  }

  private HandoverAmounts calculateExpectedHandoverAmounts(
      Optional<GiaoCa> previousGiaoCa, LocalDateTime receiveTime) {
    BigDecimal previousCash = BigDecimal.ZERO;
    BigDecimal previousTransfer = BigDecimal.ZERO;
    LocalDateTime fromTime = receiveTime.toLocalDate().atStartOfDay();

    if (previousGiaoCa.isPresent()) {
      GiaoCa previous = previousGiaoCa.get();
      previousCash =
          previous.getTienMatBanGiao() != null ? previous.getTienMatBanGiao() : BigDecimal.ZERO;
      previousTransfer =
          previous.getTienChuyenKhoanBanGiao() != null
              ? previous.getTienChuyenKhoanBanGiao()
              : BigDecimal.ZERO;
      if (previous.getThoiGianKetThucCa() != null) {
        // Chỉ tính tiền trong ngày hôm nay: lấy max(đầu ngày, thoiGianKetThucCa ca trước)
        LocalDateTime startOfToday = receiveTime.toLocalDate().atStartOfDay();
        LocalDateTime prevEnd = previous.getThoiGianKetThucCa();
        fromTime = prevEnd.isAfter(startOfToday) ? prevEnd : startOfToday;
      }
    }

    BigDecimal pendingCash =
        hoaDonRepository.sumTienThanhToanByTimeRangeAndHinhThucThucTe(
            fromTime, receiveTime, EntityHinhThucThucTe.TIEN_MAT);
    BigDecimal pendingTransfer =
        hoaDonRepository.sumTienThanhToanByTimeRangeAndHinhThucThucTe(
            fromTime, receiveTime, EntityHinhThucThucTe.CHUYEN_KHOAN);

    return new HandoverAmounts(
        previousCash.add(pendingCash != null ? pendingCash : BigDecimal.ZERO),
        previousTransfer.add(pendingTransfer != null ? pendingTransfer : BigDecimal.ZERO));
  }

  private record HandoverAmounts(BigDecimal tienMat, BigDecimal tienChuyenKhoan) {}

  @Override
  @Transactional
  public ResponseObject<GiaoCaResponse> ketCa(String nhanVienId, KetCaRequest request) {
    GiaoCa giaoCa =
        giaoCaRepository
            .findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM)
            .orElseThrow(() -> AppException.badRequest("Không tìm thấy ca làm việc đang mở."));



    GiaoCaResponse tempRes = new GiaoCaResponse();
    calculateTemporaryRevenue(giaoCa, tempRes);
    BigDecimal tienHoan = tempRes.getTongTienHoan();
    BigDecimal tienMatHeThong = calculateTienMatHeThong(giaoCa, tempRes);

    BigDecimal tongTienChuyenKhoanHeThong = calculateTongTienChuyenKhoanHeThong(giaoCa, tempRes);

    BigDecimal tienMatThucTe =
        request.getTienMatThucTe() != null ? request.getTienMatThucTe() : BigDecimal.ZERO;
    if (tienMatThucTe.compareTo(tienMatHeThong) != 0) {
      throw AppException.badRequest("Số tiền mặt thực tế phải khớp với tiền mặt hệ thống.");
    }

    BigDecimal tienChuyenKhoanThucTe =
        request.getTienChuyenKhoanThucTe() != null
            ? request.getTienChuyenKhoanThucTe()
            : BigDecimal.ZERO;
    if (tienChuyenKhoanThucTe.compareTo(tongTienChuyenKhoanHeThong) != 0) {
      throw AppException.badRequest(
          "Số tiền chuyển khoản thực tế phải khớp với tổng tiền chuyển khoản trên hệ thống.");
    }

    giaoCa.setThoiGianKetThucCa(currentDateTime());
    giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
    giaoCa.setTienMatHeThong(tienMatHeThong);
    giaoCa.setTienMatBanGiao(tienMatThucTe); // Handed over to next shift
    giaoCa.setGhiChu(request.getGhiChu());
    giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
    giaoCa.setTienChuyenKhoanBanGiao(tongTienChuyenKhoanHeThong);
    giaoCa.setSoTienHoan(tienHoan);
    giaoCa.setDaXemKetCa(true);

    giaoCaRepository.save(giaoCa);
    clearEmployeeChatHistoryAtShiftEnd(giaoCa);

    GiaoCaResponse response = new GiaoCaResponse();
    mapToResponse(giaoCa, response);
    response.setDoanhThuTamTinh(tempRes.getDoanhThuTamTinh());
    response.setTongTienMat(tempRes.getTongTienMat());
    response.setTongTienChuyenKhoan(tempRes.getTongTienChuyenKhoan());
    response.setTongTienHoan(tienHoan);
    publishShiftChange(nhanVienId);

    return ResponseObject.successForward(response, "Kết ca thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> forceClose(
      udpm.hn.server.core.admin.giaoca.model.request.ForceCloseRequest request) {
    GiaoCa giaoCa =
        giaoCaRepository
            .findById(request.getGiaoCaId())
            .orElseThrow(() -> AppException.notFound("Không tìm thấy ca làm việc."));

    if (giaoCa.getTrangThaiGiaoCa() != EntityTrangThaiGiaoCa.DANG_LAM) {
      throw AppException.badRequest("Chỉ có thể kết ca bắt buộc với ca đang làm việc.");
    }

    GiaoCaResponse tempRes = new GiaoCaResponse();
    calculateTemporaryRevenue(giaoCa, tempRes);
    BigDecimal tienHoan = tempRes.getTongTienHoan();
    BigDecimal tienMatHeThong = calculateTienMatHeThong(giaoCa, tempRes);
    BigDecimal tongTienChuyenKhoanHeThong = calculateTongTienChuyenKhoanHeThong(giaoCa, tempRes);

    giaoCa.setThoiGianKetThucCa(currentDateTime());
    giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
    giaoCa.setTienMatHeThong(tienMatHeThong);
    giaoCa.setTienMatBanGiao(tienMatHeThong); // Assume no difference for force close
    giaoCa.setGhiChu(request.getLyDo());
    giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
    giaoCa.setTienChuyenKhoanBanGiao(tongTienChuyenKhoanHeThong);
    giaoCa.setSoTienHoan(tienHoan);

    giaoCa.setKetCaBatBuoc(true);
    giaoCa.setDaXemKetCa(false);

    giaoCaRepository.save(giaoCa);
    clearEmployeeChatHistoryAtShiftEnd(giaoCa);
    if (giaoCa.getNhanVien() != null) {
      publishShiftChange(giaoCa.getNhanVien().getId());
    }

    return ResponseObject.successForward(null, "Kết ca ép buộc thành công.");
  }

  private void mapToResponse(GiaoCa giaoCa, GiaoCaResponse response) {
    response.setId(giaoCa.getId());
    response.setThoiGianNhanCa(giaoCa.getThoiGianNhanCa());
    response.setThoiGianKetThucCa(giaoCa.getThoiGianKetThucCa());
    response.setTienDauCa(giaoCa.getTienDauCa());
    response.setTienMatHeThong(giaoCa.getTienMatHeThong());
    response.setGhiChu(giaoCa.getGhiChu());
    response.setTrangThaiGiaoCa(giaoCa.getTrangThaiGiaoCa());
    response.setDaXemKetCa(giaoCa.getDaXemKetCa());
    response.setKetCaBatBuoc(Boolean.TRUE.equals(giaoCa.getKetCaBatBuoc()));
    if (giaoCa.getNhanVien() != null) {
      response.setNhanVienId(giaoCa.getNhanVien().getId());
      response.setHoVaTenNhanVien(giaoCa.getNhanVien().getHoVaTen());
      response.setMaNhanVien(giaoCa.getNhanVien().getMaNhanVien());
    }
    if (giaoCa.getLichLamViec() != null) {
      applyScheduleToResponse(giaoCa.getLichLamViec(), response);
    }
  }

  private void applyScheduleToResponse(LichLamViec lichLamViec, GiaoCaResponse response) {
    response.setLichLamViecId(lichLamViec.getId());
    if (lichLamViec.getCaLam() == null) {
      return;
    }
    LocalDate ngayLamViec =
        lichLamViec.getNgayLamViec() != null ? lichLamViec.getNgayLamViec() : currentDate();
    LocalTime startTime = lichLamViec.getCaLam().getThoiGianBatDau();
    LocalTime endTime = lichLamViec.getCaLam().getThoiGianKetThuc();

    response.setTenCaLam(lichLamViec.getCaLam().getTenCaLam());
    if (startTime == null || endTime == null) {
      return;
    }

    response.setThoiGianBatDauCaLichPhan(LocalDateTime.of(ngayLamViec, startTime));

    if (!startTime.isAfter(endTime)) {
      response.setThoiGianKetThucCaLichPhan(LocalDateTime.of(ngayLamViec, endTime));
    } else {
      // Shift crosses midnight, so end time is on the next day
      response.setThoiGianKetThucCaLichPhan(LocalDateTime.of(ngayLamViec.plusDays(1), endTime));
    }

  }

  private void validateCanReceiveSchedule(LichLamViec lichLamViec, LocalTime now) {
    if (!hasValidShiftTime(lichLamViec)) {
      throw AppException.badRequest("Lịch làm việc chưa có thời gian ca hợp lệ.");
    }
    LocalTime startTime = lichLamViec.getCaLam().getThoiGianBatDau();
    LocalTime endTime = lichLamViec.getCaLam().getThoiGianKetThuc();

    if (!startTime.isAfter(endTime)) {
      // Same day
      if (now.isBefore(startTime)) {
        throw AppException.badRequest("Chưa đến giờ nhận ca.");
      }
      if (!now.isBefore(endTime)) {
        throw AppException.badRequest("Ca này đã hết giờ nhận ca.");
      }
    } else {
      // Crosses midnight
      if (now.isBefore(startTime) && now.isAfter(endTime)) {
        throw AppException.badRequest("Ngoài thời gian nhận ca.");
      }
    }
  }

  private void publishShiftChange(String nhanVienId) {
    // WebSocket chỉ là tín hiệu làm mới. Dữ liệu ca được lấy lại qua API có xác thực để không
    // broadcast doanh thu/thông tin nhân viên cho những người đang subscribe topic chung.
    Runnable publisher =
        () -> {
          Map<String, String> signal = Map.of("type", "GIAO_CA_CHANGED");
          messagingTemplate.convertAndSend("/topic/giao-ca", signal);
          messagingTemplate.convertAndSend("/topic/giao-ca/" + nhanVienId, signal);
        };

    if (org.springframework.transaction.support.TransactionSynchronizationManager
        .isSynchronizationActive()) {
      org.springframework.transaction.support.TransactionSynchronizationManager
          .registerSynchronization(
              new org.springframework.transaction.support.TransactionSynchronization() {
                @Override
                public void afterCommit() {
                  publisher.run();
                }
              });
      return;
    }
    publisher.run();
  }

  @Transactional
  protected void clearEmployeeChatHistoryAtShiftEnd(GiaoCa giaoCa) {
    if (giaoCa.getNhanVien() == null || giaoCa.getThoiGianKetThucCa() == null) {
      return;
    }

    LocalDateTime tuThoiGian =
        giaoCa.getThoiGianNhanCa() != null
            ? giaoCa.getThoiGianNhanCa()
            : giaoCa.getThoiGianKetThucCa();

    deleteChatHistory(
        phanCongChatRepository.findAssignmentsOverlappingShift(
            giaoCa.getNhanVien().getId(), tuThoiGian, giaoCa.getThoiGianKetThucCa()),
        "SHIFT_CHAT_HISTORY_DELETED",
        "SHIFT_CLOSED",
        Map.of(
            "nhanVienId", giaoCa.getNhanVien().getId(),
            "giaoCaId", giaoCa.getId(),
            "closedAt", toEpochMillis(giaoCa.getThoiGianKetThucCa())));
  }

  @Transactional
  protected void clearAdminChatHistoryAtEndOfDay(LocalDate ngayCanXoa) {
    LocalDateTime batDauNgay = ngayCanXoa.atStartOfDay();
    LocalDateTime batDauNgayHomSau = ngayCanXoa.plusDays(1).atStartOfDay();

    List<String> adminChatIds =
        collectChatIdsFromAssignments(
            phanCongChatRepository.findAssignmentsByRoleOverlappingTimeRange(
                "ADMIN", batDauNgay, batDauNgayHomSau));
    List<String> aiChatIds =
        phienChatRepository
            .findByLoaiPhienChatAndThoiGianBatDauGreaterThanEqualAndThoiGianBatDauLessThan(
                udpm.hn.server.infrastructure.constant.EntityLoaiPhienChat.AI,
                batDauNgay,
                batDauNgayHomSau)
            .stream()
            .map(PhienChat::getId)
            .filter(java.util.Objects::nonNull)
            .toList();

    LinkedHashSet<String> phienChatIds = new LinkedHashSet<>();
    phienChatIds.addAll(adminChatIds);
    phienChatIds.addAll(aiChatIds);

    deleteChatHistoryByIds(
        List.copyOf(phienChatIds),
        "ADMIN_AI_CHAT_HISTORY_DELETED",
        "CHAT_HISTORY_DELETED",
        Map.of("role", "ADMIN", "cleanupDate", ngayCanXoa.toString(), "includedAiChats", true));
  }

  private void deleteChatHistory(
      List<PhanCongChat> assignments,
      String clearEventType,
      String statusEventType,
      Map<String, Object> extraPayload) {
    if (assignments == null || assignments.isEmpty()) {
      return;
    }

    deleteChatHistoryByIds(
        collectChatIdsFromAssignments(assignments), clearEventType, statusEventType, extraPayload);
  }

  private List<String> collectChatIdsFromAssignments(List<PhanCongChat> assignments) {
    return assignments.stream()
        .map(PhanCongChat::getPhienChat)
        .filter(java.util.Objects::nonNull)
        .map(PhienChat::getId)
        .filter(java.util.Objects::nonNull)
        .distinct()
        .collect(Collectors.toList());
  }

  private void deleteChatHistoryByIds(
      List<String> phienChatIds,
      String clearEventType,
      String statusEventType,
      Map<String, Object> extraPayload) {
    if (phienChatIds.isEmpty()) {
      return;
    }

    List<String> tinNhanIds =
        tinNhanRepository.findByPhienChatIdIn(phienChatIds).stream()
            .map(tinNhan -> tinNhan.getId())
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toList());
    if (!tinNhanIds.isEmpty()) {
      tinNhanAnhRepository.deleteByTinNhanIdIn(tinNhanIds);
    }

    tinNhanRepository.deleteByPhienChatIdIn(phienChatIds);
    List<PhanCongChat> assignments = phanCongChatRepository.findByPhienChatIdIn(phienChatIds);
    if (!assignments.isEmpty()) {
      phanCongChatRepository.deleteAll(assignments);
    }
    phienChatRepository.deleteByIdIn(phienChatIds);

    for (String phienChatId : phienChatIds) {
      Map<String, Object> notification = new HashMap<>();
      notification.put("type", statusEventType);
      notification.put("phienChatId", phienChatId);
      notification.put("deleted", true);
      notification.putAll(extraPayload);
      messagingTemplate.convertAndSend(
          "/topic/phien-chat/" + phienChatId + "/status", notification);
    }

    Map<String, Object> clearPayload = new HashMap<>(extraPayload);
    clearPayload.put("type", clearEventType);
    clearPayload.put("deletedCount", phienChatIds.size());
    clearPayload.put("phienChatIds", new LinkedHashSet<>(phienChatIds));
    messagingTemplate.convertAndSend("/topic/phien-chat-clear", clearPayload);
  }

  private void calculateTemporaryRevenue(GiaoCa giaoCa, GiaoCaResponse response) {
    if (giaoCa.getId() == null
        || giaoCa.getThoiGianNhanCa() == null
        || giaoCa.getNhanVien() == null) {
      response.setDoanhThuTamTinh(BigDecimal.ZERO);
      response.setTongTienMat(BigDecimal.ZERO);
      response.setTongTienChuyenKhoan(BigDecimal.ZERO);
      response.setTongTienHoan(BigDecimal.ZERO);
      return;
    }

    LocalDateTime tuThoiGian = giaoCa.getThoiGianNhanCa();
    LocalDateTime denThoiGian =
        giaoCa.getThoiGianKetThucCa() != null
            ? giaoCa.getThoiGianKetThucCa()
            : currentDateTime();
    String nhanVienId = giaoCa.getNhanVien().getId();

    BigDecimal tongTienMat =
        hoaDonRepository.sumTienThanhToanByTimeRangeAndHinhThucThucTe(
            tuThoiGian, denThoiGian, EntityHinhThucThucTe.TIEN_MAT);
    BigDecimal tongTienChuyenKhoan =
        hoaDonRepository.sumTienThanhToanByTimeRangeAndHinhThucThucTe(
            tuThoiGian, denThoiGian, EntityHinhThucThucTe.CHUYEN_KHOAN);
            
    long tuThoiGianMillis = tuThoiGian.atZone(STORE_ZONE).toInstant().toEpochMilli();
    long denThoiGianMillis = denThoiGian.atZone(STORE_ZONE).toInstant().toEpochMilli();

    BigDecimal tongTienHoanMat = hoaDonRepository.sumTienHoanPhiByTimeRangeAndHinhThucThucTe(
            tuThoiGianMillis, denThoiGianMillis, EntityHinhThucThucTe.TIEN_MAT);
    tongTienHoanMat = tongTienHoanMat != null ? tongTienHoanMat : BigDecimal.ZERO;
            
    BigDecimal tongTienHoanChuyenKhoan = hoaDonRepository.sumTienHoanPhiByTimeRangeAndHinhThucThucTe(
            tuThoiGianMillis, denThoiGianMillis, EntityHinhThucThucTe.CHUYEN_KHOAN);
    tongTienHoanChuyenKhoan = tongTienHoanChuyenKhoan != null ? tongTienHoanChuyenKhoan : BigDecimal.ZERO;

    BigDecimal tongTienHoan = tongTienHoanMat.add(tongTienHoanChuyenKhoan);

    response.setTongTienMat(tongTienMat != null ? tongTienMat : BigDecimal.ZERO);
    response.setTongTienChuyenKhoan(
        tongTienChuyenKhoan != null ? tongTienChuyenKhoan : BigDecimal.ZERO);
    response.setTongTienHoan(tongTienHoan);
    
    // Set separate refund fields so we can use them in other calculate methods
    response.setTongTienHoanMat(tongTienHoanMat);
    response.setTongTienHoanChuyenKhoan(tongTienHoanChuyenKhoan);

    BigDecimal doanhThuTamTinh =
        response
            .getTongTienMat()
            .add(response.getTongTienChuyenKhoan())
            .subtract(response.getTongTienHoan());
    response.setDoanhThuTamTinh(doanhThuTamTinh);
  }

  private BigDecimal calculateTienMatHeThong(GiaoCa giaoCa, GiaoCaResponse response) {
    BigDecimal tienDauCa =
        giaoCa.getTienDauCa() != null ? giaoCa.getTienDauCa() : BigDecimal.ZERO;
    BigDecimal tongTienMat =
        response.getTongTienMat() != null ? response.getTongTienMat() : BigDecimal.ZERO;
    BigDecimal tongTienHoanMat =
        response.getTongTienHoanMat() != null ? response.getTongTienHoanMat() : BigDecimal.ZERO;
    return tienDauCa.add(tongTienMat).subtract(tongTienHoanMat);
  }

  private BigDecimal calculateTongTienChuyenKhoanHeThong(GiaoCa giaoCa, GiaoCaResponse response) {
    Optional<GiaoCa> previousGiaoCa = giaoCa.getGiaoCaTruocId() != null
        ? giaoCaRepository.findById(giaoCa.getGiaoCaTruocId())
        : Optional.empty();
    HandoverAmounts handoverAmounts = calculateExpectedHandoverAmounts(
        previousGiaoCa,
        giaoCa.getThoiGianNhanCa() != null ? giaoCa.getThoiGianNhanCa() : currentDateTime());
    BigDecimal tienChuyenKhoanDauCa = handoverAmounts.tienChuyenKhoan();
    BigDecimal tongTienChuyenKhoan = response.getTongTienChuyenKhoan() != null ? response.getTongTienChuyenKhoan() : BigDecimal.ZERO;
    BigDecimal tongTienHoanChuyenKhoan = response.getTongTienHoanChuyenKhoan() != null ? response.getTongTienHoanChuyenKhoan() : BigDecimal.ZERO;
    return tienChuyenKhoanDauCa.add(tongTienChuyenKhoan).subtract(tongTienHoanChuyenKhoan);
  }

  private LocalDateTime getScheduledShiftEndTime(GiaoCa giaoCa) {
    if (giaoCa.getLichLamViec() == null || giaoCa.getLichLamViec().getCaLam() == null) {
      return null;
    }

    LocalTime startTime = giaoCa.getLichLamViec().getCaLam().getThoiGianBatDau();
    LocalTime endTime = giaoCa.getLichLamViec().getCaLam().getThoiGianKetThuc();
    if (startTime == null || endTime == null) {
      return null;
    }

    LocalDate workDate =
        giaoCa.getLichLamViec().getNgayLamViec() != null
            ? giaoCa.getLichLamViec().getNgayLamViec()
            : (giaoCa.getThoiGianNhanCa() != null
                ? giaoCa.getThoiGianNhanCa().toLocalDate()
                : currentDate());

    LocalDateTime scheduledEnd = LocalDateTime.of(workDate, endTime);
    if (startTime.isAfter(endTime)) {
      scheduledEnd = scheduledEnd.plusDays(1);
    }
    return scheduledEnd;
  }

  private void closeShiftAutomatically(GiaoCa giaoCa, LocalDateTime closedAt) {
    giaoCa.setThoiGianKetThucCa(closedAt);

    GiaoCaResponse tempRes = new GiaoCaResponse();
    calculateTemporaryRevenue(giaoCa, tempRes);

    BigDecimal tienHoan = tempRes.getTongTienHoan();
    BigDecimal tienMatHeThong = calculateTienMatHeThong(giaoCa, tempRes);
    BigDecimal tongTienChuyenKhoanHeThong = calculateTongTienChuyenKhoanHeThong(giaoCa, tempRes);

    giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
    giaoCa.setTienMatHeThong(tienMatHeThong);
    giaoCa.setTienMatBanGiao(tienMatHeThong);
    giaoCa.setGhiChu("Hệ thống tự động kết ca do hết giờ.");
    giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
    giaoCa.setTienChuyenKhoanBanGiao(tongTienChuyenKhoanHeThong);
    giaoCa.setSoTienHoan(tienHoan);
    giaoCa.setKetCaBatBuoc(true);
    giaoCa.setDaXemKetCa(false);

    giaoCaRepository.save(giaoCa);
    clearEmployeeChatHistoryAtShiftEnd(giaoCa);
    if (giaoCa.getNhanVien() != null) {
      GiaoCaResponse response = new GiaoCaResponse();
      mapToResponse(giaoCa, response);
      response.setTienMatHeThong(tienMatHeThong);
      response.setDoanhThuTamTinh(tempRes.getDoanhThuTamTinh());
      response.setTongTienMat(tempRes.getTongTienMat());
      response.setTongTienChuyenKhoan(tempRes.getTongTienChuyenKhoan());
      response.setTongTienHoan(tienHoan);
      publishShiftChange(giaoCa.getNhanVien().getId());
    }
  }

  @Override
  public udpm.hn.server.core.common.base.PageableObject<
          udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse>
      getLichSuHoatDong(
          udpm.hn.server.core.admin.giaoca.model.request.LichSuHoatDongRequest request) {
    org.springframework.data.domain.Pageable pageable =
        org.springframework.data.domain.PageRequest.of(
            Math.max(request.getPage() - 1, 0),
            request.getSize() > 0
                ? Math.min(request.getSize(), 100)
                : udpm.hn.server.infrastructure.constant.PaginationConstant.DEFAULT_SIZE,
            org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC, "ngayTao")
                .and(
                    org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Direction.DESC, "id")));

    LocalDateTime tuNgay =
        request.getTuNgay() != null
            ? LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(request.getTuNgay()),
                STORE_ZONE)
            : null;
    LocalDateTime denNgay =
        request.getDenNgay() != null
            ? LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(request.getDenNgay()),
                STORE_ZONE)
            : null;

    org.springframework.data.domain.Page<GiaoCa> page =
        giaoCaRepository.findLichSuHoatDong(
            request.getKeyword(), tuNgay, denNgay, request.getTrangThai(), pageable);

    org.springframework.data.domain.Page<
            udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse>
        responsePage =
            page.map(
                giaoCa -> {
                  udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse res =
                      new udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse();
                  res.setGiaoCaId(giaoCa.getId());
                  if (giaoCa.getNhanVien() != null) {
                    res.setTenNhanVien(giaoCa.getNhanVien().getHoVaTen());
                    res.setMaNhanVien(giaoCa.getNhanVien().getMaNhanVien());
                    res.setAnhNhanVien(giaoCa.getNhanVien().getAnhNhanVien());
                  }
                  if (giaoCa.getLichLamViec() != null
                      && giaoCa.getLichLamViec().getCaLam() != null) {
                    udpm.hn.server.entity.CaLam cl = giaoCa.getLichLamViec().getCaLam();
                    res.setTenCaLam(cl.getTenCaLam());
                    if (cl.getThoiGianBatDau() != null && cl.getThoiGianKetThuc() != null) {
                      String timeString =
                          String.format(
                              "%s (%s - %s)",
                              cl.getTenCaLam(),
                              cl.getThoiGianBatDau(),
                              cl.getThoiGianKetThuc());
                      res.setThoiGianCaLam(timeString);
                    } else {
                      res.setThoiGianCaLam(cl.getTenCaLam() + " (Chưa cấu hình giờ)");
                    }

                    // Calculate lateness and early departure
                    if (giaoCa.getThoiGianNhanCa() != null && cl.getThoiGianBatDau() != null) {
                      LocalDate workDate =
                          giaoCa.getLichLamViec().getNgayLamViec() != null
                              ? giaoCa.getLichLamViec().getNgayLamViec()
                              : giaoCa.getThoiGianNhanCa().toLocalDate();
                      LocalDateTime scheduledStart =
                          LocalDateTime.of(workDate, cl.getThoiGianBatDau());
                      long lateMinutes =
                          java.time.Duration.between(scheduledStart, giaoCa.getThoiGianNhanCa())
                              .toMinutes();
                      res.setSoPhutDiMuon(lateMinutes > 0 ? (int) lateMinutes : 0);
                    }
                    if (giaoCa.getThoiGianKetThucCa() != null && cl.getThoiGianKetThuc() != null) {
                      LocalDateTime scheduledEnd = getScheduledShiftEndTime(giaoCa);
                      if (scheduledEnd != null) {
                        long earlyMinutes =
                            java.time.Duration.between(
                                    giaoCa.getThoiGianKetThucCa(), scheduledEnd)
                                .toMinutes();
                        res.setSoPhutRaSom(earlyMinutes > 0 ? (int) earlyMinutes : 0);
                      }
                    }
                  } else {
                    res.setTenCaLam("Ca Tự Do");
                    res.setThoiGianCaLam("Ca Tự Do");
                  }

                  res.setThoiGianVaoCa(giaoCa.getThoiGianNhanCa());
                  res.setThoiGianRaCa(giaoCa.getThoiGianKetThucCa());

                  res.setTienMatDauCa(giaoCa.getTienDauCa());
                  BigDecimal tienChuyenKhoanDauCa = BigDecimal.ZERO;
                  if (giaoCa.getGiaoCaTruocId() != null) {
                      Optional<GiaoCa> previousGiaoCa = giaoCaRepository.findById(giaoCa.getGiaoCaTruocId());
                      HandoverAmounts amounts = calculateExpectedHandoverAmounts(previousGiaoCa, giaoCa.getThoiGianNhanCa() != null ? giaoCa.getThoiGianNhanCa() : currentDateTime());
                      tienChuyenKhoanDauCa = amounts.tienChuyenKhoan();
                  } else {
                      HandoverAmounts amounts = calculateExpectedHandoverAmounts(Optional.empty(), giaoCa.getThoiGianNhanCa() != null ? giaoCa.getThoiGianNhanCa() : currentDateTime());
                      tienChuyenKhoanDauCa = amounts.tienChuyenKhoan();
                  }
                  res.setTienChuyenKhoanDauCa(tienChuyenKhoanDauCa);

                  GiaoCaResponse tempRes = new GiaoCaResponse();
                  if (giaoCa.getTrangThaiGiaoCa() == EntityTrangThaiGiaoCa.DA_KET_CA
                      && giaoCa.getTongTien() != null) {
                    applyStoredRevenue(giaoCa, tempRes, tienChuyenKhoanDauCa);
                  } else {
                    calculateTemporaryRevenue(giaoCa, tempRes);
                  }

                  res.setTongDoanhThu(tempRes.getDoanhThuTamTinh());
                  res.setTienMat(tempRes.getTongTienMat());
                  res.setTienChuyenKhoan(tempRes.getTongTienChuyenKhoan());

                  res.setTienMatKetCa(giaoCa.getTienMatBanGiao());
                  res.setTienChuyenKhoanKetCa(giaoCa.getTienChuyenKhoanBanGiao());

                  res.setTrangThai(giaoCa.getTrangThaiGiaoCa());
                  res.setGhiChu(giaoCa.getGhiChu());

                  return res;
                });

    return new udpm.hn.server.core.common.base.PageableObject<>(responsePage);
  }

  @Scheduled(fixedDelay = 60000)
  @Transactional
  public void autoKetCaJob() {
    List<GiaoCa> activeShifts =
        giaoCaRepository.findByTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
    LocalDateTime now = currentDateTime();
    for (GiaoCa giaoCa : activeShifts) {
      LocalDateTime scheduledEnd = getScheduledShiftEndTime(giaoCa);
      if (scheduledEnd != null && !now.isBefore(scheduledEnd)) {
        log.info("Auto closing expired shift: {}", giaoCa.getId());
        closeShiftAutomatically(giaoCa, scheduledEnd);
      }
    }

    // Handle missed shifts (KHONG_NHAN_CA)
    LocalDate today = now.toLocalDate();
    List<LichLamViecNhanVien> unreceivedSchedules =
        lichLamViecNhanVienRepository.findUnreceivedSchedules(today.minusDays(1), today);
    for (LichLamViecNhanVien llvnv : unreceivedSchedules) {
      LichLamViec lich = llvnv.getLichLamViec();
      if (lich == null || lich.getCaLam() == null || lich.getNgayLamViec() == null) continue;

      LocalTime endTime = lich.getCaLam().getThoiGianKetThuc();
      LocalTime startTime = lich.getCaLam().getThoiGianBatDau();
      if (startTime == null || endTime == null) continue;
      LocalDateTime scheduledEnd = LocalDateTime.of(lich.getNgayLamViec(), endTime);
      if (startTime.isAfter(endTime)) {
        scheduledEnd = scheduledEnd.plusDays(1);
      }

      if (!now.isBefore(scheduledEnd)) {
        // The shift time has passed and they didn't receive it. Mark as KHONG_NHAN_CA
        GiaoCa missedGiaoCa = new GiaoCa();
        missedGiaoCa.setNhanVien(llvnv.getNhanVien());
        missedGiaoCa.setLichLamViec(lich);
        missedGiaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.KHONG_NHAN_CA);
        missedGiaoCa.setGhiChu("Không nhận ca");
        missedGiaoCa.setThoiGianNhanCa(null);
        missedGiaoCa.setThoiGianKetThucCa(scheduledEnd);

        // Tiền mặt bàn giao and others remain null or 0
        giaoCaRepository.save(missedGiaoCa);
        log.info(
            "Created missed shift record (KHONG_NHAN_CA) for NhanVien {} on Schedule {}",
            llvnv.getNhanVien().getId(),
            lich.getId());
      }
    }
  }

  @Scheduled(cron = "0 59 23 * * *", zone = "Asia/Ho_Chi_Minh")
  @Transactional
  public void autoClearAdminChatHistoryJob() {
    clearAdminChatHistoryAtEndOfDay(currentDate());
  }

  @Override
  public ResponseObject<?> getChuaXemKetCa(String nhanVienId) {
    java.util.List<GiaoCa> listGiaoCa =
        giaoCaRepository.findChuaXemKetCa(nhanVienId, EntityTrangThaiGiaoCa.DA_KET_CA);
    if (listGiaoCa.isEmpty()) {
      return ResponseObject.successForward(null, "Không có ca cần xem");
    }

    GiaoCa giaoCa = listGiaoCa.get(0);
    GiaoCaResponse response = new GiaoCaResponse();
    mapToResponse(giaoCa, response);

    Optional<GiaoCa> previousGiaoCa = giaoCa.getGiaoCaTruocId() != null
        ? giaoCaRepository.findById(giaoCa.getGiaoCaTruocId())
        : Optional.empty();
    HandoverAmounts handoverAmounts = calculateExpectedHandoverAmounts(
        previousGiaoCa,
        giaoCa.getThoiGianNhanCa() != null ? giaoCa.getThoiGianNhanCa() : currentDateTime());
    BigDecimal tienChuyenKhoanDauCa = handoverAmounts.tienChuyenKhoan();

    applyStoredRevenue(giaoCa, response, tienChuyenKhoanDauCa);

    return ResponseObject.successForward(response, "Có ca chưa xem tổng kết");
  }

  @Override
  @Transactional
  public ResponseObject<?> xacNhanDaXemKetCa(String giaoCaId, String nhanVienId) {
    GiaoCa giaoCa =
        giaoCaRepository
            .findByIdAndNhanVien_Id(giaoCaId, nhanVienId)
            .orElseThrow(() -> AppException.forbidden("Bạn không có quyền xác nhận ca này."));
    if (giaoCa.getTrangThaiGiaoCa() != EntityTrangThaiGiaoCa.DA_KET_CA) {
      throw AppException.badRequest("Chỉ có thể xác nhận ca đã kết thúc.");
    }
    giaoCa.setDaXemKetCa(true);
    giaoCaRepository.save(giaoCa);
    return ResponseObject.successForward(null, "Đã xác nhận xem tổng kết ca");
  }

  private long toEpochMillis(LocalDateTime value) {
    return value.atZone(STORE_ZONE).toInstant().toEpochMilli();
  }

  private void applyStoredRevenue(GiaoCa giaoCa, GiaoCaResponse response, BigDecimal tienChuyenKhoanDauCa) {
    BigDecimal doanhThu =
        giaoCa.getTongTien() != null ? giaoCa.getTongTien() : BigDecimal.ZERO;
    BigDecimal totalChuyenKhoan =
        giaoCa.getTienChuyenKhoanBanGiao() != null
            ? giaoCa.getTienChuyenKhoanBanGiao()
            : BigDecimal.ZERO;
    BigDecimal tienChuyenKhoanShift = totalChuyenKhoan.subtract(tienChuyenKhoanDauCa != null ? tienChuyenKhoanDauCa : BigDecimal.ZERO);
    BigDecimal tienHoan =
        giaoCa.getSoTienHoan() != null ? giaoCa.getSoTienHoan() : BigDecimal.ZERO;

    response.setDoanhThuTamTinh(doanhThu);
    response.setTongTienChuyenKhoan(tienChuyenKhoanShift);
    response.setTongTienHoan(tienHoan);
    response.setTongTienMat(doanhThu.subtract(tienChuyenKhoanShift).add(tienHoan));
    response.setTienMatHeThong(
        giaoCa.getTienMatHeThong() != null ? giaoCa.getTienMatHeThong() : BigDecimal.ZERO);
  }

  private LocalDateTime currentDateTime() {
    return LocalDateTime.now(STORE_ZONE);
  }

  private LocalDate currentDate() {
    return LocalDate.now(STORE_ZONE);
  }

  private LocalTime currentTime() {
    return LocalTime.now(STORE_ZONE);
  }
}
