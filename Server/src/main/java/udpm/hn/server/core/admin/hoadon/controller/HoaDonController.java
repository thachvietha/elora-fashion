package udpm.hn.server.core.admin.hoadon.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.service.HoaDonService;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangExportExcelRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

import java.util.Base64;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_HOA_DON)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HoaDonController {

    HoaDonService hoaDonService;

    @GetMapping()
    public ResponseEntity<?> getHoaDonAll(SearchHoaDonRequest request) {
        return Helper.createResponseEntity(hoaDonService.getAllHoaDon(request));
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getHoaDonById(@PathVariable String id) {
        return Helper.createResponseEntity(hoaDonService.getHoaDonDetail(id));
    }
    @PostMapping("/export-excel")
    public ResponseEntity<byte[]> exportHoaDon(
            @ModelAttribute SearchHoaDonXuatExcelRequest request) {
        ResponseObject<byte[]> response = hoaDonService.xuatExcelHoaDon(request);
        if (!response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_hoa_don.xlsx")
                .contentType(
                        MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(response.getData());
    }
    @GetMapping("/{id}/lich-su-thanh-toan")
    public ResponseEntity<?> getLichSuThanhToanHoaDonById(@PathVariable String id) {
        return Helper.createResponseEntity(hoaDonService.getLichSuThanhToanHoaDonDetail(id));
    }
    @GetMapping("/{id}/lich-su-hoa-don")
    public ResponseEntity<?> getLichSuHoaDonById(@PathVariable String id, SearchLichSuHoaDonRequest request) {
        return Helper.createResponseEntity(hoaDonService.getLichSuThaoTacHoaDon(id,request));
    }

    @GetMapping("/{id}/san-pham")
    public ResponseEntity<?> getSanPhamHoaDonById(@PathVariable String id, SanPhamHoaDonChiTietRequest request) {
        return Helper.createResponseEntity(hoaDonService.getHoaDonSanPham(id,request));
    }

    @GetMapping("/mau-sac-combobox")
    public ResponseEntity<?> getAllMauSacCombobox() {
        return Helper.createResponseEntity(hoaDonService.getAllMauSacCombobox());
    }
    @GetMapping("/kich-co-combobox")
    public ResponseEntity<?> getAllKichCoCombobox() {
        return Helper.createResponseEntity(hoaDonService.getAllKichCoCombobox());
    }
    @GetMapping("/{id}/in-hoa-don")
    public ResponseEntity<byte[]> inHoaDon(@PathVariable String id) {
        ResponseObject<?> response = hoaDonService.inHoaDon(id);
        if (!response.isSuccess()) {
            return ResponseEntity.badRequest().build();
        }
        byte[] pdfBytes = Base64.getDecoder().decode((String) response.getData());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"hoadon.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
