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
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutPreviewResponse;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutResponse;
import udpm.hn.server.core.customer.repository.CustomerVoucherRepository;
import udpm.hn.server.core.customer.service.CustomerCheckoutService;
import udpm.hn.server.entity.*;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.*;
import udpm.hn.server.infrastructure.email.EmailService;
import udpm.hn.server.infrastructure.security.TraCuuTokenService;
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
  udpm.hn.server.infrastructure.email.AccountEmailService accountEmailService;
  SimpMessagingTemplate messagingTemplate;
  ThongBaoRepository thongBaoRepository;
  TraCuuTokenService traCuuTokenService;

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

    // 2. Tính tiền hàng + phiếu giảm giá.
    // Dùng chung logic với previewCheckout() để số tiền khách nhìn thấy lúc xác nhận
    // và số tiền thực sự bị tính không bao giờ lệch nhau.
    KetQuaTinhToan ketQua = tinhToanDonHang(request.getItems(), request.getPhieuGiamGiaId());
    ketQua.nemLoiNeuCo();

    BigDecimal totalAmountBeforeDiscount = ketQua.tongTienTruocGiam;
    List<HoaDonChiTiet> hoaDonChiTiets = new ArrayList<>();
    for (DongTinhToan dong : ketQua.dongList) {
      HoaDonChiTiet hdct = new HoaDonChiTiet();
      hdct.setHoaDon(hoaDon);
      hdct.setSanPhamChiTiet(dong.spct);
      hdct.setSoLuong(dong.soLuong);
      hdct.setDonGia(dong.donGia);
      hdct.setGiaBanTruocGiam(dong.spct.getGiaBan());
      hdct.setThanhTien(dong.thanhTien);
      hoaDonChiTiets.add(hdct);
    }

    hoaDon.setTongTienTruocGiam(totalAmountBeforeDiscount);

    // 3. Xử lý Voucher giảm giá
    BigDecimal voucherDiscountAmount = ketQua.tienGiamVoucher;
    if (ketQua.phieuGiamGia != null) {
      PhieuGiamGia pgg = ketQua.phieuGiamGia;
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

    // 4. Lưu Lịch sử hoá đơn.
    // Ghi đúng trạng thái đơn vừa được tạo: đơn VNPay còn phải chờ khách thanh toán nên chỉ là
    // "Tạo mới"; mốc "Chờ xác nhận" do VNPayService ghi khi thanh toán thành công. Nếu ở đây cũng
    // ghi "Chờ xác nhận" thì đơn VNPay sẽ có hai mốc trùng nhau trên dòng thời gian.
    LichSuHoaDon lichSu = new LichSuHoaDon();
    lichSu.setHoaDon(hoaDon);
    lichSu.setThoiGianHanhDong(LocalDateTime.now());
    lichSu.setHanhDong(isVnpay ? "Tạo mới" : "Chờ xác nhận");
    if (isVnpay) {
      lichSu.setGhiChu("Đơn đã được tạo, đang chờ khách thanh toán VNPay");
    }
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
                      accountEmailService.sendOrderConfirmationEmail(
                          hoaDon,
                          hoaDonChiTiets,
                          "COD",
                          "Chờ xác nhận",
                          "Đặt hàng thành công"
                      );
                    } catch (Exception e) {
                      log.error("Lỗi gửi email xác nhận COD {}: {}", maHoaDon, e.getMessage());
                    }
                  });
            }
          });
    }


    // Khách vãng lai cần vé để quay lại đơn ở giỏ hàng, màn kết quả và luồng thanh toán lại —
    // những chỗ không đi qua trang tra cứu. Khách đã đăng nhập dùng token đăng nhập nên không cần.
    String traCuuToken =
        hoaDon.getKhachHang() == null ? traCuuTokenService.phatVe(hoaDon.getId()) : null;

    CustomerCheckoutResponse response =
        new CustomerCheckoutResponse(
            hoaDon.getId(),
            hoaDon.getMaHoaDon(),
            paymentUrl,
            totalAmountAfterDiscount.add(hoaDon.getPhiVanChuyen()),
            traCuuToken);

    return new ResponseObject<>(response, HttpStatus.OK, "Đặt hàng thành công!");
  }

  // ============================================================
  // KIỂM TRA LẠI ĐƠN HÀNG TRƯỚC KHI ĐẶT
  // ============================================================

  /**
   * Tính lại toàn bộ đơn hàng theo dữ liệu mới nhất trong DB nhưng KHÔNG tạo hoá đơn, để màn thanh
   * toán đối chiếu với những gì khách đang nhìn thấy. Khác với {@link #checkout}, phương thức này
   * không ném lỗi khi có vấn đề mà trả về mô tả vấn đề để giao diện hiển thị cảnh báo cho khách tự
   * quyết định.
   */
  @Override
  public ResponseObject<CustomerCheckoutPreviewResponse> previewCheckout(
      CustomerCheckoutRequest request) {
    if (request.getItems() == null || request.getItems().isEmpty()) {
      throw new AppException(HttpStatus.BAD_REQUEST, "Giỏ hàng trống!");
    }

    KetQuaTinhToan ketQua = tinhToanDonHang(request.getItems(), request.getPhieuGiamGiaId());

    List<CustomerCheckoutPreviewResponse.Item> items = new ArrayList<>();
    for (DongTinhToan dong : ketQua.dongList) {
      items.add(
          CustomerCheckoutPreviewResponse.Item.builder()
              .productDetailId(dong.spct.getId())
              .tenSanPham(dong.spct.getSanPham().getTenSanPham())
              .mauSac(dong.spct.getMauSac() != null ? dong.spct.getMauSac().getTenMauSac() : null)
              .kichCo(dong.spct.getKichCo() != null ? dong.spct.getKichCo().getTenKichCo() : null)
              .soLuong(dong.soLuong)
              .soLuongTonKho(dong.spct.getSoLuong())
              .donGia(dong.donGia)
              .giaBanGoc(dong.spct.getGiaBan())
              .thanhTien(dong.thanhTien)
              .conKinhDoanh(dong.conKinhDoanh)
              .duTonKho(dong.duTonKho)
              .dotGiamGiaDangApDung(dong.tenDotGiamGiaList)
              .build());
    }

    boolean coChonVoucher =
        request.getPhieuGiamGiaId() != null && !request.getPhieuGiamGiaId().isEmpty();

    CustomerCheckoutPreviewResponse data =
        CustomerCheckoutPreviewResponse.builder()
            .items(items)
            .tongTienTruocGiam(ketQua.tongTienTruocGiam)
            .tienGiamVoucher(ketQua.tienGiamVoucher)
            .tongTienSauGiam(ketQua.tongTienTruocGiam.subtract(ketQua.tienGiamVoucher))
            .voucherHopLe(coChonVoucher && ketQua.phieuGiamGia != null)
            .maPhieuGiamGia(
                ketQua.phieuGiamGiaGoc != null ? ketQua.phieuGiamGiaGoc.getMaPhieuGiamGia() : null)
            .moTaGiamGia(moTaCachGiamCuaPhieu(ketQua.phieuGiamGiaGoc))
            .voucherLyDo(ketQua.loiVoucher)
            .loiChanDon(ketQua.loiChanDon)
            .build();

    return new ResponseObject<>(data, HttpStatus.OK, "Kiểm tra đơn hàng thành công");
  }

  /**
   * Diễn giải cách phiếu giảm giá tính tiền để cảnh báo nói được vì sao số tiền giảm đổi, ví dụ
   * "giảm 10% tổng tiền hàng, tối đa 50.000đ".
   */
  private String moTaCachGiamCuaPhieu(PhieuGiamGia pgg) {
    if (pgg == null || pgg.getGiaTriGiam() == null) {
      return null;
    }
    if (EntityLoaiGiamGia.PHAN_TRAM.equals(pgg.getLoaiGiamGia())) {
      String moTa =
          "giảm " + pgg.getGiaTriGiam().stripTrailingZeros().toPlainString() + "% tổng tiền hàng";
      if (pgg.getGiamToiDa() != null) {
        moTa = moTa + ", tối đa " + dinhDangTien(pgg.getGiamToiDa());
      }
      return moTa;
    }
    return "giảm cố định " + dinhDangTien(pgg.getGiaTriGiam());
  }

  private String dinhDangTien(BigDecimal value) {
    return String.format("%,d", value.setScale(0, RoundingMode.HALF_UP).longValue())
            .replace(',', '.')
        + "đ";
  }

  /** Một dòng hàng đã được tính giá theo dữ liệu mới nhất trong DB. */
  private static class DongTinhToan {
    SanPhamChiTiet spct;
    Long soLuong;
    BigDecimal donGia;
    BigDecimal thanhTien;
    boolean conKinhDoanh = true;
    boolean duTonKho = true;
    /** Tên các đợt giảm giá đang áp cho biến thể, rỗng nghĩa là đang bán giá gốc. */
    List<String> tenDotGiamGiaList = new ArrayList<>();
  }

  /** Kết quả tính toán cả đơn, kèm vấn đề phát hiện được (nếu có). */
  private static class KetQuaTinhToan {
    List<DongTinhToan> dongList = new ArrayList<>();
    /** Phiếu tìm được theo id, giữ lại kể cả khi không dùng được để còn mô tả cho khách. */
    PhieuGiamGia phieuGiamGiaGoc;
    BigDecimal tongTienTruocGiam = BigDecimal.ZERO;
    BigDecimal tienGiamVoucher = BigDecimal.ZERO;
    PhieuGiamGia phieuGiamGia;
    String loiChanDon;
    HttpStatus loiChanDonStatus;
    String loiVoucher;
    HttpStatus loiVoucherStatus;

    /** Chỉ giữ lỗi đầu tiên, đúng như hành vi ném lỗi tuần tự trước đây của checkout(). */
    void ghiLoiChanDon(HttpStatus status, String message) {
      if (loiChanDon == null) {
        loiChanDon = message;
        loiChanDonStatus = status;
      }
    }

    void ghiLoiVoucher(HttpStatus status, String message) {
      if (loiVoucher == null) {
        loiVoucher = message;
        loiVoucherStatus = status;
      }
    }

    void nemLoiNeuCo() {
      if (loiChanDon != null) {
        throw new AppException(loiChanDonStatus, loiChanDon);
      }
      if (loiVoucher != null) {
        throw new AppException(loiVoucherStatus, loiVoucher);
      }
    }
  }

  /**
   * Tính tiền hàng và tiền giảm của phiếu giảm giá theo dữ liệu mới nhất trong DB. Mọi vấn đề (hết
   * hàng, ngừng kinh doanh, voucher hết hiệu lực...) được ghi lại thay vì ném ngay, để cùng một
   * đoạn tính toán phục vụ được cả luồng đặt hàng lẫn luồng kiểm tra trước khi đặt.
   */
  private KetQuaTinhToan tinhToanDonHang(
      List<CustomerCheckoutRequest.Item> items, String phieuGiamGiaId) {
    KetQuaTinhToan kq = new KetQuaTinhToan();
    LocalDateTime now = LocalDateTime.now();

    for (CustomerCheckoutRequest.Item itemReq : items) {
      SanPhamChiTiet spct =
          sanPhamChiTietRepository.findById(itemReq.getProductDetailId()).orElse(null);
      if (spct == null) {
        kq.ghiLoiChanDon(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy sản phẩm chi tiết: " + itemReq.getProductDetailId());
        continue;
      }

      DongTinhToan dong = new DongTinhToan();
      dong.spct = spct;
      dong.soLuong = itemReq.getQuantity();

      if (spct.getTrangThai() == EntityStatus.INACTIVE
          || spct.getSanPham().getTrangThai() == EntityStatus.INACTIVE) {
        dong.conKinhDoanh = false;
        kq.ghiLoiChanDon(
            HttpStatus.BAD_REQUEST,
            "Sản phẩm " + spct.getSanPham().getTenSanPham() + " đã ngừng kinh doanh");
      }

      if (spct.getSoLuong() < itemReq.getQuantity()) {
        dong.duTonKho = false;
        kq.ghiLoiChanDon(
            HttpStatus.BAD_REQUEST,
            "Sản phẩm " + spct.getSanPham().getTenSanPham() + " (Mã: " + spct.getMaSanPhamChiTiet() + ") không đủ số lượng trong kho, hiện tại chỉ còn " + spct.getSoLuong() + " sản phẩm!");
      }

      // Tính đơn giá sau giảm. Nếu sản phẩm nằm trong nhiều đợt giảm giá cùng lúc thì lấy
      // trung bình cộng giá sau giảm của các đợt — đúng bằng công thức mà query hiển thị
      // giá cho khách (CustomerSanPhamRepository.getChiTietVariantsBySanPhamId) đang dùng,
      // để giá khách nhìn thấy và giá bị tính luôn bằng nhau.
      List<ChiTietDotGiamGia> dsChiTietDot =
          chiTietDotGiamGiaRepository.findActiveBySpct(spct.getId(), now).stream()
              .filter(ct -> ct.getGiaSauGiam() != null)
              .toList();
      List<BigDecimal> dsGiaSauGiam =
          dsChiTietDot.stream().map(ChiTietDotGiamGia::getGiaSauGiam).toList();
      dong.tenDotGiamGiaList =
          dsChiTietDot.stream()
              .map(ct -> ct.getDotGiamGia() != null ? ct.getDotGiamGia().getTenDotGiamGia() : null)
              .filter(Objects::nonNull)
              .toList();

      dong.donGia =
          (dsGiaSauGiam.isEmpty()
                  ? spct.getGiaBan()
                  : dsGiaSauGiam.stream()
                      .reduce(BigDecimal.ZERO, BigDecimal::add)
                      .divide(BigDecimal.valueOf(dsGiaSauGiam.size()), 0, RoundingMode.HALF_UP))
              .setScale(2, RoundingMode.HALF_UP);

      dong.thanhTien = dong.donGia.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
      kq.tongTienTruocGiam = kq.tongTienTruocGiam.add(dong.thanhTien);
      kq.dongList.add(dong);
    }

    // Phiếu giảm giá
    if (phieuGiamGiaId == null || phieuGiamGiaId.isEmpty()) {
      return kq;
    }

    PhieuGiamGia pgg = customerVoucherRepository.findById(phieuGiamGiaId).orElse(null);
    kq.phieuGiamGiaGoc = pgg;
    BigDecimal toiThieu = BigDecimal.ZERO;
    if (pgg != null && pgg.getGiaTriGiamToiThieu() != null) {
      toiThieu = pgg.getGiaTriGiamToiThieu();
    }

    if (pgg == null) {
      kq.ghiLoiVoucher(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu giảm giá!");
    } else if (EntityStatus.INACTIVE.equals(pgg.getTrangThai())
        || pgg.getTrangThaiPhieuGiamGia() != EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG) {
      kq.ghiLoiVoucher(
          HttpStatus.BAD_GATEWAY, "Phiếu giảm giá đã kết thúc hoặc không còn hiệu lực!");
    } else if (pgg.getSoLuong() != null && pgg.getSoLuong() <= 0) {
      kq.ghiLoiVoucher(HttpStatus.BAD_REQUEST, "Phiếu giảm giá đã hết số lượng sử dụng!");
    } else if (kq.tongTienTruocGiam.compareTo(toiThieu) < 0) {
      kq.ghiLoiVoucher(
          HttpStatus.BAD_REQUEST, "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng phiếu giảm giá!");
    } else {
      BigDecimal giam;
      if (EntityLoaiGiamGia.PHAN_TRAM.equals(pgg.getLoaiGiamGia())) {
        BigDecimal discount =
            kq.tongTienTruocGiam
                .multiply(pgg.getGiaTriGiam())
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        giam =
            (pgg.getGiamToiDa() != null && discount.compareTo(pgg.getGiamToiDa()) > 0)
                ? pgg.getGiamToiDa()
                : discount;
      } else {
        giam = pgg.getGiaTriGiam();
      }

      // Giới hạn giảm giá không vượt quá tổng tiền trước giảm
      if (giam.compareTo(kq.tongTienTruocGiam) > 0) {
        giam = kq.tongTienTruocGiam;
      }

      kq.tienGiamVoucher = giam;
      kq.phieuGiamGia = pgg;
    }

    return kq;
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
