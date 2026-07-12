package udpm.hn.server.core.admin.thongke.service;

import java.time.LocalDate;
import udpm.hn.server.core.admin.thongke.dto.*;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ThongKeService {
    ResponseObject<?> getTongQuan(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getDoanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getTrangThaiDon(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getTopSanPham(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getKichCo(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<?> getPhuongThucThanhToan(LocalDate tuNgay, LocalDate denNgay);
    ResponseObject<byte[]> xuatExcelThongKe(LocalDate tuNgay, LocalDate denNgay);
}