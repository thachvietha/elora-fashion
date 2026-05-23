package udpm.hn.server.core.admin.phieugiamgia.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.phieugiamgia.dto.request.ADAddAndUpdatePhieuGiamGiaRequest;
import udpm.hn.server.core.admin.phieugiamgia.dto.request.ADSearchPhieuGiamGiaRequest;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADKhachHangPhieuResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADPhieuGiamGiaResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.PhieuGiamGiaDetailDTO;
import udpm.hn.server.core.admin.phieugiamgia.service.ADPhieuGiamGiaService;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;

@RestController
@RequestMapping("/api/v1/admin/phieu-giam-gia")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ADPhieuGiamGiaController {

  private final ADPhieuGiamGiaService service;

  // GET ALL
  @GetMapping
  public ResponseEntity<List<ADPhieuGiamGiaResponse>> getAll() {
    return ResponseEntity.ok(service.getAll());
  }

  //  TÌM KIẾM KHÁCH HÀNG ĐỂ CHỌN KHI TẠO/SỬA PHIẾU CÁ NHÂN
  // GET /admin/phieu-giam-gia/danh-sach-khach-hang?keyword=xxx&page=0&size=10
  @GetMapping("/danh-sach-khach-hang")
  public ResponseEntity<Page<ADKhachHangPhieuResponse>> getDanhSachKhachHang(
      @RequestParam(required = false) String keyword,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ResponseEntity.ok(service.searchKhachHangForPhieu(keyword, page, size));
  }

  // GET DETAIL
  @GetMapping("/{id}")
  public ResponseEntity<PhieuGiamGiaDetailDTO> findById(@PathVariable String id) {
    return ResponseEntity.ok(service.findById(id));
  }

  // CREATE
  @PostMapping
  public ResponseEntity<Void> create(
      @Valid @RequestBody ADAddAndUpdatePhieuGiamGiaRequest request) {
    service.create(request);
    return ResponseEntity.ok().build();
  }

  @PutMapping("/change-status/{id}")
  public ResponseEntity<Void> updateEntityStatus(
      @PathVariable String id, @RequestParam EntityStatus status) {
    service.updateEntityStatus(id, status);
    return ResponseEntity.ok().build();
  }

  //
  @PutMapping("/change-trang-thai/{id}")
  public ResponseEntity<Void> updateTrangThai(
      @PathVariable String id, @RequestParam EntityTrangThaiPhieuGiamGia trangThai) {
    service.updateTrangThai(id, trangThai);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/search")
  public ResponseEntity<List<ADPhieuGiamGiaResponse>> search(
      @RequestBody ADSearchPhieuGiamGiaRequest request) {
    return ResponseEntity.ok(service.search(request));
  }

  // DELETE
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  // UPDATE
  @PutMapping("/{id}")
  public ResponseEntity<Void> update(
      @PathVariable String id, @Valid @RequestBody ADAddAndUpdatePhieuGiamGiaRequest request) {
    service.update(id, request);
    return ResponseEntity.ok().build();
  }

  @GetMapping("/{id}/khach-hang")
  public ResponseEntity<List<String>> getKhachHangByPhieu(@PathVariable String id) {
    return ResponseEntity.ok(service.getDanhSachKhachHangId(id));
  }
}
