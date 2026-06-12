package udpm.hn.server.core.admin.thongke.service;

import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.common.base.ResponseObject;
import java.time.LocalDate;
import java.util.List;

public interface ThongKeService {
    ResponseObject<List<SummaryCardDTO>> getSummary();
    ResponseObject<RevenueChartDTO> getRevenueChart(LocalDate tuNgay, LocalDate denNgay, String ky);
    ResponseObject<OrderStatusDTO> getOrderStatus(LocalDate tuNgay, LocalDate denNgay, String ky);
    ResponseObject<List<TopProductDTO>> getTopProducts(LocalDate tuNgay, LocalDate denNgay, String ky, int limit);
    ResponseObject<SizeDistributionDTO> getSizeDistribution(LocalDate tuNgay, LocalDate denNgay, String ky);
}