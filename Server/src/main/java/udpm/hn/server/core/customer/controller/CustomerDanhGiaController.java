package udpm.hn.server.core.customer.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.customer.dto.request.GuiDanhGiaRequest;
import udpm.hn.server.core.customer.dto.request.SuaDanhGiaRequest;
import udpm.hn.server.core.customer.service.CustomerDanhGiaService;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.UserContextHelper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customer/danh-gia")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerDanhGiaController {

  CustomerDanhGiaService customerDanhGiaService;
  UserContextHelper userContextHelper;

  /** POST /api/v1/customer/danh-gia Gửi đánh giá mới (yêu cầu JWT khách hàng) */
  @PostMapping
  @PreAuthorize("hasAnyAuthority('CUSTOMER')")
  public ResponseEntity<?> guiDanhGia(@Valid @RequestBody GuiDanhGiaRequest request) {
    String khachHangId = userContextHelper.getCurrentUserId();
    return Helper.createResponseEntity(customerDanhGiaService.guiDanhGia(request, khachHangId));
  }

  /** PUT /api/v1/customer/danh-gia/{id} Sửa đánh giá (AI chạy lại) */
  @PutMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('CUSTOMER')")
  public ResponseEntity<?> suaDanhGia(
      @PathVariable String id, @Valid @RequestBody SuaDanhGiaRequest request) {
    String khachHangId = userContextHelper.getCurrentUserId();
    return Helper.createResponseEntity(customerDanhGiaService.suaDanhGia(id, request, khachHangId));
  }

  /** DELETE /api/v1/customer/danh-gia/{id} Xoá đánh giá của mình */
  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('CUSTOMER')")
  public ResponseEntity<?> xoaDanhGia(@PathVariable String id) {
    String khachHangId = userContextHelper.getCurrentUserId();
    return Helper.createResponseEntity(customerDanhGiaService.xoaDanhGia(id, khachHangId));
  }

  /**
   * GET /api/v1/customer/danh-gia/kiem-tra/{sanPhamId}?hoaDonId=... Kiểm tra: { daMua, daDanhGia,
   * danhGiaId?, hoaDonId? }
   *
   * <p>Quyền viết đánh giá gắn với một đơn hàng cụ thể, nên không truyền hoaDonId thì chỉ là xem.
   */
  @GetMapping("/kiem-tra/{sanPhamId}")
  public ResponseEntity<?> kiemTraDanhGia(
      @PathVariable String sanPhamId,
      @RequestParam(required = false) String hoaDonId) {
    String khachHangId = userContextHelper.getCurrentUserId();

    if (khachHangId != null && !khachHangId.isEmpty()) {
      return Helper.createResponseEntity(
          customerDanhGiaService.kiemTraDanhGia(sanPhamId, khachHangId, hoaDonId));
    }

    return Helper.createResponseEntity(customerDanhGiaService.kiemTraDanhGiaAnonymous(sanPhamId));
  }
}
