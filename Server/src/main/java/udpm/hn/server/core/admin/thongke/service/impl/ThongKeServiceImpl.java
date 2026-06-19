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
        dto.setDoanhThuThucTe(((Number) row[2]).longValue());
        dto.setDoanhThuDuKien(((Number) row[3]).longValue());

        // Các kỳ cố định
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
        for (Object[] row : rows) {
            String trangThai = (String) row[0];
            long count = ((Number) row[1]).longValue();
            int pct = total == 0 ? 0 : (int) Math.round((count * 100.0) / total);
            list.add(new TrangThaiDonDTO(trangThai, count, pct));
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
    public ResponseObject<Long> getTongDoanhSo(LocalDate tuNgay, LocalDate denNgay) {
        long tuMs = tuNgay.atStartOfDay(ZONE).toInstant().toEpochMilli();
        long denMs = denNgay.atTime(23, 59, 59).atZone(ZONE).toInstant().toEpochMilli();

        Long result = thongKeRepository.getTongDoanhSo(tuMs, denMs);
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy tổng doanh số thành công");
    }
}