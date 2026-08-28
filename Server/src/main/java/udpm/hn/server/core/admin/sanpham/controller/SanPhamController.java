package udpm.hn.server.core.admin.sanpham.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.sanpham.dto.request.AddSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.AddSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.UpdateSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.service.SanPhamService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_SAN_PHAM)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SanPhamController {

  SanPhamService sanPhamService;

  @GetMapping
  public ResponseEntity<?> getAllSanPham(SearchSanPhamRequest request) {
    return Helper.createResponseEntity(sanPhamService.getAllSanPham(request));
  }

  @GetMapping("/so-luong-trang-thai")
  public ResponseEntity<?> getSoLuongTrangThai(SearchSanPhamRequest request) {
    return Helper.createResponseEntity(sanPhamService.getSoLuongTrangThai(request));
  }

  @GetMapping("/theo-ten")
  public ResponseEntity<?> getSanPhamByTen(@RequestParam String tenSanPham) {
    return Helper.createResponseEntity(sanPhamService.getSanPhamByTen(tenSanPham));
  }

  @PostMapping("/kiem-tra-thuoc-tinh")
  public ResponseEntity<?> getSanPhamCungThuocTinh(@RequestBody AddSanPhamRequest request) {
    return Helper.createResponseEntity(sanPhamService.getSanPhamCungThuocTinh(request));
  }

  @PostMapping
  public ResponseEntity<?> addSanPham(@RequestBody AddSanPhamRequest request) {
    return Helper.createResponseEntity(sanPhamService.addSanPham(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateSanPhamVaBienThe(
      @PathVariable String id, @RequestBody AddSanPhamRequest request) {
    return Helper.createResponseEntity(sanPhamService.updateSanPhamVaBienThe(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusSanPham(@PathVariable String id) {
    return Helper.createResponseEntity(sanPhamService.changeStatusSanPham(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchSanPhamRequest request) {
    var response = sanPhamService.exportExcelSanPham(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_san_pham.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getSanPhamDetail(@PathVariable String id) {
    return Helper.createResponseEntity(sanPhamService.getSanPhamDetail(id));
  }

  @GetMapping("/{id}/chi-tiet")
  public ResponseEntity<?> getAllSanPhamChiTiet(
      @PathVariable String id, SearchSanPhamChiTietRequest request) {
    request.setSanPhamId(id);
    return Helper.createResponseEntity(sanPhamService.getAllSanPhamChiTiet(request));
  }

  @PostMapping("/{id}/chi-tiet")
  public ResponseEntity<?> addSanPhamChiTiet(
      @PathVariable String id, @RequestBody AddSanPhamChiTietRequest request) {
    request.setSanPhamId(id);
    return Helper.createResponseEntity(sanPhamService.addSanPhamChiTiet(request));
  }

  @GetMapping("/chi-tiet/{id}")
  public ResponseEntity<?> getSanPhamChiTietDetail(@PathVariable String id) {
    return Helper.createResponseEntity(sanPhamService.getSanPhamChiTietDetail(id));
  }

  @PutMapping("/chi-tiet/{id}")
  public ResponseEntity<?> updateSanPhamChiTiet(
      @PathVariable String id, @RequestBody UpdateSanPhamChiTietRequest request) {
    return Helper.createResponseEntity(sanPhamService.updateSanPhamChiTiet(id, request));
  }

  @DeleteMapping("/chi-tiet/{id}")
  public ResponseEntity<?> deleteSanPhamChiTiet(@PathVariable String id) {
    return Helper.createResponseEntity(sanPhamService.deleteSanPhamChiTiet(id));
  }

  /** Bật/tắt trạng thái kinh doanh của một biến thể (đảo chiều được, khác với xoá một chiều). */
  @PatchMapping("/chi-tiet/{id}/trang-thai")
  public ResponseEntity<?> changeStatusSanPhamChiTiet(@PathVariable String id) {
    return Helper.createResponseEntity(sanPhamService.changeStatusSanPhamChiTiet(id));
  }

  @GetMapping("/{id}/chi-tiet/so-luong-trang-thai")
  public ResponseEntity<?> getSoLuongTrangThaiBienThe(
      @PathVariable String id, SearchSanPhamChiTietRequest request) {
    request.setSanPhamId(id);
    return Helper.createResponseEntity(sanPhamService.getSoLuongTrangThaiBienThe(request));
  }

  @GetMapping("/toan-bo-chi-tiet/so-luong-trang-thai")
  public ResponseEntity<?> getSoLuongTrangThaiToanBoBienThe(SearchSanPhamChiTietRequest request) {
    return Helper.createResponseEntity(sanPhamService.getSoLuongTrangThaiToanBoBienThe(request));
  }

  @GetMapping("/toan-bo-chi-tiet")
  public ResponseEntity<?> getToanBoSanPhamChiTiet(SearchSanPhamChiTietRequest request) {
    return Helper.createResponseEntity(sanPhamService.getToanBoSanPhamChiTiet(request));
  }

  @GetMapping("/{id}/chi-tiet/gia-max")
  public ResponseEntity<?> getMaxGiaBanBySanPhamId(@PathVariable String id) {
    return Helper.createResponseEntity(sanPhamService.getMaxGiaBanBySanPhamId(id));
  }

  @GetMapping("/toan-bo-chi-tiet/gia-max")
  public ResponseEntity<?> getMaxGiaBan() {
    return Helper.createResponseEntity(sanPhamService.getMaxGiaBan());
  }
}
