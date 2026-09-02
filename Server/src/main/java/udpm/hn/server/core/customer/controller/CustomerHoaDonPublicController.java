package udpm.hn.server.core.customer.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.customer.dto.request.CustomerSuaThongTinGiaoHangRequest;
import udpm.hn.server.core.customer.dto.request.TraCuuDonHangRequest;
import udpm.hn.server.core.customer.service.CustomerHoaDonService;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.security.TraCuuTokenService;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/public/hoa-don")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerHoaDonPublicController {

  /** Tên header mang vé tra cứu, phía frontend gắn vào mọi lời gọi theo id hoá đơn. */
  private static final String HEADER_VE = "X-Tra-Cuu-Token";

  CustomerHoaDonService customerHoaDonService;
  TraCuuTokenService traCuuTokenService;

  /**
   * Khách vãng lai không có token đăng nhập, nên mọi thao tác theo id hoá đơn phải kèm "vé tra
   * cứu" — bằng chứng đã vượt qua bước nhập mã đơn + số điện thoại. Không có vé thì id hoá đơn
   * (UUID) tự nó trở thành mật khẩu, mà id lại nằm trên thanh địa chỉ.
   */
  private void xacThucVe(String ve, String hoaDonId) {
    if (!traCuuTokenService.veHopLe(ve, hoaDonId)) {
      throw new AppException(
          HttpStatus.FORBIDDEN, "Phiên tra cứu đã hết hạn, vui lòng tra cứu lại đơn hàng");
    }
  }

  @GetMapping("/tra-cuu")
  public ResponseEntity<?> traCuuDonHang(TraCuuDonHangRequest request) {
    return Helper.createResponseEntity(customerHoaDonService.traCuuDonHang(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDonHangDetail(
      @PathVariable String id, @RequestHeader(value = HEADER_VE, required = false) String ve) {
    xacThucVe(ve, id);
    return Helper.createResponseEntity(customerHoaDonService.getDonHangDetailPublic(id));
  }

  @PutMapping("/{id}/huy")
  public ResponseEntity<?> huyDonHang(
      @PathVariable String id,
      @RequestBody Map<String, String> body,
      @RequestHeader(value = HEADER_VE, required = false) String ve) {
    xacThucVe(ve, id);
    return Helper.createResponseEntity(
        customerHoaDonService.huyDonHangPublic(id, body.getOrDefault("ghiChu", "")));
  }

  @PutMapping("/{id}/thanh-toan-lai")
  public ResponseEntity<?> thanhToanLai(
      @PathVariable String id,
      @RequestBody(required = false) CustomerSuaThongTinGiaoHangRequest requestData,
      @RequestHeader(value = HEADER_VE, required = false) String ve,
      HttpServletRequest request) {
    xacThucVe(ve, id);
    return Helper.createResponseEntity(
        customerHoaDonService.taoLaiUrlThanhToanPublic(id, requestData, request));
  }

  @PutMapping("/{id}/thong-tin-giao-hang")
  public ResponseEntity<?> suaThongTinGiaoHang(
      @PathVariable String id,
      @RequestBody CustomerSuaThongTinGiaoHangRequest req,
      @RequestHeader(value = HEADER_VE, required = false) String ve) {
    xacThucVe(ve, id);
    return Helper.createResponseEntity(customerHoaDonService.suaThongTinGiaoHangPublic(id, req));
  }

  @GetMapping("/{id}/checkout-data")
  public ResponseEntity<?> getCheckoutData(
      @PathVariable String id, @RequestHeader(value = HEADER_VE, required = false) String ve) {
    xacThucVe(ve, id);
    return Helper.createResponseEntity(customerHoaDonService.getCheckoutDataPublic(id));
  }

  @GetMapping("/{id}/pending")
  public ResponseEntity<?> getPendingCheckout(
      @PathVariable String id, @RequestHeader(value = HEADER_VE, required = false) String ve) {
    xacThucVe(ve, id);
    return Helper.createResponseEntity(customerHoaDonService.getPendingCheckoutPublic(id));
  }
}
