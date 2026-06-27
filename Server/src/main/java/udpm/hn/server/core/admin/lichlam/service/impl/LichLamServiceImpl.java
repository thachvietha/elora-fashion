package udpm.hn.server.core.admin.lichlam.service.impl;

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

    // ==================== GET ====================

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

    // ==================== SAVE ====================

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

    // ==================== COPY WEEK ====================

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

    // ==================== COPY MONTH ====================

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

                if (sourceDate.getMonth() != prevStart.getMonth()) continue;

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

    // ==================== DOWNLOAD TEMPLATE ====================

    @Override
    public ByteArrayResource downloadTemplate() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("LichLamViec");
            XSSFSheet hiddenSheet = workbook.createSheet("DATA");

            // ----- Title style -----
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
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            // ----- Note style -----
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
            noteCell.setCellValue("* Lưu ý: Ngày định dạng dd-MM-yyyy|Mã NV cách nhau bởi dấu phẩy");
            noteCell.setCellStyle(noteStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 3));

            // ----- Header style -----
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

            // ----- Header row -----
            String[] headers = {
                    "Ngày làm việc",
                    "Tên ca làm",
                    "Mã nhân viên",
                    "Mô tả / Ghi chú"
            };
            Row headerRow = sheet.createRow(2);
            headerRow.setHeightInPoints(25);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            sheet.createFreezePane(0, 3);
            sheet.setColumnWidth(0, 28 * 256);
            sheet.setColumnWidth(1, 25 * 256);
            sheet.setColumnWidth(2, 45 * 256);
            sheet.setColumnWidth(3, 35 * 256);

            // ----- Data cell styles -----
            XSSFCellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setAlignment(HorizontalAlignment.CENTER);
            centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            centerStyle.setBorderTop(BorderStyle.THIN);
            centerStyle.setBorderBottom(BorderStyle.THIN);
            centerStyle.setBorderLeft(BorderStyle.THIN);
            centerStyle.setBorderRight(BorderStyle.THIN);

            XSSFCellStyle leftStyle = workbook.createCellStyle();
            leftStyle.setAlignment(HorizontalAlignment.LEFT);
            leftStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            leftStyle.setBorderTop(BorderStyle.THIN);
            leftStyle.setBorderBottom(BorderStyle.THIN);
            leftStyle.setBorderLeft(BorderStyle.THIN);
            leftStyle.setBorderRight(BorderStyle.THIN);

            for (int i = 3; i <= 500; i++) {
                Row row = sheet.createRow(i);
                row.setHeightInPoints(20);
                row.createCell(0).setCellStyle(centerStyle);
                row.createCell(1).setCellStyle(centerStyle);
                row.createCell(2).setCellStyle(leftStyle);
                row.createCell(3).setCellStyle(leftStyle);
            }

            // ----- Hidden DATA sheet: tất cả ca làm -----
            List<CaLam> caLams = caLamRepository.findAll();

            Row hiddenHeaderRow = hiddenSheet.createRow(0);
            hiddenHeaderRow.createCell(0).setCellValue("Tên Ca");
            hiddenHeaderRow.createCell(1).setCellValue("Giờ bắt đầu");
            hiddenHeaderRow.createCell(2).setCellValue("Giờ kết thúc");

            for (int i = 0; i < caLams.size(); i++) {
                Row r = hiddenSheet.createRow(i + 1);
                CaLam cl = caLams.get(i);
                r.createCell(0).setCellValue(cl.getTenCaLam() != null ? cl.getTenCaLam() : "");
                r.createCell(1).setCellValue(cl.getThoiGianBatDau() != null ? cl.getThoiGianBatDau().toString() : "");
                r.createCell(2).setCellValue(cl.getThoiGianKetThuc() != null ? cl.getThoiGianKetThuc().toString() : "");
            }

            // ----- Dropdown validation: Tên ca làm (cột B, index 1) -----
            if (!caLams.isEmpty()) {
                DataValidationHelper dvHelper = sheet.getDataValidationHelper();
                DataValidationConstraint dvConstraint = dvHelper.createFormulaListConstraint(
                        "DATA!$A$2:$A$" + (caLams.size() + 1));
                DataValidation dv = dvHelper.createValidation(
                        dvConstraint, new CellRangeAddressList(3, 500, 1, 1));
                dv.setShowErrorBox(true);
                dv.createErrorBox("Lỗi", "Vui lòng chọn tên ca làm từ danh sách!");
                sheet.addValidationData(dv);
            }

            workbook.setSheetHidden(workbook.getSheetIndex(hiddenSheet), true);
            workbook.write(out);
            return new ByteArrayResource(out.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Lỗi tạo template Excel lịch làm việc", e);
        }
    }

    // ==================== IMPORT ====================

    @Override
    @Transactional
    public ResponseObject<?> importLichLam(MultipartFile file) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Map tên ca làm (lowercase) -> CaLam
            List<CaLam> caLams = caLamRepository.findAll();
            Map<String, CaLam> caLamByTen = caLams.stream()
                    .filter(c -> c.getTenCaLam() != null)
                    .collect(Collectors.toMap(
                            c -> c.getTenCaLam().trim().toLowerCase(),
                            c -> c,
                            (a, b) -> a
                    ));

            // Map mã nhân viên -> NhanVien
            List<NhanVien> allNhanVien = nhanVienRepository.findAll();
            Map<String, NhanVien> nhanVienByMa = allNhanVien.stream()
                    .filter(n -> n.getMaNhanVien() != null)
                    .collect(Collectors.toMap(
                            n -> n.getMaNhanVien().trim(),
                            n -> n,
                            (a, b) -> a
                    ));

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            boolean hasData = false;

            for (int rowIndex = 3; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                String ngayStr  = getCellString(row.getCell(0));
                String tenCaLam = getCellString(row.getCell(1));
                String maNvStr  = getCellString(row.getCell(2));
                String moTa     = getCellString(row.getCell(3));
                int displayRow  = rowIndex + 1;

                // Bỏ qua dòng trống hoàn toàn
                if (isBlank(ngayStr) && isBlank(tenCaLam) && isBlank(maNvStr)) continue;
                hasData = true;

                // Validate ngày
                if (isBlank(ngayStr))
                    throw new RuntimeException("Ngày làm việc không được để trống tại dòng " + displayRow);
                LocalDate ngayLamViec;
                try {
                    ngayLamViec = LocalDate.parse(ngayStr.trim(), formatter);
                } catch (Exception e) {
                    throw new RuntimeException("Sai định dạng ngày dd-MM-yyyy tại dòng " + displayRow);
                }
                if (ngayLamViec.isBefore(LocalDate.now()))
                    throw new RuntimeException("Không thể import lịch cho ngày trong quá khứ tại dòng " + displayRow);

                // Validate tên ca làm
                if (isBlank(tenCaLam))
                    throw new RuntimeException("Tên ca làm không được để trống tại dòng " + displayRow);
                CaLam caLam = caLamByTen.get(tenCaLam.trim().toLowerCase());
                if (caLam == null)
                    throw new RuntimeException("Tên ca làm '" + tenCaLam.trim() + "' không tồn tại tại dòng " + displayRow);

                // Validate mã nhân viên
                if (isBlank(maNvStr))
                    throw new RuntimeException("Mã nhân viên không được để trống tại dòng " + displayRow);
                List<NhanVien> nhanVienList = new ArrayList<>();
                for (String ma : maNvStr.split(",")) {
                    String maTrim = ma.trim();
                    if (maTrim.isEmpty()) continue;
                    NhanVien nv = nhanVienByMa.get(maTrim);
                    if (nv == null)
                        throw new RuntimeException("Mã nhân viên '" + maTrim + "' không tồn tại tại dòng " + displayRow);
                    nhanVienList.add(nv);
                }
                if (nhanVienList.isEmpty())
                    throw new RuntimeException("Phải có ít nhất 1 nhân viên hợp lệ tại dòng " + displayRow);

                // Upsert lịch làm việc
                LocalDate finalNgay = ngayLamViec;
                CaLam finalCaLam = caLam;
                LichLamViec schedule = adLichLamViecRepository
                        .findByDateAndCaLamId(finalNgay, finalCaLam.getId())
                        .orElseGet(() -> {
                            LichLamViec s = new LichLamViec();
                            s.setNgayLamViec(finalNgay);
                            s.setCaLam(finalCaLam);
                            return s;
                        });
                schedule.setMoTa(moTa != null ? moTa.trim() : "");
                schedule = adLichLamViecRepository.save(schedule);

                adLichLamViecNhanVienRepository.deleteByLichLamViecId(schedule.getId());

                List<LichLamViecNhanVien> assignments = new ArrayList<>();
                for (NhanVien nv : nhanVienList) {
                    LichLamViecNhanVien a = new LichLamViecNhanVien();
                    a.setLichLamViec(schedule);
                    a.setNhanVien(nv);
                    assignments.add(a);
                }
                adLichLamViecNhanVienRepository.saveAll(assignments);
            }

            if (!hasData)
                throw new RuntimeException("File không có dữ liệu để import. Vui lòng kiểm tra lại.");

            messagingTemplate.convertAndSend("/topic/giao-ca", "LichLamViecChanged");
            return new ResponseObject<>(null, HttpStatus.OK, "Import lịch làm việc thành công");

        } catch (Exception e) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Lỗi import: " + e.getMessage());
        }
    }

    // ==================== HELPERS ====================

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