package udpm.hn.server.core.customer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.customer.service.CustomerDanhGiaService;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.UserContextHelper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/public/danh-gia")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PublicDanhGiaController {

  CustomerDanhGiaService customerDanhGiaService;
  UserContextHelper userContextHelper;

  /**
   * GET /api/v1/public/danh-gia/{sanPhamId} Danh sách đánh giá (phân trang, filter sao) - không cần
   * auth
   *
   * @param soSao Optional filter (1-5)
   * @param page Page number (default 0)
   * @param size Page size (default 10)
   */
  @GetMapping("/{sanPhamId}")
  public ResponseEntity<?> getDanhSachDanhGia(
      @PathVariable String sanPhamId,
      @RequestParam(required = false) Integer soSao,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    Pageable pageable = PageRequest.of(page, size);

    // Lấy khachHangId nếu đã đăng nhập (optional)
    String khachHangId = null;
    try {
      khachHangId = userContextHelper.getCurrentUserId();
    } catch (Exception e) {
      // Không đăng nhập - OK
    }

    return Helper.createResponseEntity(
        customerDanhGiaService.getDanhSachDanhGia(sanPhamId, soSao, pageable, khachHangId));
  }

  /** GET /api/v1/public/danh-gia/{sanPhamId}/thong-ke Điểm TB + phân bố sao - không cần auth */
  @GetMapping("/{sanPhamId}/thong-ke")
  public ResponseEntity<?> getThongKeDanhGia(@PathVariable String sanPhamId) {
    return Helper.createResponseEntity(customerDanhGiaService.getThongKeDanhGia(sanPhamId));
  }
}
