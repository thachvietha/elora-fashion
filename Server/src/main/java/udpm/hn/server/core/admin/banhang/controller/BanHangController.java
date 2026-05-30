package udpm.hn.server.core.admin.banhang.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.banhang.dto.request.SearchKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThemKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThemSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.service.BanHangService;
import udpm.hn.server.core.admin.banhang.service.KhachHangService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping(MappingConstants.API_ADMIN_BAN_HANG)
public class BanHangController {
    BanHangService banHangService;
    KhachHangService khachHangService;

    @GetMapping()
    public ResponseEntity<?> getAllHoaDonCho() {
        return Helper.createResponseEntity(banHangService.dahhSachHoaDonCho());
    }
    @GetMapping("/khach-hang")
    public ResponseEntity<?> getAllKhachHangBanHang(SearchKhachHangBanHangRequest request) {
        return Helper.createResponseEntity(khachHangService.getAllKhachHangBanHang(request));
    }
    @PostMapping("/khach-hang")
    public ResponseEntity<?> addKhachHangBanHang(@RequestBody ThemKhachHangBanHangRequest request) {
        return Helper.createResponseEntity(khachHangService.themKhachHang(request));
    }
    @PostMapping()
    public ResponseEntity<?> taoHoaDonCho() {
        return Helper.createResponseEntity(banHangService.taoHoaDonCho());
    }
    @PatchMapping("/{id}")
    public ResponseEntity<?> xoaHoaDonCho(@PathVariable String id) {
        return Helper.createResponseEntity(banHangService.xoaHoaDonCho(id));
    }
    @GetMapping("/san-pham")
    public ResponseEntity<?> getAllSanPhamChonGioHang(ThemSanPhamGioHangRequest request) {
        return Helper.createResponseEntity(banHangService.chonSanPhamAddGioHang(request));
    }
}
