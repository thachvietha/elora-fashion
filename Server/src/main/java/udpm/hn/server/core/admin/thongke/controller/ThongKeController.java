package udpm.hn.server.core.admin.thongke.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.admin.thongke.service.ThongKeService;
import udpm.hn.server.core.common.base.ResponseObject;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/thong-ke")
@RequiredArgsConstructor
public class ThongKeController {

    private final ThongKeService service;

    @GetMapping("/summary")
    public ResponseObject<List<SummaryCardDTO>> getSummary() {
        return service.getSummary();
    }

    @GetMapping("/revenue-chart")
    public ResponseObject<RevenueChartDTO> getRevenueChart(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false, defaultValue = "month") String ky) {
        return service.getRevenueChart(tuNgay, denNgay, ky);
    }

    @GetMapping("/order-status")
    public ResponseObject<OrderStatusDTO> getOrderStatus(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false, defaultValue = "month") String ky) {
        return service.getOrderStatus(tuNgay, denNgay, ky);
    }

    @GetMapping("/top-products")
    public ResponseObject<List<TopProductDTO>> getTopProducts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false, defaultValue = "month") String ky,
            @RequestParam(defaultValue = "5") int limit) {
        return service.getTopProducts(tuNgay, denNgay, ky, limit);
    }

    @GetMapping("/size-distribution")
    public ResponseObject<SizeDistributionDTO> getSizeDistribution(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            @RequestParam(required = false, defaultValue = "month") String ky) {
        return service.getSizeDistribution(tuNgay, denNgay, ky);
    }
}