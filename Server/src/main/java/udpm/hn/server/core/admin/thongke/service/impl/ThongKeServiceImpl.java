package udpm.hn.server.core.admin.thongke.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.admin.thongke.repository.ThongKeRepository;
import udpm.hn.server.core.admin.thongke.service.ThongKeService;
import udpm.hn.server.core.common.base.ResponseObject;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ThongKeServiceImpl implements ThongKeService {
    private final ThongKeRepository repository;

    private static final Map<String, String> TRANG_THAI_LABEL;

    static {
        TRANG_THAI_LABEL = new LinkedHashMap<>();
        TRANG_THAI_LABEL.put("CHO_XAC_NHAN",   "Chờ xác nhận");
        TRANG_THAI_LABEL.put("DA_XAC_NHAN",    "Đã xác nhận");
        TRANG_THAI_LABEL.put("CHO_GIAO_HANG",  "Chờ giao hàng");
        TRANG_THAI_LABEL.put("DANG_GIAO_HANG", "Đang giao hàng");
        TRANG_THAI_LABEL.put("DA_GIAO_HANG",   "Đã giao hàng");
        TRANG_THAI_LABEL.put("DA_HOAN_THANH",  "Hoàn thành");
        TRANG_THAI_LABEL.put("DA_HUY",         "Đã hủy");
    }

    private LocalDateTime startOfDay(LocalDate date) {
        return date != null ? date.atStartOfDay() : null;
    }

    private LocalDateTime endOfDay(LocalDate date) {
        return date != null ? date.atTime(LocalTime.MAX) : null;
    }

    private String formatCurrency(Long amount) {
        if (amount == null || amount <= 0) return "0 ₫";
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return formatter.format(amount);
    }

    private SummaryCardDTO buildCard(String title, LocalDate from, LocalDate to) {
        LocalDateTime fromTime = startOfDay(from);
        LocalDateTime toTime = endOfDay(to);

        Long revenue    = repository.getTotalRevenue(fromTime, toTime);
        Integer products = repository.getTotalProductsSold(fromTime, toTime);
        Integer orders  = repository.getTotalOrders(fromTime, toTime);
        Integer success = repository.getSuccessOrders(fromTime, toTime);
        Integer cancel  = repository.getCancelOrders(fromTime, toTime);
        Integer pending = repository.getPendingOrders(fromTime, toTime);

        return new SummaryCardDTO(title, formatCurrency(revenue), products, orders, success, cancel, pending);
    }

    private LocalDateTime[] getDateRange(LocalDate tuNgay, LocalDate denNgay, String ky) {
        if (tuNgay != null && denNgay != null) {
            return new LocalDateTime[]{startOfDay(tuNgay), endOfDay(denNgay)};
        }

        LocalDate now = LocalDate.now();
        LocalDate start, end;
        String period = (ky != null) ? ky.toLowerCase() : "month";

        switch (period) {
            case "today":
                start = end = now;
                break;
            case "week":
                start = now.with(DayOfWeek.MONDAY);
                end = start.plusDays(6);
                break;
            case "year":
                start = now.withDayOfYear(1);
                end = start.withDayOfYear(start.lengthOfYear());
                break;
            default:
                start = now.withDayOfMonth(1);
                end = start.withDayOfMonth(start.lengthOfMonth());
        }
        return new LocalDateTime[]{startOfDay(start), endOfDay(end)};
    }

    private boolean groupByDay(LocalDate tuNgay, LocalDate denNgay, String ky) {
        if (tuNgay != null && denNgay != null) {
            return !tuNgay.plusDays(31).isBefore(denNgay);
        }
        String period = (ky != null) ? ky.toLowerCase() : "month";
        return period.equals("today") || period.equals("week");
    }

    @Override
    public ResponseObject<List<SummaryCardDTO>> getSummary() {
        LocalDate now = LocalDate.now();
        List<SummaryCardDTO> cards = Arrays.asList(
                buildCard("Hôm nay",   now, now),
                buildCard("Tuần này",  now.with(DayOfWeek.MONDAY), now.with(DayOfWeek.MONDAY).plusDays(6)),
                buildCard("Tháng này", now.withDayOfMonth(1), now.withDayOfMonth(now.lengthOfMonth())),
                buildCard("Năm nay",   now.withDayOfYear(1), now.withDayOfYear(now.lengthOfYear()))
        );
        return new ResponseObject<>(cards, HttpStatus.OK, "Lấy thống kê thành công");
    }

    @Override
    public ResponseObject<RevenueChartDTO> getRevenueChart(LocalDate tuNgay, LocalDate denNgay, String ky) {
        LocalDateTime[] range = getDateRange(tuNgay, denNgay, ky);
        boolean byDay = groupByDay(tuNgay, denNgay, ky);

        List<Object[]> rows = byDay
                ? repository.getDailyRevenue(range[0], range[1])
                : repository.getMonthlyRevenue(range[0], range[1]);

        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();

        for (Object[] row : rows) {
            labels.add(row[0].toString());
            data.add(((Number) row[1]).longValue());
        }

        if (labels.isEmpty()) {
            labels.add("Chưa có dữ liệu");
            data.add(0L);
        }

        return new ResponseObject<>(new RevenueChartDTO(labels, data), HttpStatus.OK, "Thành công");
    }

    @Override
    public ResponseObject<OrderStatusDTO> getOrderStatus(LocalDate tuNgay, LocalDate denNgay, String ky) {
        LocalDateTime[] range = getDateRange(tuNgay, denNgay, ky);
        List<Object[]> rows = repository.getOrderStatusDistribution(range[0], range[1]);

        // Khởi tạo đủ 7 trạng thái theo thứ tự, mặc định = 0
        Map<String, Long> result = new LinkedHashMap<>();
        TRANG_THAI_LABEL.forEach((k, v) -> result.put(v, 0L));

        // Ghi đè bằng dữ liệu thực từ DB
        for (Object[] row : rows) {
            String enumKey = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            String label = TRANG_THAI_LABEL.getOrDefault(enumKey, enumKey);
            result.put(label, count);
        }

        return new ResponseObject<>(new OrderStatusDTO(result), HttpStatus.OK, "Thành công");
    }

    @Override
    public ResponseObject<List<TopProductDTO>> getTopProducts(LocalDate tuNgay, LocalDate denNgay, String ky, int limit) {
        LocalDateTime[] range = getDateRange(tuNgay, denNgay, ky);
        List<Object[]> rows = repository.getTopProducts(range[0], range[1], limit);

        List<TopProductDTO> list = new ArrayList<>();
        for (Object[] row : rows) {
            String name = (String) row[0];
            Long sold = ((Number) row[1]).longValue();
            BigDecimal totalAmount = row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO;
            list.add(new TopProductDTO(name, sold, formatCurrency(totalAmount.longValue())));
        }

        return new ResponseObject<>(list, HttpStatus.OK, "Thành công");
    }

    @Override
    public ResponseObject<SizeDistributionDTO> getSizeDistribution(LocalDate tuNgay, LocalDate denNgay, String ky) {
        LocalDateTime[] range = getDateRange(tuNgay, denNgay, ky);
        List<Object[]> rows = repository.getSizeDistribution(range[0], range[1]);

        List<String> sizes = new ArrayList<>();
        List<Long> counts = new ArrayList<>();

        for (Object[] row : rows) {
            sizes.add((String) row[0]);
            counts.add(((Number) row[1]).longValue());
        }

        return new ResponseObject<>(new SizeDistributionDTO(sizes, counts), HttpStatus.OK, "Thành công");
    }
}