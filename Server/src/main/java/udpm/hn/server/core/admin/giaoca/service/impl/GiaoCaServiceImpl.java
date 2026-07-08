package udpm.hn.server.core.admin.giaoca.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.giaoca.model.request.KetCaRequest;
import udpm.hn.server.core.admin.giaoca.model.request.NhanCaRequest;
import udpm.hn.server.core.admin.giaoca.model.response.GiaoCaResponse;
import udpm.hn.server.core.admin.giaoca.service.GiaoCaService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.GiaoCa;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.PhanCongChat;
import udpm.hn.server.entity.PhienChat;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhienChat;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.repository.LichLamViecRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.LichLamViecNhanVienRepository;
import udpm.hn.server.repository.PhanCongChatRepository;
import udpm.hn.server.repository.PhienChatRepository;
import udpm.hn.server.entity.LichLamViecNhanVien;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GiaoCaServiceImpl implements GiaoCaService {

    private final GiaoCaRepository giaoCaRepository;
    private final NhanVienRepository nhanVienRepository;
    private final HoaDonRepository hoaDonRepository;
    private final LichLamViecRepository lichLamViecRepository;
    private final LichLamViecNhanVienRepository lichLamViecNhanVienRepository;
    private final PhienChatRepository phienChatRepository;
    private final PhanCongChatRepository phanCongChatRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public ResponseObject<GiaoCaResponse> getCurrentGiaoCa(String nhanVienId) {
        Optional<GiaoCa> optionalGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);
        
        GiaoCaResponse response = new GiaoCaResponse();
        
        // Find expected tienMatBanGiao from previous shift
        Optional<GiaoCa> previousGiaoCa = giaoCaRepository.findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(EntityTrangThaiGiaoCa.DA_KET_CA);
        if (previousGiaoCa.isPresent()) {
            response.setTienMatBanGiaoCaTruoc(previousGiaoCa.get().getTienMatBanGiao() != null ? previousGiaoCa.get().getTienMatBanGiao() : BigDecimal.ZERO);
            response.setTienChuyenKhoanBanGiaoCaTruoc(previousGiaoCa.get().getTienChuyenKhoanBanGiao() != null ? previousGiaoCa.get().getTienChuyenKhoanBanGiao() : BigDecimal.ZERO);
        } else {
            response.setTienMatBanGiaoCaTruoc(BigDecimal.ZERO);
            response.setTienChuyenKhoanBanGiaoCaTruoc(BigDecimal.ZERO);
        }

        if (optionalGiaoCa.isPresent()) {
            // Đang có ca DANG_LAM
            GiaoCa giaoCa = optionalGiaoCa.get();
            mapToResponse(giaoCa, response);
            calculateTemporaryRevenue(giaoCa, response);
            response.setTienMatHeThong(calculateTienMatHeThong(giaoCa, response));
        } else {
            // Chưa nhận ca - tìm lịch làm việc hôm nay của nhân viên này
            response.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.CHUA_NHAN);
            
            // Tìm LichLamViec của nhân viên này cho ngày hôm nay
            List<LichLamViec> todaySchedules = lichLamViecRepository
                    .findTodaySchedulesByNhanVienId(nhanVienId, LocalDate.now());
            
            Optional<LichLamViec> selectedSchedule = resolveTodaySchedule(todaySchedules, LocalTime.now(), nhanVienId);
            if (selectedSchedule.isPresent()) {
                LichLamViec llv = selectedSchedule.get();
                Optional<GiaoCa> existedGiaoCa = giaoCaRepository
                        .findFirstByNhanVien_IdAndLichLamViec_IdOrderByNgayTaoDesc(nhanVienId, llv.getId());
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

    private Optional<LichLamViec> resolveTodaySchedule(List<LichLamViec> schedules, LocalTime now, String nhanVienId) {
        if (schedules == null || schedules.isEmpty()) {
            return Optional.empty();
        }

        if (schedules.size() > 1) {
            log.warn("Nhan vien {} co {} lich lam viec trong ngay hom nay, chon ca phu hop theo thoi gian hien tai",
                    nhanVienId, schedules.size());
        }

        Optional<LichLamViec> activeSchedule = schedules.stream()
                .filter(this::hasValidShiftTime)
                .filter(schedule -> {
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

        Optional<LichLamViec> upcomingSchedule = schedules.stream()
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
    public ResponseObject<GiaoCaResponse> nhanCa(String nhanVienId, NhanCaRequest request) {
        NhanVien nhanVien = nhanVienRepository.findById(nhanVienId)
                .orElseThrow(() -> AppException.notFound("Không tìm thấy nhân viên"));

        Optional<GiaoCa> currentGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);
        if (currentGiaoCa.isPresent()) {
            throw AppException.badRequest("Bạn đang có một ca làm việc chưa kết thúc!");
        }

        long activeShiftsCount = giaoCaRepository.countByTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
        if (activeShiftsCount > 0) {
            throw AppException.badRequest("Cửa hàng đang có ca chưa kết thúc, vui lòng liên hệ quản lý.");
        }

        List<LichLamViec> todaySchedules = lichLamViecRepository
                .findTodaySchedulesByNhanVienId(nhanVienId, LocalDate.now());
        LichLamViec lichLamViec = resolveTodaySchedule(todaySchedules, LocalTime.now(), nhanVienId)
                .orElseThrow(() -> AppException.badRequest("Bạn không có lịch làm việc trong hôm nay."));
        validateCanReceiveSchedule(lichLamViec, LocalTime.now());

        Optional<GiaoCa> existedGiaoCa = giaoCaRepository
                .findFirstByNhanVien_IdAndLichLamViec_IdOrderByNgayTaoDesc(nhanVienId, lichLamViec.getId());
        if (existedGiaoCa.isPresent()) {
            if (existedGiaoCa.get().getTrangThaiGiaoCa() == EntityTrangThaiGiaoCa.DA_KET_CA) {
                throw AppException.badRequest("Ca này đã kết thúc, không thể nhận lại ca.");
            }
            throw AppException.badRequest("Ca này đã được nhận trước đó.");
        }

        BigDecimal expectedTienDauCa = BigDecimal.ZERO;
        BigDecimal expectedTienChuyenKhoanDauCa = BigDecimal.ZERO;
        Optional<GiaoCa> previousGiaoCa = giaoCaRepository.findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(EntityTrangThaiGiaoCa.DA_KET_CA);
        if (previousGiaoCa.isPresent()) {
            expectedTienDauCa = previousGiaoCa.get().getTienMatBanGiao() != null ? previousGiaoCa.get().getTienMatBanGiao() : BigDecimal.ZERO;
            expectedTienChuyenKhoanDauCa = previousGiaoCa.get().getTienChuyenKhoanBanGiao() != null ? previousGiaoCa.get().getTienChuyenKhoanBanGiao() : BigDecimal.ZERO;
        }

        if (request.getTienMat() == null || request.getTienMat().compareTo(expectedTienDauCa) != 0) {
            throw AppException.badRequest("Số tiền mặt đầu ca không khớp với số tiền bàn giao từ ca trước.");
        }
        if (request.getTienChuyenKhoan() == null || request.getTienChuyenKhoan().compareTo(expectedTienChuyenKhoanDauCa) != 0) {
            throw AppException.badRequest("Số tiền chuyển khoản đầu ca không khớp với số tiền bàn giao từ ca trước.");
        }

        GiaoCa newGiaoCa = new GiaoCa();
        newGiaoCa.setNhanVien(nhanVien);
        newGiaoCa.setLichLamViec(lichLamViec);
        newGiaoCa.setThoiGianNhanCa(LocalDateTime.now());
        newGiaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
        newGiaoCa.setTienDauCa(request.getTienMat());
        if (previousGiaoCa.isPresent()) {
            newGiaoCa.setGiaoCaTruocId(previousGiaoCa.get().getId());
        }

        giaoCaRepository.save(newGiaoCa);

        GiaoCaResponse response = new GiaoCaResponse();
        mapToResponse(newGiaoCa, response);
        response.setTienMatBanGiaoCaTruoc(expectedTienDauCa);
        publishShiftChange(nhanVienId, response);

        return ResponseObject.successForward(response, "Nhận ca thành công");
    }

    @Override
    public ResponseObject<GiaoCaResponse> ketCa(String nhanVienId, KetCaRequest request) {
        GiaoCa giaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM)
                .orElseThrow(() -> AppException.badRequest("Không tìm thấy ca làm việc đang mở."));

        long pendingBills = hoaDonRepository.countPendingBillsByGiaoCaId(giaoCa.getId(), EntityTrangThaiHoaDon.TAO_MOI);
        if (pendingBills > 0) {
            throw AppException.badRequest("Không thể kết ca. Còn " + pendingBills + " hóa đơn đang chờ thanh toán.");
        }

        GiaoCaResponse tempRes = new GiaoCaResponse();
        calculateTemporaryRevenue(giaoCa, tempRes);
        BigDecimal tienHoan = tempRes.getTongTienHoan();
        BigDecimal tienMatHeThong = calculateTienMatHeThong(giaoCa, tempRes);

        BigDecimal tienMatThucTe = request.getTienMatThucTe() != null ? request.getTienMatThucTe() : BigDecimal.ZERO;
        if (tienMatThucTe.compareTo(tienMatHeThong) != 0) {
            throw AppException.badRequest("Số tiền mặt thực tế phải khớp với tiền mặt hệ thống.");
        }

        BigDecimal tienChuyenKhoanThucTe = request.getTienChuyenKhoanThucTe() != null ? request.getTienChuyenKhoanThucTe() : BigDecimal.ZERO;
        if (tienChuyenKhoanThucTe.compareTo(tempRes.getTongTienChuyenKhoan()) != 0) {
            throw AppException.badRequest("Số tiền chuyển khoản thực tế phải khớp với tổng tiền chuyển khoản trong ca.");
        }

        giaoCa.setThoiGianKetThucCa(LocalDateTime.now());
        giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
        giaoCa.setTienMatHeThong(tienMatHeThong);
        giaoCa.setTienMatBanGiao(tienMatThucTe); // Handed over to next shift
        giaoCa.setGhiChu(request.getGhiChu());
        giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
        giaoCa.setTienChuyenKhoanBanGiao(tempRes.getTongTienChuyenKhoan());
        giaoCa.setSoTienHoan(tienHoan);

        giaoCaRepository.save(giaoCa);
        clearOpenChatSessionsAtShiftEnd(giaoCa.getThoiGianKetThucCa());

        GiaoCaResponse response = new GiaoCaResponse();
        mapToResponse(giaoCa, response);
        publishShiftChange(nhanVienId, response);

        return ResponseObject.successForward(response, "Kết ca thành công");
    }

    @Override
    public ResponseObject<?> forceClose(udpm.hn.server.core.admin.giaoca.model.request.ForceCloseRequest request) {
        GiaoCa giaoCa = giaoCaRepository.findById(request.getGiaoCaId())
                .orElseThrow(() -> AppException.notFound("Không tìm thấy ca làm việc."));
        
        if (giaoCa.getTrangThaiGiaoCa() == EntityTrangThaiGiaoCa.DA_KET_CA) {
            throw AppException.badRequest("Ca làm việc đã kết thúc.");
        }

        GiaoCaResponse tempRes = new GiaoCaResponse();
        calculateTemporaryRevenue(giaoCa, tempRes);
        BigDecimal tienHoan = tempRes.getTongTienHoan();
        BigDecimal tienMatHeThong = calculateTienMatHeThong(giaoCa, tempRes);

        giaoCa.setThoiGianKetThucCa(LocalDateTime.now());
        giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
        giaoCa.setTienMatHeThong(tienMatHeThong);
        giaoCa.setTienMatBanGiao(tienMatHeThong); // Assume no difference for force close
        giaoCa.setGhiChu("Kết ca ép buộc bởi Admin.");
        giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
        giaoCa.setTienChuyenKhoanBanGiao(tempRes.getTongTienChuyenKhoan());
        giaoCa.setSoTienHoan(tienHoan);
        
        // Lưu thông tin Force Close Audit
        giaoCa.setForceClosed(true);
        giaoCa.setForceClosedAt(LocalDateTime.now());
        giaoCa.setForceClosedBy(udpm.hn.server.utils.Helper.getIdUser());
        giaoCa.setForceCloseReason(request.getLyDo());

        giaoCaRepository.save(giaoCa);
        clearOpenChatSessionsAtShiftEnd(giaoCa.getThoiGianKetThucCa());
        if (giaoCa.getNhanVien() != null) {
            publishShiftChange(giaoCa.getNhanVien().getId(), null);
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
        LocalDate ngayLamViec = lichLamViec.getNgayLamViec() != null ? lichLamViec.getNgayLamViec() : LocalDate.now();
        LocalTime startTime = lichLamViec.getCaLam().getThoiGianBatDau();
        LocalTime endTime = lichLamViec.getCaLam().getThoiGianKetThuc();
        
        response.setThoiGianBatDauCaLichPhan(LocalDateTime.of(ngayLamViec, startTime));
        
        if (!startTime.isAfter(endTime)) {
            response.setThoiGianKetThucCaLichPhan(LocalDateTime.of(ngayLamViec, endTime));
        } else {
            // Shift crosses midnight, so end time is on the next day
            response.setThoiGianKetThucCaLichPhan(LocalDateTime.of(ngayLamViec.plusDays(1), endTime));
        }
        
        response.setTenCaLam(lichLamViec.getCaLam().getTenCaLam());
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

    private void publishShiftChange(String nhanVienId, GiaoCaResponse response) {
        messagingTemplate.convertAndSend("/topic/giao-ca", response);
        messagingTemplate.convertAndSend("/topic/giao-ca/" + nhanVienId, response);
    }

    private void clearOpenChatSessionsAtShiftEnd(LocalDateTime closedAt) {
        List<PhienChat> openChats = phienChatRepository.findByTrangThaiPhienChatIn(List.of(
                EntityTrangThaiPhienChat.DANG_HOAT_DONG,
                EntityTrangThaiPhienChat.DANG_CHO
        ));
        if (openChats.isEmpty()) {
            return;
        }

        long lastActivity = System.currentTimeMillis();
        for (PhienChat phienChat : openChats) {
            phienChat.setTrangThaiPhienChat(EntityTrangThaiPhienChat.DA_DONG);
            phienChat.setThoiGianKetThuc(closedAt);
            phienChat.setLanCuoiHoatDong(lastActivity);
        }
        phienChatRepository.saveAll(openChats);

        List<String> phienChatIds = openChats.stream().map(PhienChat::getId).collect(Collectors.toList());
        List<PhanCongChat> assignments = phanCongChatRepository.findByPhienChatIdIn(phienChatIds);
        if (!assignments.isEmpty()) {
            phanCongChatRepository.deleteAll(assignments);
        }

        for (String phienChatId : phienChatIds) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "SHIFT_CLOSED");
            notification.put("phienChatId", phienChatId);
            notification.put("trangThaiPhienChat", EntityTrangThaiPhienChat.DA_DONG);
            messagingTemplate.convertAndSend("/topic/phien-chat/" + phienChatId + "/status", notification);
        }
        messagingTemplate.convertAndSend("/topic/phien-chat-clear", Map.of("type", "SHIFT_CLOSED", "closedCount", openChats.size()));
    }

    private void calculateTemporaryRevenue(GiaoCa giaoCa, GiaoCaResponse response) {
        if (giaoCa.getId() == null) {
            response.setDoanhThuTamTinh(BigDecimal.ZERO);
            response.setTongTienMat(BigDecimal.ZERO);
            response.setTongTienChuyenKhoan(BigDecimal.ZERO);
            response.setTongTienHoan(BigDecimal.ZERO);
            return;
        }

        BigDecimal tongTienMat = hoaDonRepository.sumTienThanhToanByGiaoCaIdAndTenPhuongThuc(giaoCa.getId(), "Tiền mặt");
        BigDecimal tongTienChuyenKhoan = hoaDonRepository.sumTienThanhToanByGiaoCaIdAndTenPhuongThuc(giaoCa.getId(), "Chuyển khoản");
        BigDecimal tongTienHoan = BigDecimal.ZERO; // Refund logic can be added later

        response.setTongTienMat(tongTienMat != null ? tongTienMat : BigDecimal.ZERO);
        response.setTongTienChuyenKhoan(tongTienChuyenKhoan != null ? tongTienChuyenKhoan : BigDecimal.ZERO);
        response.setTongTienHoan(tongTienHoan);
        
        BigDecimal doanhThuTamTinh = response.getTongTienMat().add(response.getTongTienChuyenKhoan()).subtract(response.getTongTienHoan());
        response.setDoanhThuTamTinh(doanhThuTamTinh);
    }

    private BigDecimal calculateTienMatHeThong(GiaoCa giaoCa, GiaoCaResponse response) {
        BigDecimal tienDauCa = giaoCa.getTienDauCa() != null ? giaoCa.getTienDauCa() : BigDecimal.ZERO;
        BigDecimal tongTienMat = response.getTongTienMat() != null ? response.getTongTienMat() : BigDecimal.ZERO;
        BigDecimal tongTienHoan = response.getTongTienHoan() != null ? response.getTongTienHoan() : BigDecimal.ZERO;
        return tienDauCa.add(tongTienMat).subtract(tongTienHoan);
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

        LocalDate workDate = giaoCa.getLichLamViec().getNgayLamViec() != null
                ? giaoCa.getLichLamViec().getNgayLamViec()
                : (giaoCa.getThoiGianNhanCa() != null ? giaoCa.getThoiGianNhanCa().toLocalDate() : LocalDate.now());

        LocalDateTime scheduledEnd = LocalDateTime.of(workDate, endTime);
        if (startTime.isAfter(endTime)) {
            scheduledEnd = scheduledEnd.plusDays(1);
        }
        return scheduledEnd;
    }

    private void closeShiftAutomatically(GiaoCa giaoCa, LocalDateTime closedAt) {
        GiaoCaResponse tempRes = new GiaoCaResponse();
        calculateTemporaryRevenue(giaoCa, tempRes);

        BigDecimal tienHoan = tempRes.getTongTienHoan();
        BigDecimal tienMatHeThong = calculateTienMatHeThong(giaoCa, tempRes);

        giaoCa.setThoiGianKetThucCa(closedAt);
        giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
        giaoCa.setTienMatHeThong(tienMatHeThong);
        giaoCa.setTienMatBanGiao(tienMatHeThong);
        giaoCa.setGhiChu("Hệ thống tự động kết ca do hết giờ.");
        giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
        giaoCa.setTienChuyenKhoanBanGiao(tempRes.getTongTienChuyenKhoan());
        giaoCa.setSoTienHoan(tienHoan);
        giaoCa.setForceClosed(true);
        giaoCa.setForceClosedAt(closedAt);
        giaoCa.setForceCloseReason("Hệ thống tự động kết ca do hết giờ.");

        giaoCaRepository.save(giaoCa);
        clearOpenChatSessionsAtShiftEnd(closedAt);
        if (giaoCa.getNhanVien() != null) {
            GiaoCaResponse response = new GiaoCaResponse();
            mapToResponse(giaoCa, response);
            response.setTienMatHeThong(tienMatHeThong);
            response.setDoanhThuTamTinh(tempRes.getDoanhThuTamTinh());
            response.setTongTienMat(tempRes.getTongTienMat());
            response.setTongTienChuyenKhoan(tempRes.getTongTienChuyenKhoan());
            response.setTongTienHoan(tienHoan);
            publishShiftChange(giaoCa.getNhanVien().getId(), response);
        }
    }

    @Override
    public udpm.hn.server.core.common.base.PageableObject<udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse> getLichSuHoatDong(udpm.hn.server.core.admin.giaoca.model.request.LichSuHoatDongRequest request) {
        org.springframework.data.domain.Pageable pageable = udpm.hn.server.utils.Helper.createPageable(request);
        
        LocalDateTime tuNgay = request.getTuNgay() != null ? LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(request.getTuNgay()), java.time.ZoneId.systemDefault()) : null;
        LocalDateTime denNgay = request.getDenNgay() != null ? LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(request.getDenNgay()), java.time.ZoneId.systemDefault()) : null;

        org.springframework.data.domain.Page<GiaoCa> page = giaoCaRepository.findLichSuHoatDong(request.getKeyword(), tuNgay, denNgay, pageable);
        
        org.springframework.data.domain.Page<udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse> responsePage = page.map(giaoCa -> {
            udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse res = new udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse();
            res.setGiaoCaId(giaoCa.getId());
            if (giaoCa.getNhanVien() != null) {
                res.setTenNhanVien(giaoCa.getNhanVien().getHoVaTen());
                res.setMaNhanVien(giaoCa.getNhanVien().getMaNhanVien());
                res.setAnhNhanVien(giaoCa.getNhanVien().getAnhNhanVien());
            }
            if (giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null) {
                udpm.hn.server.entity.CaLam cl = giaoCa.getLichLamViec().getCaLam();
                res.setTenCaLam(cl.getTenCaLam());
                String timeString = String.format("%s (%s - %s)", cl.getTenCaLam(), cl.getThoiGianBatDau().toString(), cl.getThoiGianKetThuc().toString());
                res.setThoiGianCaLam(timeString);
                
                // Calculate lateness and early departure
                if (giaoCa.getThoiGianNhanCa() != null && cl.getThoiGianBatDau() != null) {
                    LocalDateTime scheduledStart = LocalDateTime.of(giaoCa.getThoiGianNhanCa().toLocalDate(), cl.getThoiGianBatDau());
                    long lateMinutes = java.time.Duration.between(scheduledStart, giaoCa.getThoiGianNhanCa()).toMinutes();
                    res.setSoPhutDiMuon(lateMinutes > 0 ? (int) lateMinutes : 0);
                }
                if (giaoCa.getThoiGianKetThucCa() != null && cl.getThoiGianKetThuc() != null) {
                    LocalDateTime scheduledEnd = LocalDateTime.of(giaoCa.getThoiGianKetThucCa().toLocalDate(), cl.getThoiGianKetThuc());
                    long earlyMinutes = java.time.Duration.between(giaoCa.getThoiGianKetThucCa(), scheduledEnd).toMinutes();
                    res.setSoPhutRaSom(earlyMinutes > 0 ? (int) earlyMinutes : 0);
                }
            } else {
                res.setTenCaLam("Ca Tự Do");
                res.setThoiGianCaLam("Ca Tự Do");
            }
            
            res.setThoiGianVaoCa(giaoCa.getThoiGianNhanCa());
            res.setThoiGianRaCa(giaoCa.getThoiGianKetThucCa());
            
            // Re-calculate or use stored revenue
            // Since tongTien is doanhThuTamTinh
            GiaoCaResponse tempRes = new GiaoCaResponse();
            calculateTemporaryRevenue(giaoCa, tempRes);
            
            res.setTongDoanhThu(tempRes.getDoanhThuTamTinh());
            res.setTienMat(tempRes.getTongTienMat());
            res.setTienChuyenKhoan(tempRes.getTongTienChuyenKhoan());
            
            res.setTrangThai(giaoCa.getTrangThaiGiaoCa());
            res.setGhiChu(giaoCa.getGhiChu());
            
            return res;
        });

        return new udpm.hn.server.core.common.base.PageableObject<>(responsePage);
    }

    @Scheduled(fixedDelay = 60000)
    public void autoKetCaJob() {
        List<GiaoCa> activeShifts = giaoCaRepository.findByTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
        LocalDateTime now = LocalDateTime.now();
        for (GiaoCa giaoCa : activeShifts) {
            LocalDateTime scheduledEnd = getScheduledShiftEndTime(giaoCa);
            if (scheduledEnd != null && !now.isBefore(scheduledEnd)) {
                log.info("Auto closing expired shift: {}", giaoCa.getId());
                closeShiftAutomatically(giaoCa, now);
            }
        }

        // Handle missed shifts (KHONG_NHAN_CA)
        LocalDate today = now.toLocalDate();
        List<LichLamViecNhanVien> unreceivedSchedules = lichLamViecNhanVienRepository.findUnreceivedSchedules(today.minusDays(2), today);
        for (LichLamViecNhanVien llvnv : unreceivedSchedules) {
            LichLamViec lich = llvnv.getLichLamViec();
            if (lich == null || lich.getCaLam() == null || lich.getNgayLamViec() == null) continue;
            
            LocalTime endTime = lich.getCaLam().getThoiGianKetThuc();
            LocalTime startTime = lich.getCaLam().getThoiGianBatDau();
            LocalDateTime scheduledEnd = LocalDateTime.of(lich.getNgayLamViec(), endTime);
            if (startTime != null && startTime.isAfter(endTime)) {
                scheduledEnd = scheduledEnd.plusDays(1);
            }
            
            if (now.isAfter(scheduledEnd)) {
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
                log.info("Created missed shift record (KHONG_NHAN_CA) for NhanVien {} on Schedule {}", llvnv.getNhanVien().getId(), lich.getId());
            }
        }
    }
}
