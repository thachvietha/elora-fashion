package udpm.hn.server.core.admin.lichlam.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyWeekRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyMonthRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.SaveLichLamRequest;
import udpm.hn.server.core.admin.lichlam.dto.response.LichLamResponse;
import udpm.hn.server.core.admin.lichlam.repository.ADLichLamViecNhanVienRepository;
import udpm.hn.server.core.admin.lichlam.repository.ADLichLamViecRepository;
import udpm.hn.server.core.admin.lichlam.service.LichLamService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.entity.LichLamViecNhanVien;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.repository.CaLamRepository;
import udpm.hn.server.repository.NhanVienRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LichLamServiceImpl implements LichLamService {

    ADLichLamViecRepository adLichLamViecRepository;
    ADLichLamViecNhanVienRepository adLichLamViecNhanVienRepository;
    CaLamRepository caLamRepository;
    NhanVienRepository nhanVienRepository;
    SimpMessagingTemplate messagingTemplate;

    @Override
    public ResponseObject<?> getLichLam(String startDate, String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            List<LichLamViec> schedules = adLichLamViecRepository.findByNgayLamViecBetween(start, end);
            List<String> scheduleIds = schedules.stream().map(LichLamViec::getId).collect(Collectors.toList());

            List<LichLamViecNhanVien> assignments = scheduleIds.isEmpty() ? new ArrayList<>() 
                    : adLichLamViecNhanVienRepository.findByLichLamViecIdIn(scheduleIds);

            Map<String, List<LichLamViecNhanVien>> assignmentMap = assignments.stream()
                    .collect(Collectors.groupingBy(a -> a.getLichLamViec().getId()));

            List<LichLamResponse> responses = schedules.stream().map(s -> {
                LichLamResponse response = new LichLamResponse();
                response.setId(s.getId());
                response.setNgayLamViec(s.getNgayLamViec());
                response.setMoTa(s.getMoTa());
                if (s.getCaLam() != null) {
                    response.setCaLamId(s.getCaLam().getId());
                    response.setTenCaLam(s.getCaLam().getTenCaLam());
                    response.setThoiGianBatDau(s.getCaLam().getThoiGianBatDau() != null ? s.getCaLam().getThoiGianBatDau().toString() : "");
                    response.setThoiGianKetThuc(s.getCaLam().getThoiGianKetThuc() != null ? s.getCaLam().getThoiGianKetThuc().toString() : "");
                    response.setMaMau(s.getCaLam().getMaMau());
                }

                List<LichLamViecNhanVien> sAssignments = assignmentMap.getOrDefault(s.getId(), new ArrayList<>());
                List<LichLamResponse.NhanVienInfo> nvInfos = sAssignments.stream().map(a -> {
                    NhanVien nv = a.getNhanVien();
                    LichLamResponse.NhanVienInfo info = new LichLamResponse.NhanVienInfo();
                    if (nv != null) {
                        info.setId(nv.getId());
                        info.setMaNhanVien(nv.getMaNhanVien());
                        info.setHoVaTen(nv.getHoVaTen());
                        info.setAnhNhanVien(nv.getAnhNhanVien());
                        info.setSoDienThoai(nv.getSoDienThoai());
                        info.setEmail(nv.getEmail());
                    }
                    return info;
                }).collect(Collectors.toList());

                response.setNhanViens(nvInfos);
                return response;
            }).collect(Collectors.toList());

            return new ResponseObject<>(responses, HttpStatus.OK, "Lấy lịch làm việc thành công");
        } catch (Exception e) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Định dạng ngày không hợp lệ: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseObject<?> saveLichLam(SaveLichLamRequest request) {
        try {
            LocalDate date = LocalDate.parse(request.getNgayLamViec());
            if (date.isBefore(LocalDate.now())) {
                return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không thể phân ca cho ngày trong quá khứ");
            }
            String caLamId = request.getCaLamId();

            Optional<LichLamViec> existingScheduleOpt = adLichLamViecRepository.findByDateAndCaLamId(date, caLamId);

            if (request.getNhanVienIds() == null || request.getNhanVienIds().isEmpty()) {
                if (existingScheduleOpt.isPresent()) {
                    LichLamViec schedule = existingScheduleOpt.get();
                    adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());
                    adLichLamViecRepository.delete(schedule);
                }
                return new ResponseObject<>(null, HttpStatus.OK, "Xóa phân ca thành công");
            }

            Optional<CaLam> caLamOpt = caLamRepository.findById(caLamId);
            if (!caLamOpt.isPresent()) {
                return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ca làm việc không tồn tại");
            }

            LichLamViec schedule = existingScheduleOpt.orElseGet(() -> {
                LichLamViec newSchedule = new LichLamViec();
                newSchedule.setNgayLamViec(date);
                newSchedule.setCaLam(caLamOpt.get());
                return newSchedule;
            });

            schedule.setMoTa(request.getMoTa());
            schedule = adLichLamViecRepository.save(schedule);

            adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());

            List<LichLamViecNhanVien> newAssignments = new ArrayList<>();
            for (String nvId : request.getNhanVienIds()) {
                Optional<NhanVien> nvOpt = nhanVienRepository.findById(nvId);
                if (nvOpt.isPresent()) {
                    LichLamViecNhanVien a = new LichLamViecNhanVien();
                    a.setLichLamViec(schedule);
                    a.setNhanVien(nvOpt.get());
                    newAssignments.add(a);
                }
            }

            if (!newAssignments.isEmpty()) {
                adLichLamViecNhanVienRepository.saveAll(newAssignments);
            }
            messagingTemplate.convertAndSend("/topic/giao-ca", "LichLamViecChanged");
            return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật phân ca thành công");
        } catch (Exception e) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Lỗi khi lưu phân ca: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseObject<?> copyPreviousWeek(CopyWeekRequest request) {
        try {
            LocalDate currentStart = LocalDate.parse(request.getCurrentWeekStartDate());
            LocalDate prevStart = currentStart.minusDays(7);
            LocalDate prevEnd = currentStart.minusDays(1);

            List<LichLamViec> prevSchedules = adLichLamViecRepository.findByNgayLamViecBetween(prevStart, prevEnd);
            List<String> prevScheduleIds = prevSchedules.stream().map(LichLamViec::getId).collect(Collectors.toList());

            List<LichLamViecNhanVien> prevAssignments = prevScheduleIds.isEmpty() ? new ArrayList<>() 
                    : adLichLamViecNhanVienRepository.findByLichLamViecIdIn(prevScheduleIds);

            Map<String, List<LichLamViecNhanVien>> prevAssignmentMap = prevAssignments.stream()
                    .collect(Collectors.groupingBy(a -> a.getLichLamViec().getId()));

            for (int i = 0; i < 7; i++) {
                LocalDate targetDate = currentStart.plusDays(i);
                LocalDate sourceDate = prevStart.plusDays(i);

                List<LichLamViec> daySchedules = prevSchedules.stream()
                        .filter(s -> s.getNgayLamViec().equals(sourceDate))
                        .collect(Collectors.toList());

                for (LichLamViec sourceSchedule : daySchedules) {
                    CaLam caLam = sourceSchedule.getCaLam();
                    if (caLam == null) continue;

                    List<LichLamViecNhanVien> sourceDayAssignments = prevAssignmentMap.getOrDefault(sourceSchedule.getId(), new ArrayList<>());
                    List<String> nvIds = sourceDayAssignments.stream()
                            .map(a -> a.getNhanVien().getId())
                            .collect(Collectors.toList());

                    Optional<LichLamViec> existingTargetScheduleOpt = adLichLamViecRepository.findByDateAndCaLamId(targetDate, caLam.getId());

                    if (nvIds.isEmpty()) {
                        if (existingTargetScheduleOpt.isPresent()) {
                            LichLamViec schedule = existingTargetScheduleOpt.get();
                            adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());
                            adLichLamViecRepository.delete(schedule);
                        }
                        continue;
                    }

                    LichLamViec targetSchedule = existingTargetScheduleOpt.orElseGet(() -> {
                        LichLamViec newSchedule = new LichLamViec();
                        newSchedule.setNgayLamViec(targetDate);
                        newSchedule.setCaLam(caLam);
                        return newSchedule;
                    });

                    targetSchedule.setMoTa(sourceSchedule.getMoTa());
                    targetSchedule = adLichLamViecRepository.save(targetSchedule);

                    adLichLamViecNhanVienRepository.deleteByLichLamViecId(targetSchedule.getId());

                    List<LichLamViecNhanVien> targetAssignments = new ArrayList<>();
                    for (String nvId : nvIds) {
                        Optional<NhanVien> nvOpt = nhanVienRepository.findById(nvId);
                        if (nvOpt.isPresent()) {
                            LichLamViecNhanVien a = new LichLamViecNhanVien();
                            a.setLichLamViec(targetSchedule);
                            a.setNhanVien(nvOpt.get());
                            targetAssignments.add(a);
                        }
                    }

                    if (!targetAssignments.isEmpty()) {
                        adLichLamViecNhanVienRepository.saveAll(targetAssignments);
                    }
                }
            }
            messagingTemplate.convertAndSend("/topic/giao-ca", "LichLamViecChanged");
            return new ResponseObject<>(null, HttpStatus.OK, "Sao chép lịch làm việc tuần trước thành công");
        } catch (Exception e) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Lỗi khi sao chép lịch: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseObject<?> copyPreviousMonth(CopyMonthRequest request) {
        try {
            LocalDate currentStart = LocalDate.parse(request.getCurrentMonthStartDate());
            LocalDate prevStart = currentStart.minusMonths(1);
            LocalDate prevEnd = currentStart.minusDays(1);

            List<LichLamViec> prevSchedules = adLichLamViecRepository.findByNgayLamViecBetween(prevStart, prevEnd);
            List<String> prevScheduleIds = prevSchedules.stream().map(LichLamViec::getId).collect(Collectors.toList());

            List<LichLamViecNhanVien> prevAssignments = prevScheduleIds.isEmpty() ? new ArrayList<>() 
                    : adLichLamViecNhanVienRepository.findByLichLamViecIdIn(prevScheduleIds);

            Map<String, List<LichLamViecNhanVien>> prevAssignmentMap = prevAssignments.stream()
                    .collect(Collectors.groupingBy(a -> a.getLichLamViec().getId()));

            int daysInCurrentMonth = currentStart.lengthOfMonth();

            for (int i = 0; i < daysInCurrentMonth; i++) {
                LocalDate targetDate = currentStart.plusDays(i);
                LocalDate sourceDate = prevStart.plusDays(i);

                // If sourceDate exceeds the previous month's length, skip
                if (sourceDate.getMonth() != prevStart.getMonth()) {
                    continue;
                }

                List<LichLamViec> daySchedules = prevSchedules.stream()
                        .filter(s -> s.getNgayLamViec().equals(sourceDate))
                        .collect(Collectors.toList());

                for (LichLamViec sourceSchedule : daySchedules) {
                    CaLam caLam = sourceSchedule.getCaLam();
                    if (caLam == null) continue;

                    List<LichLamViecNhanVien> sourceDayAssignments = prevAssignmentMap.getOrDefault(sourceSchedule.getId(), new ArrayList<>());
                    List<String> nvIds = sourceDayAssignments.stream()
                            .map(a -> a.getNhanVien().getId())
                            .collect(Collectors.toList());

                    Optional<LichLamViec> existingTargetScheduleOpt = adLichLamViecRepository.findByDateAndCaLamId(targetDate, caLam.getId());

                    if (nvIds.isEmpty()) {
                        if (existingTargetScheduleOpt.isPresent()) {
                            LichLamViec schedule = existingTargetScheduleOpt.get();
                            adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());
                            adLichLamViecRepository.delete(schedule);
                        }
                        continue;
                    }

                    LichLamViec targetSchedule = existingTargetScheduleOpt.orElseGet(() -> {
                        LichLamViec newSchedule = new LichLamViec();
                        newSchedule.setNgayLamViec(targetDate);
                        newSchedule.setCaLam(caLam);
                        return newSchedule;
                    });

                    targetSchedule.setMoTa(sourceSchedule.getMoTa());
                    targetSchedule = adLichLamViecRepository.save(targetSchedule);

                    adLichLamViecNhanVienRepository.deleteByLichLamViecId(targetSchedule.getId());

                    List<LichLamViecNhanVien> targetAssignments = new ArrayList<>();
                    for (String nvId : nvIds) {
                        Optional<NhanVien> nvOpt = nhanVienRepository.findById(nvId);
                        if (nvOpt.isPresent()) {
                            LichLamViecNhanVien a = new LichLamViecNhanVien();
                            a.setLichLamViec(targetSchedule);
                            a.setNhanVien(nvOpt.get());
                            targetAssignments.add(a);
                        }
                    }

                    if (!targetAssignments.isEmpty()) {
                        adLichLamViecNhanVienRepository.saveAll(targetAssignments);
                    }
                }
            }
            messagingTemplate.convertAndSend("/topic/giao-ca", "LichLamViecChanged");
            return new ResponseObject<>(null, HttpStatus.OK, "Sao chép lịch làm việc tháng trước thành công");
        } catch (Exception e) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Lỗi khi sao chép lịch: " + e.getMessage());
        }
    }
}
