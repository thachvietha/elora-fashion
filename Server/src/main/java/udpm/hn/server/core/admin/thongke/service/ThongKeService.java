package udpm.hn.server.core.admin.thongke.service;

import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.common.base.ResponseObject;
import java.time.LocalDate;
import java.util.List;

public interface ThongKeService {
    ResponseObject<?> getTongQuan(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getDoanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getTrangThaiDon(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getTopSanPham(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getKichCo(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getPhuongThucThanhToan(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<byte[]> xuatExcelThongKe(LocalDate tuNgay, LocalDate denNgay);
}