package udpm.hn.server.core.admin.dotgiamgia.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADAddChiTietDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADCreateDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADIdChiTietDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADIdDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADUpdateDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchSanPhamTrongDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchSanPhamChiTietTrongDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.response.ADDotGiamGiaDetailResponse;
import udpm.hn.server.core.admin.dotgiamgia.service.ADDotGiamGiaService;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping("/api/v1/admin/dot-giam-gia")
@RequiredArgsConstructor
public class ADDotGiamGiaController {

    private final ADDotGiamGiaService service;

    @GetMapping("getAll")
    public ResponseEntity<?> layTatCa(@ModelAttribute ADSearchDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.layTatCa(request));
    }

    @GetMapping("/detail")
    public ResponseEntity<?> timTheoId(@Valid @ModelAttribute ADIdDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.timTheoId(request.getId()));
    }

    @PostMapping
    public ResponseEntity<?> taoDotGiamGia(
            @Valid @RequestBody ADCreateDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.taoDotGiamGia(request));
    }

    @PostMapping("/cap-nhat")
    public ResponseEntity<?> capNhatDotGiamGia(
            @Valid @RequestBody ADUpdateDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.capNhatDotGiamGia(request.getId(), request));
    }

    @PostMapping("/xoa")
    public ResponseEntity<?> xoaMemDotGiamGia(@Valid @RequestBody ADIdDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.xoaMemDotGiamGia(request.getId()));
    }

    @PutMapping("/change-status/{id}")
    public ResponseEntity<?> thayDoiTrangThai(@org.springframework.web.bind.annotation.PathVariable String id, @org.springframework.web.bind.annotation.RequestParam udpm.hn.server.infrastructure.constant.EntityStatus status) {
        return Helper.createResponseEntity(service.thayDoiTrangThai(id, status));
    }

    @PostMapping("/chi-tiet")
    public ResponseEntity<?> themChiTietDotGiamGia(
            @Valid @RequestBody ADAddChiTietDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.themChiTietDotGiamGia(request.getDotGiamGiaId(), request));
    }

    @PostMapping("/chi-tiet/cap-nhat")
    public ResponseEntity<?> capNhatChiTietDotGiamGia(
            @Valid @RequestBody ADAddChiTietDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.capNhatChiTietDotGiamGia(request.getChiTietDotGiamGiaId(), request));
    }

    @PostMapping("/chi-tiet/xoa")
    public ResponseEntity<?> xoaMemChiTietDotGiamGia(@Valid @RequestBody ADIdChiTietDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.xoaMemChiTietDotGiamGia(request.getChiTietDotGiamGiaId()));
    }

    @GetMapping("/san-pham-chi-tiet")
    public ResponseEntity<java.util.List<udpm.hn.server.entity.SanPhamChiTiet>> layDanhSachSanPhamChiTiet() {
        return ResponseEntity.ok(service.layDanhSachSanPhamChiTiet());
    }

    @GetMapping("/san-pham")
    public ResponseEntity<?> getDanhSachSanPham(@ModelAttribute ADSearchSanPhamTrongDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.getDanhSachSanPham(request));
    }

    @PostMapping("/san-pham-chi-tiet/search")
    public ResponseEntity<?> getDanhSachSanPhamChiTiet(@RequestBody ADSearchSanPhamChiTietTrongDotGiamGiaRequest request) {
        return Helper.createResponseEntity(service.getDanhSachSanPhamChiTiet(request));
    }

    @GetMapping("/mau-sac")
    public ResponseEntity<?> getDanhSachMauSac() {
        return Helper.createResponseEntity(service.layDanhSachMauSac());
    }

    @GetMapping("/kich-co")
    public ResponseEntity<?> getDanhSachKichCo() {
        return Helper.createResponseEntity(service.layDanhSachKichCo());
    }
}
