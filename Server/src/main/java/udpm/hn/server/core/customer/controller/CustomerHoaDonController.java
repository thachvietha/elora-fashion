package udpm.hn.server.core.customer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.customer.dto.request.CustomerSearchDonHangRequest;
import udpm.hn.server.core.customer.dto.request.CustomerSuaSanPhamDonHangRequest;
import udpm.hn.server.core.customer.dto.request.CustomerSuaThongTinGiaoHangRequest;
import udpm.hn.server.core.customer.service.CustomerHoaDonService;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.utils.Helper;

import java.security.Principal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customer/hoa-don")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerHoaDonController {

    CustomerHoaDonService customerHoaDonService;

    private UserPrincipal getUserPrincipal(Principal principal) {
        return (UserPrincipal) ((Authentication) principal).getPrincipal();
    }

    @GetMapping
    public ResponseEntity<?> getDonHangList(CustomerSearchDonHangRequest request, Principal principal) {
        UserPrincipal up = getUserPrincipal(principal);
        return Helper.createResponseEntity(
                customerHoaDonService.getDonHangList(request, up.getEmail(), up.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDonHangDetail(@PathVariable String id, Principal principal) {
        UserPrincipal up = getUserPrincipal(principal);
        return Helper.createResponseEntity(
                customerHoaDonService.getDonHangDetail(id, up.getEmail(), up.getId()));
    }

    @GetMapping("/so-luong")
    public ResponseEntity<?> getSoLuong(Principal principal) {
        UserPrincipal up = getUserPrincipal(principal);
        return Helper.createResponseEntity(
                customerHoaDonService.getSoLuongTheoTrangThai(up.getEmail(), up.getId()));
    }

    @PatchMapping("/{id}/huy")
    public ResponseEntity<?> huyDonHang(@PathVariable String id,
                                         @RequestBody Map<String, String> body,
                                         Principal principal) {
        UserPrincipal up = getUserPrincipal(principal);
        String ghiChu = body.getOrDefault("ghiChu", "");
        return Helper.createResponseEntity(
                customerHoaDonService.huyDonHang(id, ghiChu, up.getEmail(), up.getId()));
    }

    @PatchMapping("/{id}/thong-tin-giao-hang")
    public ResponseEntity<?> suaThongTinGiaoHang(@PathVariable String id,
                                                   @RequestBody CustomerSuaThongTinGiaoHangRequest req,
                                                   Principal principal) {
        UserPrincipal up = getUserPrincipal(principal);
        return Helper.createResponseEntity(
                customerHoaDonService.suaThongTinGiaoHang(id, req, up.getEmail(), up.getId()));
    }

    @PatchMapping("/{id}/san-pham")
    public ResponseEntity<?> suaSanPhamDonHang(@PathVariable String id,
                                                @RequestBody CustomerSuaSanPhamDonHangRequest req,
                                                Principal principal) {
        UserPrincipal up = getUserPrincipal(principal);
        return Helper.createResponseEntity(
                customerHoaDonService.suaSanPhamDonHang(id, req, up.getEmail(), up.getId()));
    }

    @PatchMapping("/{id}/thanh-toan-lai")
    public ResponseEntity<?> taoLaiUrlThanhToan(@PathVariable String id,
                                                  Principal principal,
                                                  HttpServletRequest request) {
        UserPrincipal up = getUserPrincipal(principal);
        return Helper.createResponseEntity(
                customerHoaDonService.taoLaiUrlThanhToan(id, up.getEmail(), up.getId(), request));
    }
}
