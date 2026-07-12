package udpm.hn.server.core.admin.thongke.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.thongke.service.ThongKeService;
import udpm.hn.server.core.common.base.ResponseObject;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/thong-ke")
@RequiredArgsConstructor
public class ThongKeController {

    private final ThongKeService thongKeService;

    @GetMapping("/tong-quan")
    public ResponseEntity<ResponseObject<?>> getTongQuan(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return ResponseEntity.ok(thongKeService.getTongQuan(tuNgay, denNgay));
    }

    @GetMapping("/doanh-thu")
    public ResponseEntity<ResponseObject<?>> getDoanhThu(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return ResponseEntity.ok(thongKeService.getDoanhThuTheoNgay(tuNgay, denNgay));
    }

    @GetMapping("/trang-thai-don")
    public ResponseEntity<ResponseObject<?>> getTrangThaiDon(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return ResponseEntity.ok(thongKeService.getTrangThaiDon(tuNgay, denNgay));
    }

    @GetMapping("/top-san-pham")
    public ResponseEntity<ResponseObject<?>> getTopSanPham(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return ResponseEntity.ok(thongKeService.getTopSanPham(tuNgay, denNgay));
    }

    @GetMapping("/kich-co")
    public ResponseEntity<ResponseObject<?>> getKichCo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return ResponseEntity.ok(thongKeService.getKichCo(tuNgay, denNgay));
    }
    @GetMapping("/phuong-thuc-thanh-toan")
    public ResponseEntity<ResponseObject<?>> getPhuongThucThanhToan(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return ResponseEntity.ok(thongKeService.getPhuongThucThanhToan(tuNgay, denNgay));
    }
    @GetMapping("/xuat-excel")
    public ResponseEntity<byte[]> xuatExcelThongKe(
            @RequestParam LocalDate tuNgay,
            @RequestParam LocalDate denNgay) {
        ResponseObject<byte[]> res = thongKeService.xuatExcelThongKe(tuNgay, denNgay);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=BaoCaoThongKe.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(res.getData());
    }
}