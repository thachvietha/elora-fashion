package udpm.hn.server.core.customer.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.customer.dto.request.CustomerSuaThongTinGiaoHangRequest;
import udpm.hn.server.core.customer.dto.request.TraCuuDonHangRequest;
import udpm.hn.server.core.customer.service.CustomerHoaDonService;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/public/hoa-don")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerHoaDonPublicController {

  CustomerHoaDonService customerHoaDonService;

  @GetMapping("/tra-cuu")
  public ResponseEntity<?> traCuuDonHang(TraCuuDonHangRequest request) {
    return Helper.createResponseEntity(customerHoaDonService.traCuuDonHang(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDonHangDetail(@PathVariable String id) {
    return Helper.createResponseEntity(customerHoaDonService.getDonHangDetailPublic(id));
  }

  @PutMapping("/{id}/huy")
  public ResponseEntity<?> huyDonHang(
      @PathVariable String id, @RequestBody Map<String, String> body) {
    return Helper.createResponseEntity(
        customerHoaDonService.huyDonHangPublic(id, body.getOrDefault("ghiChu", "")));
  }

  @PutMapping("/{id}/thanh-toan-lai")
  public ResponseEntity<?> thanhToanLai(@PathVariable String id, @RequestBody(required = false) CustomerSuaThongTinGiaoHangRequest requestData, HttpServletRequest request) {
    return Helper.createResponseEntity(customerHoaDonService.taoLaiUrlThanhToanPublic(id, requestData, request));
  }

  @PutMapping("/{id}/thong-tin-giao-hang")
  public ResponseEntity<?> suaThongTinGiaoHang(
      @PathVariable String id, @RequestBody CustomerSuaThongTinGiaoHangRequest req) {
    return Helper.createResponseEntity(customerHoaDonService.suaThongTinGiaoHangPublic(id, req));
  }

  @GetMapping("/{id}/checkout-data")
  public ResponseEntity<?> getCheckoutData(@PathVariable String id) {
    return Helper.createResponseEntity(customerHoaDonService.getCheckoutDataPublic(id));
  }

  @GetMapping("/{id}/pending")
  public ResponseEntity<?> getPendingCheckout(@PathVariable String id) {
    return Helper.createResponseEntity(customerHoaDonService.getPendingCheckoutPublic(id));
  }
}
