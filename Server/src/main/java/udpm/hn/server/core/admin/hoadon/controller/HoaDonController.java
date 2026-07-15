package udpm.hn.server.core.admin.hoadon.controller;

import java.util.Base64;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.hoadon.dto.request.ChuyenTrangThaiHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonSoLuongRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.UpdateThongTinHoaDonNguoiNhanRequest;
import udpm.hn.server.core.admin.hoadon.service.HoaDonService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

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

    @GetMapping("/v2")
    public ResponseEntity<?> getHoaDonAllV2(SearchHoaDonRequest request) {
        return Helper.createResponseEntity(hoaDonService.getAllHoaDonV2(request));
    }

    @GetMapping("/so-luong-trang-thai")
    public ResponseEntity<?> getSoLuongTrangThai(SearchHoaDonSoLuongRequest request) {
        return Helper.createResponseEntity(hoaDonService.hienThiSoLuongDon(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getHoaDonById(@PathVariable String id) {
        return Helper.createResponseEntity(hoaDonService.getHoaDonDetail(id));
    }

    @PostMapping("/export-excel")
    public ResponseEntity<byte[]> exportHoaDon(@ModelAttribute SearchHoaDonXuatExcelRequest request) {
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
    public ResponseEntity<?> getLichSuDonById(
            @PathVariable String id, SearchLichSuHoaDonRequest request) {
        return Helper.createResponseEntity(hoaDonService.getLichSuThaoTacHoaDon(id, request));
    }

    @GetMapping("/{id}/san-pham")
    public ResponseEntity<?> getSanPhamHoaDonById(
            @PathVariable String id, SanPhamHoaDonChiTietRequest request) {
        return Helper.createResponseEntity(hoaDonService.getHoaDonSanPham(id, request));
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
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"hoa-don-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PatchMapping("/{id}/da-xac-nhan")
    public ResponseEntity<?> chuyenTTChoXacNhanSangDaXacNhan(
            @PathVariable String id, @RequestBody ChuyenTrangThaiHoaDonRequest request) {
        return Helper.createResponseEntity(
                hoaDonService.chuyenTTTuChoXacNhanSangDaXacNhan(id, request));
    }

    @PatchMapping("/{id}/cho-giao-hang")
    public ResponseEntity<?> chuyenTTDaXacNhanSangChoGiaoHang(
            @PathVariable String id, @RequestBody ChuyenTrangThaiHoaDonRequest request) {
        return Helper.createResponseEntity(
                hoaDonService.chuyenTTTuDaXacNhanSangChoGiaoHang(id, request));
    }

    @PatchMapping("/{id}/dang-giao-hang")
    public ResponseEntity<?> chuyenTTChoGiaoHangSangDaGiaoHang(
            @PathVariable String id, @RequestBody ChuyenTrangThaiHoaDonRequest request) {
        return Helper.createResponseEntity(
                hoaDonService.chuyenTTTuChoGiaoHangSangDangGiaoHang(id, request));
    }

    @PatchMapping("/{id}/da-giao-hang")
    public ResponseEntity<?> chuyenTTDangGiaoHangSangDaGiaoHang(
            @PathVariable String id, @RequestBody ChuyenTrangThaiHoaDonRequest request) {
        return Helper.createResponseEntity(
                hoaDonService.chuyenTTTuDangGiaoHangSangDaGiaoHang(id, request));
    }

    @PatchMapping("/{id}/da-hoan-thanh")
    public ResponseEntity<?> chuyenTTDaGiaoHangSangDaHoanThanh(
            @PathVariable String id, @RequestBody ChuyenTrangThaiHoaDonRequest request) {
        return Helper.createResponseEntity(
                hoaDonService.chuyenTTTuDaGiaoHangSangDaHoanThanh(id, request));
    }

    @PatchMapping("/{id}/da-huy")
    public ResponseEntity<?> chuyenTTChoXacNhanSangHuy(
            @PathVariable String id, @RequestBody ChuyenTrangThaiHoaDonRequest request) {
        return Helper.createResponseEntity(hoaDonService.chuyenTTChoXacNhanSangHuy(id, request));
    }

    @PostMapping("/{id}/mua-lai")
    public ResponseEntity<?> muaLai(@PathVariable String id) {
        return Helper.createResponseEntity(hoaDonService.muaLai(id));
    }

    @PatchMapping("/{id}/hoan-tien")
    public ResponseEntity<?> hoanTien(@PathVariable String id) {
        return Helper.createResponseEntity(hoaDonService.hoanTien(id));
    }

    @PatchMapping("/{id}/thay-doi-thong-tin")
    public ResponseEntity<?> thayDoiThongTinMuaHang(@PathVariable String id, @RequestBody UpdateThongTinHoaDonNguoiNhanRequest request) {
        return Helper.createResponseEntity(hoaDonService.thayDoiThongTinNhanHang1Lan(id,request));
    }

}
