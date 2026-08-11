package udpm.hn.server.core.admin.danhgia.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminPhanHoiRequest;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminSearchDanhGiaRequest;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminSuaTrangThaiRequest;
import udpm.hn.server.core.admin.danhgia.service.AdminDanhGiaService;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/danh-gia")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminDanhGiaController {

  AdminDanhGiaService adminDanhGiaService;

  /** GET /api/v1/admin/danh-gia Toàn bộ đánh giá (filter trạng thái/sản phẩm/AI) */
  @GetMapping
  @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
  public ResponseEntity<?> getAllDanhGia(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) String trangThai,
      @RequestParam(required = false) String aiKetQua,
      @RequestParam(required = false) String sanPhamId,
      @RequestParam(required = false) Integer soSao,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    AdminSearchDanhGiaRequest request = new AdminSearchDanhGiaRequest();
    request.setKeyword(keyword);
    request.setTrangThai(trangThai);
    request.setAiKetQua(aiKetQua);
    request.setSanPhamId(sanPhamId);
    request.setSoSao(soSao);
    request.setPage(page);
    request.setSize(size);

    return Helper.createResponseEntity(adminDanhGiaService.getAllDanhGia(request));
  }

  /** GET /api/v1/admin/danh-gia/ai Danh sách đánh giá các phiên chatbot AI. */
  @GetMapping("/ai")
  @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
  public ResponseEntity<?> getDanhGiaAi(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Integer soSao,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return Helper.createResponseEntity(
        adminDanhGiaService.getDanhGiaAi(keyword, soSao, page, size));
  }

  /** GET /api/v1/admin/danh-gia/{id} Chi tiết đánh giá */
  @GetMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
  public ResponseEntity<?> getDanhGiaDetail(@PathVariable String id) {
    return Helper.createResponseEntity(adminDanhGiaService.getDanhGiaDetail(id));
  }

  /** PATCH /api/v1/admin/danh-gia/{id}/trang-thai Thay đổi HIEN_THI ↔ AN ↔ CHO_DUYET */
  @PatchMapping("/{id}/trang-thai")
  @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
  public ResponseEntity<?> suaTrangThai(
      @PathVariable String id, @Valid @RequestBody AdminSuaTrangThaiRequest request) {
    return Helper.createResponseEntity(adminDanhGiaService.suaTrangThai(id, request));
  }

  /** POST /api/v1/admin/danh-gia/{id}/phan-hoi Thêm/sửa reply của admin */
  @PostMapping("/{id}/phan-hoi")
  @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
  public ResponseEntity<?> phanHoi(
      @PathVariable String id, @Valid @RequestBody AdminPhanHoiRequest request) {
    return Helper.createResponseEntity(adminDanhGiaService.phanHoi(id, request));
  }

  /** DELETE /api/v1/admin/danh-gia/{id} Xoá cứng */
  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('ADMIN')")
  public ResponseEntity<?> xoaDanhGia(@PathVariable String id) {
    return Helper.createResponseEntity(adminDanhGiaService.xoaDanhGia(id));
  }

  /** GET /api/v1/admin/danh-gia/thong-ke/trang-thai Đếm theo trạng thái (badge) */
  @GetMapping("/thong-ke/trang-thai")
  @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
  public ResponseEntity<?> getThongKeTheoTrangThai() {
    return Helper.createResponseEntity(adminDanhGiaService.getThongKeTheoTrangThai());
  }
}
