package udpm.hn.server.core.admin.thongke.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.admin.thongke.repository.ThongKeRepository;
import udpm.hn.server.core.admin.thongke.service.ThongKeService;
import udpm.hn.server.core.common.base.ResponseObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ThongKeServiceImpl implements ThongKeService {
    ThongKeRepository thongKeRepository;
    static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    static final DateTimeFormatter NGAY_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @Override
    public ResponseObject<?> getTongQuan(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        List<Object[]> result = thongKeRepository.getTongQuan(tuMs, denMs);
        if (result.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không có dữ liệu");
        }
        Object[] row = result.get(0);
        TongQuanDTO dto = new TongQuanDTO();
        dto.setTongDon(((Number) row[0]).longValue());
        dto.setTongDoanhThu(((Number) row[1]).longValue());
        long tongDonChuaHoanThanh = ((Number) row[2]).longValue();
        dto.setTongDoanhSo(((Number) row[3]).longValue());

        // DOANH THU DỰ KIẾN = TỔNG TẤT CẢ ĐƠN (HOÀN THÀNH + CHƯA HOÀN THÀNH)
        dto.setDoanhThuDuKien(dto.getTongDoanhThu() + tongDonChuaHoanThanh);

        // ---- CÁC KỲ CỐ ĐỊNH (GIỮ NGUYÊN) ----
        ZonedDateTime now = ZonedDateTime.now(ZONE);
        LocalDate today = now.toLocalDate();

        long startToday = today.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long endToday = today.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();
        Object[] todayData = getFirst(thongKeRepository.getDoanhThuVaSoDonTheoKhoang(startToday, endToday));
        dto.setHomNayDoanhThu(todayData != null ? ((Number) todayData[0]).longValue() : 0L);
        dto.setHomNayDon(todayData != null ? ((Number) todayData[1]).longValue() : 0L);

        LocalDate startOfWeek = today.with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        long startWeek = startOfWeek.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long endWeek = endOfWeek.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();
        Object[] weekData = getFirst(thongKeRepository.getDoanhThuVaSoDonTheoKhoang(startWeek, endWeek));
        dto.setTuanNayDoanhThu(weekData != null ? ((Number) weekData[0]).longValue() : 0L);
        dto.setTuanNayDon(weekData != null ? ((Number) weekData[1]).longValue() : 0L);

        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDate endOfMonth = startOfMonth.withDayOfMonth(startOfMonth.lengthOfMonth());
        long startMonth = startOfMonth.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long endMonth = endOfMonth.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();
        Object[] monthData = getFirst(thongKeRepository.getDoanhThuVaSoDonTheoKhoang(startMonth, endMonth));
        dto.setThangNayDoanhThu(monthData != null ? ((Number) monthData[0]).longValue() : 0L);
        dto.setThangNayDon(monthData != null ? ((Number) monthData[1]).longValue() : 0L);

        LocalDate startOfYear = today.withDayOfYear(1);
        LocalDate endOfYear = startOfYear.withDayOfYear(startOfYear.lengthOfYear());
        long startYear = startOfYear.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long endYear = endOfYear.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();
        Object[] yearData = getFirst(thongKeRepository.getDoanhThuVaSoDonTheoKhoang(startYear, endYear));
        dto.setNamNayDoanhThu(yearData != null ? ((Number) yearData[0]).longValue() : 0L);
        dto.setNamNayDon(yearData != null ? ((Number) yearData[1]).longValue() : 0L);

        return new ResponseObject<>(dto, HttpStatus.OK, "Lấy tổng quan thành công");
    }

    private Object[] getFirst(List<Object[]> list) {
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public ResponseObject<?> getDoanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        List<Object[]> rows = thongKeRepository.getDoanhThuTheoNgay(tuMs, denMs);
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (Object[] row : rows) {
            labels.add(row[0].toString());
            values.add(((Number) row[1]).longValue());
        }
        DoanhThuDTO dto = new DoanhThuDTO(labels, values);
        return new ResponseObject<>(dto, HttpStatus.OK, "Lấy doanh thu thành công");
    }

    @Override
    public ResponseObject<?> getTrangThaiDon(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        List<Object[]> rows = thongKeRepository.getTrangThaiDon(tuMs, denMs);
        long total = rows.stream().mapToLong(r -> ((Number) r[1]).longValue()).sum();

        List<TrangThaiDonDTO> list = new ArrayList<>();

        if (total == 0) {
            for (Object[] row : rows) {
                String trangThai = (String) row[0];
                long count = ((Number) row[1]).longValue();
                list.add(new TrangThaiDonDTO(trangThai, count, 0));
            }
            return new ResponseObject<>(list, HttpStatus.OK, "Lấy trạng thái đơn thành công");
        }

        // ===== Largest remainder method: đảm bảo tổng % luôn = 100 =====
        double[] exactPct = new double[rows.size()];
        int[] flooredPct = new int[rows.size()];
        int flooredSum = 0;

        for (int i = 0; i < rows.size(); i++) {
            long count = ((Number) rows.get(i)[1]).longValue();
            exactPct[i] = (count * 100.0) / total;
            flooredPct[i] = (int) Math.floor(exactPct[i]);
            flooredSum += flooredPct[i];
        }

        int remaining = 100 - flooredSum;

        Integer[] indices = new Integer[rows.size()];
        for (int i = 0; i < rows.size(); i++) indices[i] = i;

        final double[] finalExactPct = exactPct;
        final int[] finalFlooredPct = flooredPct;
        java.util.Arrays.sort(indices, (a, b) ->
                Double.compare(
                        finalExactPct[b] - finalFlooredPct[b],
                        finalExactPct[a] - finalFlooredPct[a]
                )
        );

        for (int i = 0; i < remaining; i++) {
            flooredPct[indices[i]] += 1;
        }

        for (int i = 0; i < rows.size(); i++) {
            String trangThai = (String) rows.get(i)[0];
            long count = ((Number) rows.get(i)[1]).longValue();
            list.add(new TrangThaiDonDTO(trangThai, count, flooredPct[i]));
        }

        return new ResponseObject<>(list, HttpStatus.OK, "Lấy trạng thái đơn thành công");
    }

    @Override
    public ResponseObject<?> getTopSanPham(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        List<Object[]> rows = thongKeRepository.getTopSanPham(tuMs, denMs);
        List<TopSanPhamDTO> list = new ArrayList<>();
        for (Object[] row : rows) {
            String ten = (String) row[0];
            String sku = (String) row[1];
            long soLuong = ((Number) row[2]).longValue();
            long doanhThu = ((Number) row[3]).longValue();
            list.add(new TopSanPhamDTO(ten, sku, soLuong, doanhThu));
        }
        return new ResponseObject<>(list, HttpStatus.OK, "Lấy top sản phẩm thành công");
    }

    @Override
    public ResponseObject<?> getKichCo(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        List<Object[]> rows = thongKeRepository.getKichCo(tuMs, denMs);
        long total = rows.stream().mapToLong(r -> ((Number) r[1]).longValue()).sum();
        List<KichCoDTO> list = new ArrayList<>();
        for (Object[] row : rows) {
            String size = (String) row[0];
            long soLuong = ((Number) row[1]).longValue();
            int pct = total == 0 ? 0 : (int) Math.round((soLuong * 100.0) / total);
            list.add(new KichCoDTO(size, soLuong, pct));
        }
        return new ResponseObject<>(list, HttpStatus.OK, "Lấy thống kê kích cỡ thành công");
    }

    @Override
    public ResponseObject<?> getPhuongThucThanhToan(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        List<Object[]> result = thongKeRepository.getTongTienMatChuyenKhoan(tuMs, denMs);
        PhuongThucThanhToanDTO dto = new PhuongThucThanhToanDTO();
        if (!result.isEmpty()) {
            Object[] row = result.get(0);
            dto.setTienMat(((Number) row[0]).longValue());
            dto.setChuyenKhoan(((Number) row[1]).longValue());
        }
        return new ResponseObject<>(dto, HttpStatus.OK, "Lấy phương thức thanh toán thành công");
    }

    // ========== XUẤT EXCEL BÁO CÁO THỐNG KÊ ==========
    // Style đồng bộ với file "Danh sách hóa đơn" / "Lịch làm việc" đang có trong hệ
    // thống: header nền nâu (169,130,72) chữ trắng đậm, border mỏng toàn bảng, freeze
    // pane, tiêu đề merge căn giữa. Mỗi khối dữ liệu (Tổng quan, Doanh thu theo ngày,
    // Phân bố trạng thái, Top sản phẩm, Kích cỡ, Phương thức thanh toán) có tiêu đề
    // phụ riêng, cách nhau 1 dòng trắng, cùng nằm trên 1 sheet để tiện in báo cáo.
    @Override
    public ResponseObject<byte[]> xuatExcelThongKe(LocalDate tuNgay, LocalDate denNgay) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("ThongKe");

            // ================= STYLE DÙNG CHUNG =================
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle subTitleStyle = workbook.createCellStyle();
            Font subTitleFont = workbook.createFont();
            subTitleFont.setBold(true);
            subTitleFont.setFontHeightInPoints((short) 12);
            subTitleFont.setColor(IndexedColors.WHITE.getIndex());
            subTitleStyle.setFont(subTitleFont);
            subTitleStyle.setAlignment(HorizontalAlignment.LEFT);
            subTitleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            subTitleStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(124, 92, 44), null));
            subTitleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle noteStyle = workbook.createCellStyle();
            Font noteFont = workbook.createFont();
            noteFont.setItalic(true);
            noteFont.setColor(IndexedColors.DARK_RED.getIndex());
            noteStyle.setFont(noteFont);
            noteStyle.setAlignment(HorizontalAlignment.LEFT);
            noteStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(169, 130, 72), null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorders(headerStyle);

            CellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setAlignment(HorizontalAlignment.CENTER);
            centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorders(centerStyle);

            CellStyle leftStyle = workbook.createCellStyle();
            leftStyle.setAlignment(HorizontalAlignment.LEFT);
            leftStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorders(leftStyle);

            CellStyle moneyStyle = workbook.createCellStyle();
            moneyStyle.setAlignment(HorizontalAlignment.RIGHT);
            moneyStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            moneyStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0 \"đ\""));
            setBorders(moneyStyle);

            int rowIndex = 0;

            // ================= TITLE =================
            Row titleRow = sheet.createRow(rowIndex++);
            titleRow.setHeightInPoints(32);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("BÁO CÁO THỐNG KÊ DOANH THU");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            Row noteRow = sheet.createRow(rowIndex++);
            noteRow.setHeightInPoints(18);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("* Khoảng thời gian: " + tuNgay.format(NGAY_FMT) + " - " + denNgay.format(NGAY_FMT));
            noteCell.setCellStyle(noteStyle);
            sheet.addMergedRegion(new CellRangeAddress(noteRow.getRowNum(), noteRow.getRowNum(), 0, 3));
            rowIndex++; // dòng trắng

            // ================= KHỐI 1: TỔNG QUAN =================
            long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
            long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

            List<Object[]> tongQuanRows = thongKeRepository.getTongQuan(tuMs, denMs);
            rowIndex = ghiTieuDeKhoi(sheet, rowIndex, subTitleStyle, "1. TỔNG QUAN DOANH THU", 3);

            if (!tongQuanRows.isEmpty()) {
                Object[] r = tongQuanRows.get(0);
                long tongDon = ((Number) r[0]).longValue();
                long tongDoanhThu = ((Number) r[1]).longValue();
                long duKien = ((Number) r[2]).longValue();
                long tongDoanhSo = ((Number) r[3]).longValue();

                rowIndex = ghiDongChiTieu(sheet, rowIndex, centerStyle, moneyStyle, "Tổng đơn hàng", String.valueOf(tongDon), false);
                rowIndex = ghiDongChiTieu(sheet, rowIndex, centerStyle, moneyStyle, "Tổng doanh thu", String.valueOf(tongDoanhThu), true);
                rowIndex = ghiDongChiTieu(sheet, rowIndex, centerStyle, moneyStyle, "Doanh thu dự kiến", String.valueOf(tongDoanhThu + duKien), true);
                rowIndex = ghiDongChiTieu(sheet, rowIndex, centerStyle, moneyStyle, "Tổng doanh số", String.valueOf(tongDoanhSo), true);
            }
            rowIndex++; // dòng trắng

            // ================= KHỐI 2: DOANH THU THEO NGÀY =================
            List<Object[]> doanhThuNgayRows = thongKeRepository.getDoanhThuTheoNgay(tuMs, denMs);
            rowIndex = ghiTieuDeKhoi(sheet, rowIndex, subTitleStyle, "2. DOANH THU THEO NGÀY", 1);

            Row dtHeaderRow = sheet.createRow(rowIndex++);
            ghiHeaderRow(dtHeaderRow, headerStyle, "Ngày", "Doanh thu");

            for (Object[] r : doanhThuNgayRows) {
                Row dr = sheet.createRow(rowIndex++);
                Cell c0 = dr.createCell(0);
                c0.setCellValue(r[0].toString());
                c0.setCellStyle(centerStyle);
                Cell c1 = dr.createCell(1);
                c1.setCellValue(((Number) r[1]).doubleValue());
                c1.setCellStyle(moneyStyle);
            }
            rowIndex++; // dòng trắng

            // ================= KHỐI 3: PHÂN BỐ TRẠNG THÁI ĐƠN =================
            List<Object[]> trangThaiRows = thongKeRepository.getTrangThaiDon(tuMs, denMs);
            rowIndex = ghiTieuDeKhoi(sheet, rowIndex, subTitleStyle, "3. PHÂN BỐ TRẠNG THÁI ĐƠN HÀNG", 1);

            Row ttHeaderRow = sheet.createRow(rowIndex++);
            ghiHeaderRow(ttHeaderRow, headerStyle, "Trạng thái", "Số đơn");

            for (Object[] r : trangThaiRows) {
                Row tr = sheet.createRow(rowIndex++);
                Cell c0 = tr.createCell(0);
                c0.setCellValue(tenTrangThai((String) r[0]));
                c0.setCellStyle(leftStyle);
                Cell c1 = tr.createCell(1);
                c1.setCellValue(((Number) r[1]).longValue());
                c1.setCellStyle(centerStyle);
            }
            rowIndex++; // dòng trắng

            // ================= KHỐI 4: TOP 5 SẢN PHẨM BÁN CHẠY =================
            List<Object[]> topSpRows = thongKeRepository.getTopSanPham(tuMs, denMs);
            rowIndex = ghiTieuDeKhoi(sheet, rowIndex, subTitleStyle, "4. TOP 5 SẢN PHẨM BÁN CHẠY", 3);

            Row spHeaderRow = sheet.createRow(rowIndex++);
            ghiHeaderRow(spHeaderRow, headerStyle, "Tên sản phẩm", "Mã SP", "Số lượng bán", "Doanh thu");

            for (Object[] r : topSpRows) {
                Row sr = sheet.createRow(rowIndex++);
                Cell c0 = sr.createCell(0);
                c0.setCellValue((String) r[0]);
                c0.setCellStyle(leftStyle);
                Cell c1 = sr.createCell(1);
                c1.setCellValue((String) r[1]);
                c1.setCellStyle(centerStyle);
                Cell c2 = sr.createCell(2);
                c2.setCellValue(((Number) r[2]).longValue());
                c2.setCellStyle(centerStyle);
                Cell c3 = sr.createCell(3);
                c3.setCellValue(((Number) r[3]).doubleValue());
                c3.setCellStyle(moneyStyle);
            }
            rowIndex++; // dòng trắng

            // ================= KHỐI 5: THỐNG KÊ THEO KÍCH CỠ =================
            List<Object[]> kichCoRows = thongKeRepository.getKichCo(tuMs, denMs);
            rowIndex = ghiTieuDeKhoi(sheet, rowIndex, subTitleStyle, "5. THỐNG KÊ THEO KÍCH CỠ", 1);

            Row kcHeaderRow = sheet.createRow(rowIndex++);
            ghiHeaderRow(kcHeaderRow, headerStyle, "Kích cỡ", "Số lượng bán");

            for (Object[] r : kichCoRows) {
                Row kr = sheet.createRow(rowIndex++);
                Cell c0 = kr.createCell(0);
                c0.setCellValue((String) r[0]);
                c0.setCellStyle(centerStyle);
                Cell c1 = kr.createCell(1);
                c1.setCellValue(((Number) r[1]).longValue());
                c1.setCellStyle(centerStyle);
            }
            rowIndex++; // dòng trắng

            // ================= KHỐI 6: PHƯƠNG THỨC THANH TOÁN =================
            List<Object[]> pttRows = thongKeRepository.getTongTienMatChuyenKhoan(tuMs, denMs);
            rowIndex = ghiTieuDeKhoi(sheet, rowIndex, subTitleStyle, "6. TỔNG TIỀN THEO PHƯƠNG THỨC THANH TOÁN", 1);

            Row pttHeaderRow = sheet.createRow(rowIndex++);
            ghiHeaderRow(pttHeaderRow, headerStyle, "Phương thức", "Số tiền");

            if (!pttRows.isEmpty()) {
                Object[] r = pttRows.get(0);
                rowIndex = ghiDongChiTieu(sheet, rowIndex, centerStyle, moneyStyle, "Tiền mặt", ((Number) r[0]).toString(), true);
                rowIndex = ghiDongChiTieu(sheet, rowIndex, centerStyle, moneyStyle, "Chuyển khoản", ((Number) r[1]).toString(), true);
            }

            // ================= ĐỘ RỘNG CỘT & FREEZE PANE =================
            sheet.setColumnWidth(0, 30 * 256);
            sheet.setColumnWidth(1, 18 * 256);
            sheet.setColumnWidth(2, 18 * 256);
            sheet.setColumnWidth(3, 20 * 256);
            sheet.createFreezePane(0, 3);

            workbook.write(out);
            return new ResponseObject<>(out.toByteArray(), HttpStatus.OK, "Xuất Excel thống kê thành công");

        } catch (IOException e) {
            return new ResponseObject<>(null, HttpStatus.INTERNAL_SERVER_ERROR, "Xuất Excel thống kê thất bại");
        }
    }

    // ----- Helper: ghi tiêu đề 1 khối dữ liệu, merge theo số cột -----
    private int ghiTieuDeKhoi(XSSFSheet sheet, int rowIndex, CellStyle style, String tenKhoi, int lastCol) {
        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(22);
        for (int i = 0; i <= lastCol; i++) {
            Cell c = row.createCell(i);
            c.setCellStyle(style);
        }
        row.getCell(0).setCellValue(tenKhoi);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, 0, lastCol));
        return rowIndex + 1;
    }

    // ----- Helper: ghi 1 dòng "tên chỉ tiêu - giá trị" (dùng cho khối Tổng quan, Phương thức thanh toán) -----
    private int ghiDongChiTieu(XSSFSheet sheet, int rowIndex, CellStyle centerStyle, CellStyle moneyStyle,
                               String tenChiTieu, String giaTri, boolean laTien) {
        Row row = sheet.createRow(rowIndex);
        Cell c0 = row.createCell(0);
        c0.setCellValue(tenChiTieu);
        c0.setCellStyle(centerStyle);
        Cell c1 = row.createCell(1);
        if (laTien) {
            c1.setCellValue(Double.parseDouble(giaTri));
            c1.setCellStyle(moneyStyle);
        } else {
            c1.setCellValue(giaTri);
            c1.setCellStyle(centerStyle);
        }
        return rowIndex + 1;
    }

    // ----- Helper: ghi 1 dòng header cho bảng con -----
    private void ghiHeaderRow(Row row, CellStyle headerStyle, String... headers) {
        for (int i = 0; i < headers.length; i++) {
            Cell c = row.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }
    }

    // ----- Helper: border mỏng 4 cạnh -----
    private void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    // ----- Helper: đổi enum trạng thái sang tiếng Việt hiển thị -----
    private String tenTrangThai(String trangThai) {
        if (trangThai == null) return "";
        switch (trangThai) {
            case "CHO_XAC_NHAN": return "Chờ xác nhận";
            case "DA_XAC_NHAN": return "Đã xác nhận";
            case "CHO_GIAO_HANG": return "Chờ giao hàng";
            case "DANG_GIAO_HANG": return "Đang giao hàng";
            case "DA_GIAO_HANG": return "Đã giao hàng";
            case "DA_HOAN_THANH": return "Đã hoàn thành";
            case "DA_HUY": return "Đã hủy";
            case "YEU_CAU_HUY": return "Yêu cầu hủy";
            case "DA_HOAN_TIEN": return "Đã hoàn tiền";
            default: return trangThai;
        }
    }
}