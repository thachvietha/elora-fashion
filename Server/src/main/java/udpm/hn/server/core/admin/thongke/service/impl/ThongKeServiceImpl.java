package udpm.hn.server.core.admin.thongke.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.admin.thongke.repository.ThongKeRepository;
import udpm.hn.server.core.admin.thongke.service.ThongKeService;
import udpm.hn.server.core.common.base.ResponseObject;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ThongKeServiceImpl implements ThongKeService {
    ThongKeRepository thongKeRepository;
    static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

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
        // Bước 1: tính % thật (có phần thập phân), làm tròn XUỐNG (floor) cho từng dòng
        double[] exactPct = new double[rows.size()];
        int[] flooredPct = new int[rows.size()];
        int flooredSum = 0;

        for (int i = 0; i < rows.size(); i++) {
            long count = ((Number) rows.get(i)[1]).longValue();
            exactPct[i] = (count * 100.0) / total;
            flooredPct[i] = (int) Math.floor(exactPct[i]);
            flooredSum += flooredPct[i];
        }

        // Bước 2: phần % còn thiếu (do làm tròn xuống) cần phân bổ thêm 1% cho các dòng
        // có phần thập phân (remainder) lớn nhất, cho đến khi tổng đúng 100
        int remaining = 100 - flooredSum;

        // Sắp xếp chỉ số theo phần thập phân giảm dần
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

        // Bước 3: build kết quả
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
}