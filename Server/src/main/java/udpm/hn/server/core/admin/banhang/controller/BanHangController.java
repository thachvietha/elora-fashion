package udpm.hn.server.core.admin.banhang.controller;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.banhang.dto.request.AddDiaChiKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.AddSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.BroadcastVNPayRequest;
import udpm.hn.server.core.admin.banhang.dto.request.CheckPggAndDggRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ChonKhachHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.GoiYPggRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchChinhSuaThongTinRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.TangGiamSoLuongSanPhamRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThanhToanHoaDonRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThemKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.UpdateThongTinNguoiNhanRequest;
import udpm.hn.server.core.admin.banhang.service.BanHangService;
import udpm.hn.server.core.admin.banhang.service.KhachHangService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

import udpm.hn.server.core.admin.banhang.dto.request.UpdateLoaiHoaDonRequest;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping(MappingConstants.API_ADMIN_BAN_HANG)
@PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
public class BanHangController {
  BanHangService banHangService;
  KhachHangService khachHangService;
  SimpMessagingTemplate messagingTemplate;

  private ResponseEntity<?> broadcastAndUpdate(ResponseEntity<?> response) {
    messagingTemplate.convertAndSend("/topic/ban-hang", "update");
    return response;
  }

  @GetMapping()
  public ResponseEntity<?> getAllHoaDonCho() {
    return Helper.createResponseEntity(banHangService.dahhSachHoaDonCho());
  }

  @GetMapping("/khach-hang")
  public ResponseEntity<?> getAllKhachHangBanHang(SearchKhachHangBanHangRequest request) {
    return Helper.createResponseEntity(khachHangService.getAllKhachHangBanHang(request));
  }

  @PostMapping("/khach-hang")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> addKhachHangBanHang(@RequestBody ThemKhachHangBanHangRequest request) {
    return Helper.createResponseEntity(khachHangService.themKhachHang(request));
  }

  @PostMapping()
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> taoHoaDonCho() {
    return broadcastAndUpdate(Helper.createResponseEntity(banHangService.taoHoaDonCho()));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> xoaHoaDonCho(@PathVariable String id) {
    return broadcastAndUpdate(Helper.createResponseEntity(banHangService.xoaHoaDonCho(id)));
  }

  @GetMapping("/san-pham")
  public ResponseEntity<?> getAllSanPhamChonGioHang(SearchSanPhamBanHangRequest request) {
    return Helper.createResponseEntity(banHangService.chonSanPhamAddGioHang(request));
  }

  @PostMapping("/{id}/add-gio-hang")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> themSanPhamVaoGioHang(
      @PathVariable String id, @RequestBody AddSanPhamGioHangRequest request) {
    return broadcastAndUpdate(
        Helper.createResponseEntity(banHangService.themSanPhamVaoGioHang(id, request)));
  }

  @GetMapping("/{id}/gio-hang")
  public ResponseEntity<?> getSanPhamGioHang(
      @PathVariable String id, SearchSanPhamGioHangRequest request) {
    return Helper.createResponseEntity(banHangService.getSanPhamGioHang(id, request));
  }

  @PatchMapping("/{id}/them-so-luong")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> tangGiamSoLuongSanPhamGioHang(
      @PathVariable String id, @RequestBody TangGiamSoLuongSanPhamRequest request) {
    return broadcastAndUpdate(
        Helper.createResponseEntity(banHangService.tangGiamSoLuongSanPham(id, request)));
  }

  @PostMapping("/xoa-san-pham-gio-hang")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> xoaSanPhamGioHang(@RequestBody List<String> ids) {
    return broadcastAndUpdate(Helper.createResponseEntity(banHangService.xoaSanPhamGioHang(ids)));
  }

  @PatchMapping("/{id}/mac-dich-khach-hang")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> defaultKhachVangLai(@PathVariable String id) {
    return broadcastAndUpdate(Helper.createResponseEntity(banHangService.defaultKhachVangLai(id)));
  }

  @PatchMapping("/{id}/chon-khach-hang")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> chonKhachHang(
      @PathVariable String id, @RequestBody ChonKhachHangRequest request) {
    return broadcastAndUpdate(
        Helper.createResponseEntity(banHangService.chonKhachHang(id, request)));
  }

  @GetMapping("/{id}/goi-y-pgg")
  public ResponseEntity<?> goiYPgg(@PathVariable String id, GoiYPggRequest request) {
    return Helper.createResponseEntity(banHangService.goiYPhieuGiamGia(id, request));
  }

  @GetMapping("/pttt")
  public ResponseEntity<?> getAllPTTT() {
    return Helper.createResponseEntity(banHangService.getAllPTTT());
  }

  @GetMapping("/{id}/thong-tin-chinh-sua")
  public ResponseEntity<?> goiYPgg(@PathVariable String id, SearchChinhSuaThongTinRequest request) {
    return Helper.createResponseEntity(banHangService.getAllTTChinhSuaNguoiNhan(id, request));
  }

  @PostMapping("/{id}/them-dia-chi-giao-hang")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> themDiaChiGiaoHang(
      @PathVariable String id, @RequestBody AddDiaChiKhachHangBanHangRequest request) {
    return Helper.createResponseEntity(khachHangService.addDiaChiKhachHangBanHang(id, request));
  }

  @PatchMapping("/{id}/chinh-sua-nguoi-nhan")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> chonKhachHang(
      @PathVariable String id, @RequestBody UpdateThongTinNguoiNhanRequest request) {
    return broadcastAndUpdate(
        Helper.createResponseEntity(banHangService.updateThongTinNguoiNhan(id, request)));
  }

  @PatchMapping("/{id}/thanh-toan")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> thanhToan(
      @PathVariable String id, @RequestBody ThanhToanHoaDonRequest request) {
    return broadcastAndUpdate(Helper.createResponseEntity(banHangService.thanhToan(id, request)));
  }

  @GetMapping("/{id}/check-pgg")
  public ResponseEntity<?> checkPgg(@PathVariable String id) {
    return Helper.createResponseEntity(banHangService.checkPgg(id));
  }

  @PostMapping("/check-dgg")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> checkDgg(@RequestBody CheckPggAndDggRequest request) {
    return Helper.createResponseEntity(banHangService.checkDgg(request));
  }

  @PostMapping("/{id}/check-thong-tin")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> checkThongTin(
      @PathVariable String id, @RequestBody ThanhToanHoaDonRequest request) {
    return Helper.createResponseEntity(banHangService.checkThongTin(id, request));
  }

  @PatchMapping("/{id}/loai-hoa-don")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> updateLoaiHoaDon(
      @PathVariable String id,
      @RequestBody UpdateLoaiHoaDonRequest request) {
    return broadcastAndUpdate(
        Helper.createResponseEntity(banHangService.updateLoaiHoaDon(id, request.getLoaiHoaDon())));
  }

  @PostMapping("/{id}/broadcast-vnpay")
  @PreAuthorize("@giaoCaAuthorization.canUseBanHang(authentication)")
  public ResponseEntity<?> broadcastVNPay(
      @PathVariable String id, @RequestBody BroadcastVNPayRequest request) {
    messagingTemplate.convertAndSend("/topic/vnpay-sync", request);
    return ResponseEntity.ok().build();
  }
}
