package udpm.hn.server.core.customer.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import udpm.hn.server.core.admin.thongbao.repository.ThongBaoRepository;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerCheckoutRequest;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutResponse;
import udpm.hn.server.core.customer.repository.CustomerVoucherRepository;
import udpm.hn.server.core.customer.service.CustomerCheckoutService;
import udpm.hn.server.entity.*;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.*;
import udpm.hn.server.infrastructure.email.EmailService;
import udpm.hn.server.infrastructure.vnpay.service.VNPayService;
import udpm.hn.server.infrastructure.vnpay.util.VNPayUtil;
import udpm.hn.server.repository.*;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerCheckoutServiceImpl implements CustomerCheckoutService {

  SanPhamChiTietRepository sanPhamChiTietRepository;
  HoaDonRepository hoaDonRepository;
  HoaDonChiTietRepository hoaDonChiTietRepository;
  HinhThucThanhToanRepository hinhThucThanhToanRepository;
  PhuongThucThanhToanRepository phuongThucThanhToanRepository;
  LichSuHoaDonRepository lichSuHoaDonRepository;
  CustomerVoucherRepository customerVoucherRepository;
  ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;
  VNPayService vnPayService;
  udpm.hn.server.repository.KhachHangRepository khachHangRepository;
  EmailService emailService;
  SimpMessagingTemplate messagingTemplate;
  ThongBaoRepository thongBaoRepository;

  @Override
  @Transactional
  public ResponseObject<CustomerCheckoutResponse> checkout(
      CustomerCheckoutRequest request, HttpServletRequest servletRequest) {
    if (request.getItems() == null || request.getItems().isEmpty()) {
      throw new AppException(HttpStatus.BAD_REQUEST, "Giỏ hàng trống!");
    }

    // 1. Tạo thực thể hóa đơn
    String method = request.getPaymentMethod();
    boolean isVnpay = "VNPAY".equalsIgnoreCase(method);

    HoaDon hoaDon = new HoaDon();
    hoaDon.setLoaiHoaDon(EntityLoaiHoaDon.TRUC_TUYEN);
    hoaDon.setTrangThaiHoaDon(
        isVnpay ? EntityTrangThaiHoaDon.TAO_MOI : EntityTrangThaiHoaDon.CHO_XAC_NHAN);
    hoaDon.setHoVaTenKhachHang(request.getHoVaTen());

    // Link với KhachHang nếu user đang đăng nhập
    try {
      udpm.hn.server.infrastructure.security.user.UserPrincipal up =
          (udpm.hn.server.infrastructure.security.user.UserPrincipal)
              org.springframework.security.core.context.SecurityContextHolder.getContext()
                  .getAuthentication()
                  .getPrincipal();
      if (up != null && up.getId() != null) {
        khachHangRepository.findById(up.getId()).ifPresent(hoaDon::setKhachHang);
      }
    } catch (Exception ignored) {
    }
    hoaDon.setSoDienThoaiKhachHang(request.getSoDienThoai());
    hoaDon.setEmailKhachHang(request.getEmail());
    hoaDon.setGhiChu(request.getGhiChu());
    hoaDon.setPhiVanChuyen(
        request.getPhiVanChuyen() != null ? request.getPhiVanChuyen() : BigDecimal.ZERO);

    // Thiết lập chuỗi địa chỉ
    String phuongXa =
        request.getPhuongXa() != null && !request.getPhuongXa().isBlank()
            ? request.getPhuongXa()
            : "";
    String fullAddress =
        request.getDiaChiChiTiet()
            + (phuongXa.isEmpty() ? "" : ", " + phuongXa)
            + ", "
            + request.getQuanHuyen()
            + ", "
            + request.getTinhThanh();
    hoaDon.setDiaChiKhachHang(fullAddress);

    // 2. Tính tiền các sản phẩm chi tiết
    BigDecimal totalAmountBeforeDiscount = BigDecimal.ZERO;
    List<HoaDonChiTiet> hoaDonChiTiets = new ArrayList<>();

    for (CustomerCheckoutRequest.Item itemReq : request.getItems()) {
      SanPhamChiTiet spct =
          sanPhamChiTietRepository
              .findById(itemReq.getProductDetailId())
              .orElseThrow(
                  () ->
                      new AppException(
                          HttpStatus.NOT_FOUND,
                          "Không tìm thấy sản phẩm chi tiết: " + itemReq.getProductDetailId()));

      if (spct.getTrangThai() == EntityStatus.INACTIVE
          || spct.getSanPham().getTrangThai() == EntityStatus.INACTIVE) {
        throw new AppException(
            HttpStatus.BAD_REQUEST,
            "Sản phẩm " + spct.getSanPham().getTenSanPham() + " đã ngừng kinh doanh");
      }

      if (spct.getSoLuong() < itemReq.getQuantity()) {
        throw new AppException(
            HttpStatus.BAD_REQUEST,
            "Sản phẩm " + spct.getSanPham().getTenSanPham() + " không đủ số lượng trong kho!");
      }

      // Tính đơn giá sau giảm (nếu có đợt giảm giá đang áp dụng)
      List<ChiTietDotGiamGia> dsGiamGia =
          chiTietDotGiamGiaRepository.findAllByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(
              EntityTrangThaiDotGiamGia.ONGOING, spct);

      BigDecimal donGia =
          (dsGiamGia.isEmpty()
                  ? spct.getGiaBan()
                  : dsGiamGia.stream()
                      .map(ChiTietDotGiamGia::getGiaSauGiam)
                      .filter(Objects::nonNull)
                      .reduce(BigDecimal.ZERO, BigDecimal::add)
                      .divide(BigDecimal.valueOf(dsGiamGia.size()), 0, RoundingMode.HALF_UP))
              .setScale(2, RoundingMode.HALF_UP);

      BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
      totalAmountBeforeDiscount = totalAmountBeforeDiscount.add(thanhTien);

      HoaDonChiTiet hdct = new HoaDonChiTiet();
      hdct.setHoaDon(hoaDon);
      hdct.setSanPhamChiTiet(spct);
      hdct.setSoLuong(itemReq.getQuantity());
      hdct.setDonGia(donGia);
      hdct.setGiaBanTruocGiam(spct.getGiaBan());
      hdct.setThanhTien(thanhTien);

      hoaDonChiTiets.add(hdct);
    }

    hoaDon.setTongTienTruocGiam(totalAmountBeforeDiscount);

    // 3. Xử lý Voucher giảm giá
    BigDecimal voucherDiscountAmount = BigDecimal.ZERO;
    if (request.getPhieuGiamGiaId() != null && !request.getPhieuGiamGiaId().isEmpty()) {
      PhieuGiamGia pgg =
          customerVoucherRepository
              .findById(request.getPhieuGiamGiaId())
              .orElseThrow(
                  () -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu giảm giá!"));

      if (EntityStatus.INACTIVE.equals(pgg.getTrangThai())
          || pgg.getTrangThaiPhieuGiamGia() != EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG) {
        throw new AppException(
            HttpStatus.BAD_GATEWAY, "Phiếu giảm giá đã kết thúc hoặc không còn hiệu lực!");
      }
      if (pgg.getSoLuong() != null && pgg.getSoLuong() <= 0) {
        throw new AppException(HttpStatus.BAD_REQUEST, "Phiếu giảm giá đã hết số lượng sử dụng!");
      }
      if (totalAmountBeforeDiscount.compareTo(pgg.getGiaTriGiamToiThieu()) < 0) {
        throw new AppException(
            HttpStatus.BAD_REQUEST,
            "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng phiếu giảm giá!");
      }

      // Tính số tiền được giảm
      if (EntityLoaiGiamGia.PHAN_TRAM.equals(pgg.getLoaiGiamGia())) {
        BigDecimal discount =
            totalAmountBeforeDiscount
                .multiply(pgg.getGiaTriGiam())
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        if (pgg.getGiamToiDa() != null && discount.compareTo(pgg.getGiamToiDa()) > 0) {
          voucherDiscountAmount = pgg.getGiamToiDa();
        } else {
          voucherDiscountAmount = discount;
        }
      } else {
        voucherDiscountAmount = pgg.getGiaTriGiam();
      }

      // Giới hạn giảm giá không vượt quá tổng tiền trước giảm
      if (voucherDiscountAmount.compareTo(totalAmountBeforeDiscount) > 0) {
        voucherDiscountAmount = totalAmountBeforeDiscount;
      }

      hoaDon.setPhieuGiamGia(pgg);
      hoaDon.setTongTienGiamGia(voucherDiscountAmount);

      // Cập nhật số lượng voucher
      if (pgg.getSoLuong() != null) {
        pgg.setSoLuong(pgg.getSoLuong() - 1);
      }
      pgg.setSoLuongSuDung(pgg.getSoLuongSuDung() + 1);
      customerVoucherRepository.save(pgg);
    } else {
      hoaDon.setTongTienGiamGia(BigDecimal.ZERO);
    }

    // Tính tiền sau giảm (chưa gồm phí vận chuyển, phí ship cộng riêng khi hiển thị/thanh toán)
    BigDecimal totalAmountAfterDiscount = totalAmountBeforeDiscount.subtract(voucherDiscountAmount);
    hoaDon.setTongTienSauGiam(totalAmountAfterDiscount);

    // Lưu Hóa Đơn và các Chi Tiết
    hoaDonRepository.save(hoaDon);
    hoaDonChiTietRepository.saveAll(hoaDonChiTiets);

    // 4. Lưu Lịch sử hoá đơn
    LichSuHoaDon lichSu = new LichSuHoaDon();
    lichSu.setHoaDon(hoaDon);
    lichSu.setThoiGianHanhDong(LocalDateTime.now());
    lichSu.setHanhDong("Chờ xác nhận");
    lichSu.setTenNguoiThucHien(request.getHoVaTen());
    lichSu.setLoaiNguoiThucHien(
        udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien.KHACH_HANG);
    lichSuHoaDonRepository.save(lichSu);

    // 5. Xử lý phương thức thanh toán
    String paymentUrl = "";
    if (isVnpay) {
      // Lấy hoặc tạo PTTT VNPay
      PhuongThucThanhToan pttt =
          phuongThucThanhToanRepository.findByTenPhuongThucContainingIgnoreCase("VNPAY").stream()
              .findFirst()
              .orElseGet(
                  () -> {
                    PhuongThucThanhToan newPttt = new PhuongThucThanhToan();
                    newPttt.setMaPhuongThuc("PAY_VNPAY");
                    newPttt.setTenPhuongThuc("VNPAY");
                    newPttt.setAnhDaiDien("");
                    return phuongThucThanhToanRepository.save(newPttt);
                  });

ThanhToan httt = new ThanhToan();
      httt.setPhuongThucThanhToan(pttt);
      httt.setThoiGianThanhToan(LocalDateTime.now());
      httt.setSoTien(totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()));
      httt.setHoaDon(hoaDon);
      httt.setHinhThucThucTe(EntityHinhThucThucTe.CHUYEN_KHOAN);
      httt.setTrangThaiThanhToan(EntityTrangThaiThanhToan.PENDING);
      // TxnRef duy nhất cho mỗi lần thanh toán (VNPay không cho phép dùng lại txnRef khi
      // giao dịch trước đó còn đang xử lý dở dang)
      httt.setTxnRef(VNPayUtil.generateTxnRef());
      hinhThucThanhToanRepository.save(httt);

      // Tạo VNPay Payment URL
      long amountInLong = totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()).longValue();
      paymentUrl =
          vnPayService.createPaymentUrl(
              amountInLong,
              "Thanh toan don hang " + hoaDon.getMaHoaDon(),
              httt.getTxnRef(),
              "NCB",
              "vn",
              servletRequest);
    } else {
      // COD hoặc phương thức mặc định khác
      PhuongThucThanhToan pttt =
          phuongThucThanhToanRepository.findByTenPhuongThucContainingIgnoreCase("COD").stream()
              .findFirst()
              .orElseGet(
                  () -> {
                    PhuongThucThanhToan newPttt = new PhuongThucThanhToan();
                    newPttt.setMaPhuongThuc("PAY_COD");
                    newPttt.setTenPhuongThuc("COD");
                    newPttt.setAnhDaiDien("");
                    return phuongThucThanhToanRepository.save(newPttt);
                  });

      ThanhToan httt = new ThanhToan();
      httt.setPhuongThucThanhToan(pttt);
      httt.setSoTien(totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()));
      httt.setHoaDon(hoaDon);
      httt.setHinhThucThucTe(EntityHinhThucThucTe.TIEN_MAT);
      httt.setTrangThaiThanhToan(EntityTrangThaiThanhToan.PENDING);
      hinhThucThanhToanRepository.save(httt);
    }

    // Thông báo admin qua WebSocket (chỉ cho COD; VNPay gửi sau khi thanh toán thành công)
    if (!isVnpay) {
      try {
        ThongBao thongBao = new ThongBao();
        thongBao.setMaHoaDon(hoaDon.getMaHoaDon());
        thongBao.setHoVaTenKhachHang(hoaDon.getHoVaTenKhachHang());
        thongBao.setTongTien(
            hoaDon
                .getTongTienSauGiam()
                .add(hoaDon.getPhiVanChuyen() != null ? hoaDon.getPhiVanChuyen() : BigDecimal.ZERO));
        thongBao.setDaXem(false);
        thongBao.setTrangThai(EntityStatus.ACTIVE);
        thongBaoRepository.save(thongBao);

        Map<String, Object> wsMessage = new HashMap<>();
        wsMessage.put("id", thongBao.getId());
        wsMessage.put("hoaDonId", hoaDon.getId());
        wsMessage.put("maHoaDon", hoaDon.getMaHoaDon());
        wsMessage.put("hoVaTenKhachHang", hoaDon.getHoVaTenKhachHang());
        wsMessage.put("tongTien", thongBao.getTongTien());
        wsMessage.put("ngayTao", System.currentTimeMillis());
        wsMessage.put("daXem", false);
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
              @Override
              public void afterCommit() {
                messagingTemplate.convertAndSend("/topic/admin/thong-bao", wsMessage);
              }
            });
      } catch (Exception e) {
        log.error("Lỗi gửi thông báo admin: {}", e.getMessage());
      }
    }
    // VNPay: gửi mail sau khi xác nhận thanh toán (trong updatePaymentSuccess)
    if (!isVnpay) {
      String emailKhachHang = hoaDon.getEmailKhachHang();
      String maHoaDon = hoaDon.getMaHoaDon();
      BigDecimal tongThanhToan = totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen());
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              java.util.concurrent.CompletableFuture.runAsync(
                  () -> {
                    try {
                      emailService.sendEmail(
                          emailKhachHang,
                          "Xác nhận đặt hàng – " + maHoaDon + " - Elora Fashion",
                          "<div style='font-family:sans-serif;max-width:600px;margin:0 auto;'>"
                              + "<div style='background:linear-gradient(135deg,#1a0f00,#A98248);padding:24px 32px;text-align:center;border-radius:12px 12px 0 0;'>"
                              + "<h1 style='color:#fff;margin:0;font-size:20px;letter-spacing:2px;'>ELORA FASHION</h1>"
                              + "</div>"
                              + "<div style='background:#fff;padding:32px;border:1px solid #e0d5c0;border-top:none;'>"
                              + "<h2 style='color:#A98148;margin:0 0 16px;font-size:18px;'>Đặt hàng thành công</h2>"
                              + "<p style='color:#555;'>Cảm ơn bạn đã đặt hàng tại Elora Fashion.</p>"
                              + "<div style='background:#faf8f5;padding:16px;border-radius:8px;margin:16px 0;'>"
                              + "<p style='margin:4px 0;'><strong>Mã đơn hàng:</strong> "
                              + maHoaDon
                              + "</p>"
                              + "<p style='margin:4px 0;'><strong>Trạng thái:</strong> Chờ xác nhận</p>"
                              + "<p style='margin:4px 0;'><strong>Phương thức:</strong> COD</p>"
                              + "<p style='margin:4px 0;'><strong>Tổng tiền:</strong> "
                              + String.format("%,.0f", tongThanhToan)
                              + "₫</p>"
                              + "</div>"
                              + "<p style='color:#888;font-size:13px;'>Chúng tôi sẽ xử lý đơn hàng và gửi thông báo khi có cập nhật.</p>"
                              + "</div>"
                              + "<div style='background:#1a0f00;padding:16px;text-align:center;border-radius:0 0 12px 12px;'>"
                              + "<p style='color:#A98248;font-size:12px;margin:0;'>© Elora Fashion</p>"
                              + "</div>"
                              + "</div>");
                    } catch (Exception e) {
                      log.error("Lỗi gửi email xác nhận COD {}: {}", maHoaDon, e.getMessage());
                    }
                  });
            }
          });
    }


    CustomerCheckoutResponse response =
        new CustomerCheckoutResponse(
            hoaDon.getId(),
            hoaDon.getMaHoaDon(),
            paymentUrl,
            totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()));

    return new ResponseObject<>(response, HttpStatus.OK, "Đặt hàng thành công!");
  }

  @Override
  public ResponseObject<List<PhieuGiamGia>> getActiveVouchers() {
    LocalDateTime now = LocalDateTime.now();
    List<PhieuGiamGia> list =
        new ArrayList<>(customerVoucherRepository.findActivePublicVouchers(now));
    try {
      udpm.hn.server.infrastructure.security.user.UserPrincipal up =
          (udpm.hn.server.infrastructure.security.user.UserPrincipal)
              org.springframework.security.core.context.SecurityContextHolder.getContext()
                  .getAuthentication()
                  .getPrincipal();
      boolean isCustomer =
          up.getAuthorities().stream()
              .anyMatch(
                  a ->
                      a.getAuthority()
                          .equals(udpm.hn.server.infrastructure.constant.Role.CUSTOMER.name()));
      if (isCustomer && up.getId() != null) {
        list.addAll(customerVoucherRepository.findActivePersonalVouchers(now, up.getId()));
      }
    } catch (Exception ignored) {
    }
    list.sort(java.util.Comparator.comparing(PhieuGiamGia::getGiaTriGiamToiThieu));
    return new ResponseObject<>(list, HttpStatus.OK, "Lấy danh sách mã giảm giá thành công!");
  }
}
