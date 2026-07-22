package udpm.hn.server.core.admin.lichlam.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyMonthRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyWeekRequest;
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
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

    private static final int TEMPLATE_LAST_ROW = 500;
    private static final int TEMPLATE_HEADER_ROW = 2;
    private static final int TEMPLATE_FIRST_DATA_ROW = 3;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Múi giờ Việt Nam - dùng để tính "hôm nay" thay vì phụ thuộc vào timezone mặc định của server (JVM).
    // Tránh trường hợp server chạy ở UTC hoặc múi giờ khác khiến ngày "hôm nay" bị lệch so với người dùng ở VN.
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    // ==================== RULE NGHIỆP VỤ: THÔNG BÁO TRƯỚC KHI XẾP CA ====================
    // Quy định: phải xếp/import ca trước tối thiểu MIN_DAYS_BEFORE_SCHEDULE ngày làm việc,
    // để nhân viên có thời gian sắp xếp lịch cá nhân trước khi ca diễn ra.
    // => Không xếp/import được cho HÔM NAY, chỉ được từ ngày mai (hôm nay + MIN_DAYS_BEFORE_SCHEDULE) trở đi.
    // Rule này là NGUỒN DUY NHẤT, áp dụng thống nhất cho: xếp tay (saveLichLam),
    // import Excel (importLichLam), và sao chép lịch (copyPreviousWeek/copyPreviousMonth).
    // Nếu sau này cần đổi số ngày báo trước, chỉ cần sửa hằng số này.
    private static final int MIN_DAYS_BEFORE_SCHEDULE = 1;

    /**
     * Ngày sớm nhất được phép xếp/import ca, tính theo giờ Việt Nam (không phụ thuộc giờ máy client).
     */
    private LocalDate earliestAllowedScheduleDate() {
        return LocalDate.now(VN_ZONE).plusDays(MIN_DAYS_BEFORE_SCHEDULE);
    }

    /**
     * Kiểm tra một ngày có hợp lệ để xếp/import ca hay không (>= ngày sớm nhất được phép).
     */
    private boolean isValidScheduleDate(LocalDate date) {
        return !date.isBefore(earliestAllowedScheduleDate());
    }

    private String scheduleDateErrorMessage() {
        return "Phải xếp ca trước tối thiểu " + MIN_DAYS_BEFORE_SCHEDULE
                + " ngày làm việc (chỉ được xếp từ ngày "
                + earliestAllowedScheduleDate().format(DATE_FORMATTER) + " trở đi)";
    }

    // ==================== GET ====================

    @Override
    public ResponseObject<?> getLichLam(String startDate, String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            List<LichLamViec> schedules = adLichLamViecRepository.findByNgayLamViecBetween(start, end);
            List<String> scheduleIds =
                    schedules.stream().map(LichLamViec::getId).collect(Collectors.toList());

            List<LichLamViecNhanVien> assignments =
                    scheduleIds.isEmpty()
                            ? new ArrayList<>()
                            : adLichLamViecNhanVienRepository.findByLichLamViecIdIn(scheduleIds);

            Map<String, List<LichLamViecNhanVien>> assignmentMap =
                    assignments.stream().collect(Collectors.groupingBy(a -> a.getLichLamViec().getId()));

            List<LichLamResponse> responses =
                    schedules.stream()
                            .map(
                                    s -> {
                                        LichLamResponse response = new LichLamResponse();
                                        response.setId(s.getId());
                                        response.setNgayLamViec(s.getNgayLamViec());
                                        response.setMoTa(s.getMoTa());
                                        if (s.getCaLam() != null) {
                                            response.setCaLamId(s.getCaLam().getId());
                                            response.setTenCaLam(s.getCaLam().getTenCaLam());
                                            response.setThoiGianBatDau(
                                                    s.getCaLam().getThoiGianBatDau() != null
                                                            ? s.getCaLam().getThoiGianBatDau().toString()
                                                            : "");
                                            response.setThoiGianKetThuc(
                                                    s.getCaLam().getThoiGianKetThuc() != null
                                                            ? s.getCaLam().getThoiGianKetThuc().toString()
                                                            : "");
                                            response.setMaMau(s.getCaLam().getMaMau());
                                        }
                                        List<LichLamViecNhanVien> sAssignments =
                                                assignmentMap.getOrDefault(s.getId(), new ArrayList<>());
                                        List<LichLamResponse.NhanVienInfo> nvInfos =
                                                sAssignments.stream()
                                                        .map(
                                                                a -> {
                                                                    NhanVien nv = a.getNhanVien();
                                                                    LichLamResponse.NhanVienInfo info =
                                                                            new LichLamResponse.NhanVienInfo();
                                                                    if (nv != null) {
                                                                        info.setId(nv.getId());
                                                                        info.setMaNhanVien(nv.getMaNhanVien());
                                                                        info.setHoVaTen(nv.getHoVaTen());
                                                                        info.setAnhNhanVien(nv.getAnhNhanVien());
                                                                        info.setSoDienThoai(nv.getSoDienThoai());
                                                                        info.setEmail(nv.getEmail());
                                                                    }
                                                                    return info;
                                                                })
                                                        .collect(Collectors.toList());
                                        response.setNhanViens(nvInfos);
                                        return response;
                                    })
                            .collect(Collectors.toList());

            return new ResponseObject<>(responses, HttpStatus.OK, "Lấy lịch làm việc thành công");
        } catch (Exception e) {
            return new ResponseObject<>(
                    null, HttpStatus.BAD_REQUEST, "Định dạng ngày không hợp lệ: " + e.getMessage());
        }
    }

    // ==================== SAVE ====================

    @Override
    @Transactional
    public ResponseObject<?> saveLichLam(SaveLichLamRequest request) {
        try {
            LocalDate date = LocalDate.parse(request.getNgayLamViec());
            if (!isValidScheduleDate(date)) {
                return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, scheduleDateErrorMessage());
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

            LichLamViec schedule =
                    existingScheduleOpt.orElseGet(
                            () -> {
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
            return new ResponseObject<>(
                    null, HttpStatus.BAD_REQUEST, "Lỗi khi lưu phân ca: " + e.getMessage());
        }
    }

    // ==================== COPY WEEK ====================

    @Override
    @Transactional
    public ResponseObject<?> copyPreviousWeek(CopyWeekRequest request) {
        try {
            LocalDate currentStart = LocalDate.parse(request.getCurrentWeekStartDate());
            LocalDate prevStart = currentStart.minusDays(7);
            LocalDate prevEnd = currentStart.minusDays(1);

            List<LichLamViec> prevSchedules =
                    adLichLamViecRepository.findByNgayLamViecBetween(prevStart, prevEnd);
            List<String> prevScheduleIds =
                    prevSchedules.stream().map(LichLamViec::getId).collect(Collectors.toList());

            List<LichLamViecNhanVien> prevAssignments =
                    prevScheduleIds.isEmpty()
                            ? new ArrayList<>()
                            : adLichLamViecNhanVienRepository.findByLichLamViecIdIn(prevScheduleIds);

            Map<String, List<LichLamViecNhanVien>> prevAssignmentMap =
                    prevAssignments.stream().collect(Collectors.groupingBy(a -> a.getLichLamViec().getId()));

            for (int i = 0; i < 7; i++) {
                LocalDate targetDate = currentStart.plusDays(i);
                LocalDate sourceDate = prevStart.plusDays(i);

                // Bỏ qua các ngày đích không đủ điều kiện báo trước (hôm nay hoặc quá khứ) -
                // không ghi đè / xóa lịch đã có sẵn của những ngày đó.
                if (!isValidScheduleDate(targetDate)) continue;

                List<LichLamViec> daySchedules =
                        prevSchedules.stream()
                                .filter(s -> s.getNgayLamViec().equals(sourceDate))
                                .collect(Collectors.toList());

                for (LichLamViec sourceSchedule : daySchedules) {
                    CaLam caLam = sourceSchedule.getCaLam();
                    if (caLam == null) continue;

                    List<LichLamViecNhanVien> sourceDayAssignments =
                            prevAssignmentMap.getOrDefault(sourceSchedule.getId(), new ArrayList<>());
                    List<String> nvIds =
                            sourceDayAssignments.stream()
                                    .map(a -> a.getNhanVien().getId())
                                    .collect(Collectors.toList());

                    Optional<LichLamViec> existingTargetScheduleOpt =
                            adLichLamViecRepository.findByDateAndCaLamId(targetDate, caLam.getId());

                    if (nvIds.isEmpty()) {
                        if (existingTargetScheduleOpt.isPresent()) {
                            LichLamViec schedule = existingTargetScheduleOpt.get();
                            adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());
                            adLichLamViecRepository.delete(schedule);
                        }
                        continue;
                    }

                    LichLamViec targetSchedule =
                            existingTargetScheduleOpt.orElseGet(
                                    () -> {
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
            return new ResponseObject<>(
                    null, HttpStatus.OK, "Sao chép lịch làm việc tuần trước thành công");
        } catch (Exception e) {
            return new ResponseObject<>(
                    null, HttpStatus.BAD_REQUEST, "Lỗi khi sao chép lịch: " + e.getMessage());
        }
    }

    // ==================== COPY MONTH ====================

    @Override
    @Transactional
    public ResponseObject<?> copyPreviousMonth(CopyMonthRequest request) {
        try {
            LocalDate currentStart = LocalDate.parse(request.getCurrentMonthStartDate());
            LocalDate prevStart = currentStart.minusMonths(1);
            LocalDate prevEnd = currentStart.minusDays(1);

            List<LichLamViec> prevSchedules =
                    adLichLamViecRepository.findByNgayLamViecBetween(prevStart, prevEnd);
            List<String> prevScheduleIds =
                    prevSchedules.stream().map(LichLamViec::getId).collect(Collectors.toList());

            List<LichLamViecNhanVien> prevAssignments =
                    prevScheduleIds.isEmpty()
                            ? new ArrayList<>()
                            : adLichLamViecNhanVienRepository.findByLichLamViecIdIn(prevScheduleIds);

            Map<String, List<LichLamViecNhanVien>> prevAssignmentMap =
                    prevAssignments.stream().collect(Collectors.groupingBy(a -> a.getLichLamViec().getId()));

            int daysInCurrentMonth = currentStart.lengthOfMonth();

            for (int i = 0; i < daysInCurrentMonth; i++) {
                LocalDate targetDate = currentStart.plusDays(i);
                LocalDate sourceDate = prevStart.plusDays(i);

                if (sourceDate.getMonth() != prevStart.getMonth()) continue;

                // Bỏ qua các ngày đích không đủ điều kiện báo trước (hôm nay hoặc quá khứ).
                if (!isValidScheduleDate(targetDate)) continue;

                List<LichLamViec> daySchedules =
                        prevSchedules.stream()
                                .filter(s -> s.getNgayLamViec().equals(sourceDate))
                                .collect(Collectors.toList());

                for (LichLamViec sourceSchedule : daySchedules) {
                    CaLam caLam = sourceSchedule.getCaLam();
                    if (caLam == null) continue;

                    List<LichLamViecNhanVien> sourceDayAssignments =
                            prevAssignmentMap.getOrDefault(sourceSchedule.getId(), new ArrayList<>());
                    List<String> nvIds =
                            sourceDayAssignments.stream()
                                    .map(a -> a.getNhanVien().getId())
                                    .collect(Collectors.toList());

                    Optional<LichLamViec> existingTargetScheduleOpt =
                            adLichLamViecRepository.findByDateAndCaLamId(targetDate, caLam.getId());

                    if (nvIds.isEmpty()) {
                        if (existingTargetScheduleOpt.isPresent()) {
                            LichLamViec schedule = existingTargetScheduleOpt.get();
                            adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());
                            adLichLamViecRepository.delete(schedule);
                        }
                        continue;
                    }

                    LichLamViec targetSchedule =
                            existingTargetScheduleOpt.orElseGet(
                                    () -> {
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
            return new ResponseObject<>(
                    null, HttpStatus.OK, "Sao chép lịch làm việc tháng trước thành công");
        } catch (Exception e) {
            return new ResponseObject<>(
                    null, HttpStatus.BAD_REQUEST, "Lỗi khi sao chép lịch: " + e.getMessage());
        }
    }

    @Override
    public ByteArrayResource downloadTemplate() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("LichLamViec");
            XSSFSheet hiddenSheet = workbook.createSheet("DATA");

            XSSFCellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("TEMPLATE IMPORT LỊCH LÀM VIỆC");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            XSSFCellStyle noteStyle = workbook.createCellStyle();
            Font noteFont = workbook.createFont();
            noteFont.setItalic(true);
            noteFont.setColor(IndexedColors.DARK_RED.getIndex());
            noteStyle.setFont(noteFont);
            noteStyle.setAlignment(HorizontalAlignment.LEFT);
            noteStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            noteStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(255, 255, 204), null));
            noteStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row noteRow = sheet.createRow(1);
            noteRow.setHeightInPoints(18);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellStyle(noteStyle);
            // Lưu ý cho người dùng: rule ngày được enforce THẬT SỰ ở backend lúc import (theo giờ VN),
            // không còn dùng Excel data validation kiểu Date/TODAY() vì phụ thuộc giờ máy + locale client
            // (dễ gây false-positive: chọn ngày tương lai vẫn báo lỗi).
            noteCell.setCellValue(
                    "Lưu ý: Cột 'Ngày làm việc' nhập theo định dạng dd-mm-yyyy.");
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 4));

            XSSFCellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(168, 129, 72), null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Cấu trúc mới: 4 cột - Ngày | Tên ca làm | Nhân viên (mã - họ tên) | Mô tả
            String[] headers = {
                    "Ngày làm việc",
                    "Tên ca làm",
                    "Nhân viên",
                    "Mô tả / Ghi chú"
            };
            Row headerRow = sheet.createRow(TEMPLATE_HEADER_ROW);
            headerRow.setHeightInPoints(25);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            sheet.createFreezePane(0, TEMPLATE_FIRST_DATA_ROW);
            sheet.setColumnWidth(0, 20 * 256);
            sheet.setColumnWidth(1, 22 * 256);
            sheet.setColumnWidth(2, 32 * 256);
            sheet.setColumnWidth(3, 35 * 256);

            XSSFCellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setAlignment(HorizontalAlignment.CENTER);
            centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            centerStyle.setBorderTop(BorderStyle.THIN);
            centerStyle.setBorderBottom(BorderStyle.THIN);
            centerStyle.setBorderLeft(BorderStyle.THIN);
            centerStyle.setBorderRight(BorderStyle.THIN);

            XSSFCellStyle dateStyle = workbook.createCellStyle();
            dateStyle.cloneStyleFrom(centerStyle);
            CreationHelper createHelper = workbook.getCreationHelper();
            dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-mm-yyyy"));

            XSSFCellStyle leftStyle = workbook.createCellStyle();
            leftStyle.setAlignment(HorizontalAlignment.LEFT);
            leftStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            leftStyle.setBorderTop(BorderStyle.THIN);
            leftStyle.setBorderBottom(BorderStyle.THIN);
            leftStyle.setBorderLeft(BorderStyle.THIN);
            leftStyle.setBorderRight(BorderStyle.THIN);

            centerStyle.setLocked(false);
            dateStyle.setLocked(false);
            leftStyle.setLocked(false);

            List<CaLam> caLams = caLamRepository.findAll();
            List<NhanVien> nhanViens = nhanVienRepository.findAll();

            // Cột F: chuỗi gộp "Mã NV - Họ và tên" dùng làm nguồn dropdown cho cột "Nhân viên" ở sheet chính.
            // Chỉ liệt kê nhân viên ĐANG CÓ SẴN trong hệ thống -> nhân viên mới không có trong danh sách này,
            // muốn phân ca cho họ thì phải thêm nhân viên đó ở màn Quản lý nhân viên trước, không import ở đây được.
            Row hiddenHeaderRow = hiddenSheet.createRow(0);
            hiddenHeaderRow.createCell(0).setCellValue("Tên Ca");
            hiddenHeaderRow.createCell(1).setCellValue("Giờ bắt đầu");
            hiddenHeaderRow.createCell(2).setCellValue("Giờ kết thúc");
            hiddenHeaderRow.createCell(3).setCellValue("Mã NV");
            hiddenHeaderRow.createCell(4).setCellValue("Họ và tên");
            hiddenHeaderRow.createCell(5).setCellValue("Mã NV - Họ và tên");

            int maxRows = Math.max(caLams.size(), nhanViens.size());
            for (int i = 0; i < maxRows; i++) {
                Row r = hiddenSheet.createRow(i + 1);
                if (i < caLams.size()) {
                    CaLam cl = caLams.get(i);
                    r.createCell(0).setCellValue(cl.getTenCaLam() != null ? cl.getTenCaLam() : "");
                    r.createCell(1).setCellValue(cl.getThoiGianBatDau() != null ? cl.getThoiGianBatDau().toString() : "");
                    r.createCell(2).setCellValue(cl.getThoiGianKetThuc() != null ? cl.getThoiGianKetThuc().toString() : "");
                }
                if (i < nhanViens.size()) {
                    NhanVien nv = nhanViens.get(i);
                    String maNv = nv.getMaNhanVien() != null ? nv.getMaNhanVien() : "";
                    String hoTen = nv.getHoVaTen() != null ? nv.getHoVaTen() : "";
                    r.createCell(3).setCellValue(maNv);
                    r.createCell(4).setCellValue(hoTen);
                    r.createCell(5).setCellValue(maNv + " - " + hoTen);
                }
            }

            DataValidationHelper dvHelper = sheet.getDataValidationHelper();

            // ----- Cột Ngày làm việc (cột A, index 0) -----
            // KHÔNG dùng Excel data validation kiểu DATE nữa (kể cả BETWEEN khoảng cố định): validation
            // kiểu DATE của Excel chỉ chấp nhận ô có giá trị NGÀY THẬT (date serial), trong khi dữ liệu
            // copy-paste vào ô thường vẫn chỉ là TEXT trông giống ngày -> Excel báo lỗi "sai định dạng"
            // dù nhìn y hệt dd-mm-yyyy và nằm trong khoảng hợp lệ (false-positive khi paste).
            // Ở đây chỉ giữ style hiển thị dd-mm-yyyy (dateStyle, gán ở vòng lặp tạo row bên dưới),
            // không ràng buộc kiểu dữ liệu ở Excel nữa. Validate ngày THẬT SỰ nằm ở backend:
            // parseNgay() (chấp nhận cả cell date thật lẫn text dd-MM-yyyy) và isValidScheduleDate()
            // (chặn ngày không đủ báo trước, tính theo VN_ZONE) trong importLichLam().

            if (!caLams.isEmpty()) {
                DataValidationConstraint caLamConstraint = dvHelper.createFormulaListConstraint(
                        "DATA!$A$2:$A$" + (caLams.size() + 1));
                DataValidation caLamValidation = dvHelper.createValidation(
                        caLamConstraint, new CellRangeAddressList(TEMPLATE_FIRST_DATA_ROW, TEMPLATE_LAST_ROW, 1, 1));
                caLamValidation.setShowErrorBox(true);
                caLamValidation.createErrorBox("Lỗi", "Vui lòng chọn tên ca làm từ danh sách!");
                sheet.addValidationData(caLamValidation);
            }

            // Dropdown cột "Nhân viên" (cột C, index 2): chọn từ chuỗi gộp "Mã NV - Họ và tên",
            // chỉ gồm nhân viên đã có sẵn trong hệ thống.
            if (!nhanViens.isEmpty()) {
                DataValidationConstraint nvConstraint = dvHelper.createFormulaListConstraint(
                        "DATA!$F$2:$F$" + (nhanViens.size() + 1));
                DataValidation nvValidation = dvHelper.createValidation(
                        nvConstraint, new CellRangeAddressList(TEMPLATE_FIRST_DATA_ROW, TEMPLATE_LAST_ROW, 2, 2));
                nvValidation.setShowErrorBox(true);
                nvValidation.createErrorBox("Lỗi", "Vui lòng chọn nhân viên từ danh sách có sẵn!");
                sheet.addValidationData(nvValidation);
            }

            for (int i = TEMPLATE_FIRST_DATA_ROW; i <= TEMPLATE_LAST_ROW; i++) {
                Row row = sheet.createRow(i);
                row.setHeightInPoints(20);
                row.createCell(0).setCellStyle(dateStyle);
                row.createCell(1).setCellStyle(centerStyle);
                row.createCell(2).setCellStyle(centerStyle);
                row.createCell(3).setCellStyle(leftStyle);
            }

            sheet.protectSheet("lichlamviec");

            workbook.setSheetHidden(workbook.getSheetIndex(hiddenSheet), true);
            workbook.write(out);
            return new ByteArrayResource(out.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Lỗi tạo template Excel lịch làm việc", e);
        }
    }

    // ==================== IMPORT ====================
    // Cấu trúc mới: Ngày làm việc | Tên ca làm | Nhân viên ("Mã NV - Họ và tên") | Mô tả
    // Chỉ import được cho nhân viên ĐÃ CÓ SẴN trong hệ thống (đúng như dropdown DATA!F cho phép chọn).
    // Nhân viên mới không có trong danh sách nên không thể gõ/paste sai được; nếu thiếu, phải vào
    // màn Quản lý nhân viên thêm trước rồi mới tải lại template để import ca cho người đó.

    @Override
    @Transactional
    public ResponseObject<?> importLichLam(MultipartFile file) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            List<CaLam> caLams = caLamRepository.findAll();
            Map<String, CaLam> caLamByTen = caLams.stream()
                    .filter(c -> c.getTenCaLam() != null)
                    .collect(Collectors.toMap(
                            c -> c.getTenCaLam().trim().toLowerCase(),
                            c -> c,
                            (a, b) -> a
                    ));

            List<NhanVien> allNhanVien = nhanVienRepository.findAll();
            Map<String, NhanVien> nhanVienByMa = allNhanVien.stream()
                    .filter(n -> n.getMaNhanVien() != null)
                    .collect(Collectors.toMap(
                            n -> n.getMaNhanVien().trim(),
                            n -> n,
                            (a, b) -> a
                    ));

            boolean hasData = false;
            Map<String, GroupedSchedule> groupedSchedules = new LinkedHashMap<>();

            for (int rowIndex = TEMPLATE_FIRST_DATA_ROW; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                String ngayStr     = getCellString(row.getCell(0));
                String tenCaLam    = getCellString(row.getCell(1));
                String nhanVienStr = getCellString(row.getCell(2));
                String moTa        = getCellString(row.getCell(3));
                int displayRow     = rowIndex + 1;

                if (isBlank(ngayStr) && isBlank(tenCaLam) && isBlank(nhanVienStr)) continue;
                hasData = true;

                if (isBlank(ngayStr))
                    throw new RuntimeException("Ngày làm việc không được để trống tại dòng " + displayRow);
                LocalDate ngayLamViec = parseNgay(row.getCell(0), ngayStr, displayRow);
                if (!isValidScheduleDate(ngayLamViec))
                    throw new RuntimeException(scheduleDateErrorMessage() + " (dòng " + displayRow + ")");

                if (isBlank(tenCaLam))
                    throw new RuntimeException("Tên ca làm không được để trống tại dòng " + displayRow);
                CaLam caLam = caLamByTen.get(tenCaLam.trim().toLowerCase());
                if (caLam == null)
                    throw new RuntimeException("Tên ca làm '" + tenCaLam.trim() + "' không tồn tại tại dòng " + displayRow);

                if (isBlank(nhanVienStr))
                    throw new RuntimeException("Nhân viên không được để trống tại dòng " + displayRow);
                String maNvTrim = extractMaNhanVien(nhanVienStr);
                NhanVien nhanVien = nhanVienByMa.get(maNvTrim);
                if (nhanVien == null)
                    throw new RuntimeException("Nhân viên '" + nhanVienStr.trim()
                            + "' không tồn tại trong hệ thống tại dòng " + displayRow
                            + ". Nếu là nhân viên mới, vui lòng thêm ở màn Quản lý nhân viên trước.");

                String groupKey = ngayLamViec + "|" + caLam.getId();
                GroupedSchedule group = groupedSchedules.computeIfAbsent(groupKey,
                        k -> new GroupedSchedule(ngayLamViec, caLam, moTa));

                if (!group.nhanVienIds.add(nhanVien.getId()))
                    throw new RuntimeException("Nhân viên '" + maNvTrim + "' bị trùng lặp trong cùng 1 ca tại dòng " + displayRow);
                group.nhanViens.add(nhanVien);

                if (!isBlank(moTa)) {
                    group.moTa = moTa.trim();
                }
            }

            if (!hasData)
                throw new RuntimeException("File không có dữ liệu để import. Vui lòng kiểm tra lại.");

            for (GroupedSchedule group : groupedSchedules.values()) {
                LichLamViec schedule = adLichLamViecRepository
                        .findByDateAndCaLamId(group.ngay, group.caLam.getId())
                        .orElseGet(() -> {
                            LichLamViec s = new LichLamViec();
                            s.setNgayLamViec(group.ngay);
                            s.setCaLam(group.caLam);
                            return s;
                        });
                schedule.setMoTa(group.moTa != null ? group.moTa : "");
                schedule = adLichLamViecRepository.save(schedule);

                adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());

                List<LichLamViecNhanVien> assignments = new ArrayList<>();
                for (NhanVien nv : group.nhanViens) {
                    LichLamViecNhanVien a = new LichLamViecNhanVien();
                    a.setLichLamViec(schedule);
                    a.setNhanVien(nv);
                    assignments.add(a);
                }
                adLichLamViecNhanVienRepository.saveAll(assignments);
            }

            messagingTemplate.convertAndSend("/topic/giao-ca", "LichLamViecChanged");
            return new ResponseObject<>(null, HttpStatus.OK, "Import lịch làm việc thành công");

        } catch (Exception e) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Lỗi import: " + e.getMessage());
        }
    }



    private static class GroupedSchedule {
        final LocalDate ngay;
        final CaLam caLam;
        String moTa;
        final List<NhanVien> nhanViens = new ArrayList<>();
        final Set<String> nhanVienIds = new HashSet<>();

        GroupedSchedule(LocalDate ngay, CaLam caLam, String moTa) {
            this.ngay = ngay;
            this.caLam = caLam;
            this.moTa = moTa != null ? moTa.trim() : "";
        }
    }

    private LocalDate parseNgay(Cell cell, String ngayStr, int displayRow) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        try {
            return LocalDate.parse(ngayStr.trim(), DATE_FORMATTER);
        } catch (Exception e) {
            throw new RuntimeException("Sai định dạng ngày dd-MM-yyyy tại dòng " + displayRow);
        }
    }

    private String extractMaNhanVien(String nhanVienStr) {
        String s = nhanVienStr.trim();
        int idx = s.indexOf(" - ");
        if (idx > 0) {
            return s.substring(0, idx).trim();
        }
        return s;
    }

    private String getCellString(Cell cell) {
        if (cell == null) return null;
        DataFormatter fmt = new DataFormatter();
        String val = fmt.formatCellValue(cell).trim();
        return val.isEmpty() ? null : val;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}