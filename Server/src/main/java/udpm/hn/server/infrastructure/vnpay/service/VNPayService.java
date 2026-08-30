package udpm.hn.server.infrastructure.vnpay.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.thongbao.repository.ThongBaoRepository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.ThanhToan;
import udpm.hn.server.entity.ThongBao;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;
import udpm.hn.server.infrastructure.email.AccountEmailService;
import udpm.hn.server.infrastructure.email.EmailService;
import udpm.hn.server.infrastructure.vnpay.config.VNPayConfig;
import udpm.hn.server.infrastructure.vnpay.util.VNPayUtil;
import udpm.hn.server.repository.HinhThucThanhToanRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.LichSuHoaDonRepository;
import udpm.hn.server.repository.PhuongThucThanhToanRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class VNPayService {
  private final ADBanHangRepository adBanHangRepository;
  private final VNPayConfig vnPayConfig;
  private final HoaDonRepository hoaDonRepository;
  private final PhuongThucThanhToanRepository phuongThucThanhToanRepository;
  private final HinhThucThanhToanRepository hinhThucThanhToanRepository;
  private final HoaDonChiTietRepository hoaDonChiTietRepository;
  //  private final SuatDatSanRepository suatDatSanRepository;
  //  private final ADChiTietDichVuHoaDonExtendRepository chiTietDichVuRepository;
  private final AccountEmailService accountEmailService;
  private final EmailService emailService;
  private final LichSuHoaDonRepository lichSuHoaDonRepository;
  private final ThongBaoRepository thongBaoRepository;
  private final SimpMessagingTemplate messagingTemplate;

  // ============================================================
  // 1. TẠO URL THANH TOÁN
  // ============================================================
  public String createPaymentUrl(
      long amount,
      String orderInfo,
      String txnRef,
      String bankCode,
      String language,
      HttpServletRequest request) {
    String ipAddress = VNPayUtil.getClientIpAddress(request);
    String createDate = VNPayUtil.getCurrentDateTime();

    Map<String, String> vnpParams = new TreeMap<>();
    vnpParams.put("vnp_Version", vnPayConfig.getVersion());
    vnpParams.put("vnp_Command", vnPayConfig.getCommand());
    vnpParams.put("vnp_TmnCode", vnPayConfig.getTmnCode());
    vnpParams.put("vnp_Amount", String.valueOf(amount * 100)); // VNPAY nhân 100
    vnpParams.put("vnp_CurrCode", vnPayConfig.getCurrCode());
    vnpParams.put("vnp_TxnRef", txnRef);
    vnpParams.put("vnp_OrderInfo", orderInfo);
    vnpParams.put("vnp_OrderType", vnPayConfig.getOrderType());
    vnpParams.put(
        "vnp_Locale",
        (language != null && !language.isEmpty()) ? language : vnPayConfig.getLocale());
    vnpParams.put("vnp_ReturnUrl", vnPayConfig.getReturnUrl());
    vnpParams.put("vnp_IpAddr", ipAddress);
    vnpParams.put("vnp_CreateDate", createDate);
    vnpParams.put("vnp_ExpireDate", VNPayUtil.getExpireDateTime());

    if (bankCode != null && !bankCode.isEmpty()) {
      vnpParams.put("vnp_BankCode", bankCode);
    }
    // Build query + hashData
    String[] parts = VNPayUtil.buildQueryString(vnpParams).split("\\|");
    String queryString = parts[0];
    String hashData = parts[1];

    String secureHash = VNPayUtil.hmacSHA512(vnPayConfig.getHashSecret(), hashData);
    log.debug(
        "VNPAY createPaymentUrl - TmnCode: {}, HashData: {}", vnPayConfig.getTmnCode(), hashData);
    String paymentUrl =
        vnPayConfig.getPayUrl() + "?" + queryString + "&vnp_SecureHash=" + secureHash;

    log.info("Created payment URL for txnRef: {}", txnRef);
    return paymentUrl;
  }

  // ============================================================
  // 2. XỬ LÝ RETURN URL (sau khi user thanh toán xong)
  // ============================================================
  public Map<String, Object> processReturn(Map<String, String> params) {
    Map<String, Object> result = new HashMap<>();

    String vnpSecureHash = params.get("vnp_SecureHash");

    // Loại bỏ hash khỏi params để verify
    Map<String, String> verifyParams = new TreeMap<>(params);
    verifyParams.remove("vnp_SecureHash");
    verifyParams.remove("vnp_SecureHashType");

    String[] parts = VNPayUtil.buildQueryString(verifyParams).split("\\|");
    String hashData = parts[1];
    String calculatedHash = VNPayUtil.hmacSHA512(vnPayConfig.getHashSecret(), hashData);

    boolean isValid = calculatedHash.equalsIgnoreCase(vnpSecureHash);
    String responseCode = params.get("vnp_ResponseCode");

    result.put("isValid", isValid);
    result.put("responseCode", responseCode);
    result.put("txnRef", params.get("vnp_TxnRef"));
    result.put("amount", Long.parseLong(params.getOrDefault("vnp_Amount", "0")) / 100);
    result.put("orderInfo", params.get("vnp_OrderInfo"));
    result.put("transactionNo", params.get("vnp_TransactionNo"));
    result.put("bankCode", params.get("vnp_BankCode"));
    result.put("payDate", params.get("vnp_PayDate"));

    if (!isValid) {
      result.put("message", "Chữ ký không hợp lệ");
    } else if ("00".equals(responseCode)) {
      result.put("message", "Thanh toán thành công");
    } else {
      result.put("message", getResponseMessage(responseCode));
    }

    return result;
  }

  // ============================================================
  // 3. IPN - Server to Server callback (VNPAY gọi vào server bạn)
  // ============================================================
  public Map<String, String> processIPN(Map<String, String> params) {
    Map<String, String> result = new HashMap<>();

    try {
      String vnpSecureHash = params.get("vnp_SecureHash");

      Map<String, String> verifyParams = new TreeMap<>(params);
      verifyParams.remove("vnp_SecureHash");
      verifyParams.remove("vnp_SecureHashType");

      String[] parts = VNPayUtil.buildQueryString(verifyParams).split("\\|");
      String hashData = parts[1];
      String calculatedHash = VNPayUtil.hmacSHA512(vnPayConfig.getHashSecret(), hashData);

      if (!calculatedHash.equalsIgnoreCase(vnpSecureHash)) {
        result.put("RspCode", "97");
        result.put("Message", "Invalid Checksum");
        return result;
      }

      String txnRef = params.get("vnp_TxnRef");
      String responseCode = params.get("vnp_ResponseCode");
      String transactionStatus = params.get("vnp_TransactionStatus");
      long amount = Long.parseLong(params.getOrDefault("vnp_Amount", "0")) / 100;

      log.info(
          "IPN received - txnRef: {}, responseCode: {}, amount: {}", txnRef, responseCode, amount);

      ThanhToan thanhToan = hinhThucThanhToanRepository.findByTxnRef(txnRef).orElse(null);
      if (thanhToan == null || thanhToan.getHoaDon() == null) {
        log.warn("IPN - Order not found: {}", txnRef);
        result.put("RspCode", "01");
        result.put("Message", "Order not found");
        return result;
      }

      HoaDon hoaDon = thanhToan.getHoaDon();

      long dbAmount =
          hoaDon
              .getTongTienSauGiam()
              .add(
                  hoaDon.getPhiVanChuyen() != null
                      ? hoaDon.getPhiVanChuyen()
                      : java.math.BigDecimal.ZERO)
              .longValue();
      if (amount != dbAmount) {
        log.warn("IPN - Amount mismatch for {}: expected {}, got {}", txnRef, dbAmount, amount);
        result.put("RspCode", "02");
        result.put("Message", "Amount mismatch");
        return result;
      }

      if (hoaDon.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.TAO_MOI) {
        log.warn(
            "IPN - Order {} already processed (status: {})", txnRef, hoaDon.getTrangThaiHoaDon());
        result.put("RspCode", "00");
        result.put("Message", "Order already processed");
        return result;
      }

      if ("00".equals(responseCode) && "00".equals(transactionStatus)) {
        updatePaymentSuccess(
            txnRef, params.get("vnp_TransactionNo"), params.get("vnp_PayDate"), amount);
        log.info("IPN - Payment SUCCESS for txnRef: {}", txnRef);
        result.put("RspCode", "00");
        result.put("Message", "Confirm Success");
      } else {
        updatePaymentFailed(
            txnRef, params.get("vnp_TransactionNo"), params.get("vnp_PayDate"), amount);
        log.warn("IPN - Payment FAILED for txnRef: {}, code: {}", txnRef, responseCode);
        result.put("RspCode", "00");
        result.put("Message", "Confirm Success");
      }

    } catch (Exception e) {
      log.error("IPN processing error", e);
      result.put("RspCode", "99");
      result.put("Message", "Unknown error");
    }

    return result;
  }

  // ============================================================
  // 4. QUERY TRANSACTION (kiểm tra trạng thái giao dịch)
  // ============================================================
  public Map<String, Object> queryTransaction(
      String txnRef, String transDate, String orderInfo, HttpServletRequest request)
      throws Exception {
    String requestId = VNPayUtil.generateTxnRef();
    String createDate = VNPayUtil.getCurrentDateTime();
    String ipAddress = VNPayUtil.getClientIpAddress(request);

    Map<String, Object> requestBody = new LinkedHashMap<>();
    requestBody.put("vnp_RequestId", requestId);
    requestBody.put("vnp_Version", vnPayConfig.getVersion());
    requestBody.put("vnp_Command", "querydr");
    requestBody.put("vnp_TmnCode", vnPayConfig.getTmnCode());
    requestBody.put("vnp_TxnRef", txnRef);
    requestBody.put("vnp_OrderInfo", orderInfo);
    requestBody.put("vnp_TransDate", transDate);
    requestBody.put("vnp_CreateDate", createDate);
    requestBody.put("vnp_IpAddr", ipAddress);

    // Tạo checksum
    String hashData =
        requestId
            + "|"
            + vnPayConfig.getVersion()
            + "|querydr|"
            + vnPayConfig.getTmnCode()
            + "|"
            + txnRef
            + "|"
            + transDate
            + "|"
            + createDate
            + "|"
            + ipAddress
            + "|"
            + orderInfo;

    String secureHash = VNPayUtil.hmacSHA512(vnPayConfig.getHashSecret(), hashData);
    requestBody.put("vnp_SecureHash", secureHash);

    return callVNPayAPI(vnPayConfig.getApiUrl() + "/query", requestBody);
  }

  // ============================================================
  // 5. REFUND (hoàn tiền)
  // ============================================================
  public Map<String, Object> refundTransaction(
      String txnRef,
      long amount,
      String transactionType, // "02" = toàn phần, "03" = một phần
      String transDate,
      String user,
      String orderInfo,
      HttpServletRequest request)
      throws Exception {
    String requestId = VNPayUtil.generateTxnRef();
    String createDate = VNPayUtil.getCurrentDateTime();
    String ipAddress = VNPayUtil.getClientIpAddress(request);
    String amountStr = String.valueOf(amount * 100);

    Map<String, Object> requestBody = new LinkedHashMap<>();
    requestBody.put("vnp_RequestId", requestId);
    requestBody.put("vnp_Version", vnPayConfig.getVersion());
    requestBody.put("vnp_Command", "refund");
    requestBody.put("vnp_TmnCode", vnPayConfig.getTmnCode());
    requestBody.put("vnp_TransactionType", transactionType);
    requestBody.put("vnp_TxnRef", txnRef);
    requestBody.put("vnp_Amount", amountStr);
    requestBody.put("vnp_OrderInfo", orderInfo);
    requestBody.put("vnp_TransDate", transDate);
    requestBody.put("vnp_CreateBy", user);
    requestBody.put("vnp_CreateDate", createDate);
    requestBody.put("vnp_IpAddr", ipAddress);

    // Tạo checksum
    String hashData =
        requestId
            + "|"
            + vnPayConfig.getVersion()
            + "|refund|"
            + vnPayConfig.getTmnCode()
            + "|"
            + transactionType
            + "|"
            + txnRef
            + "|"
            + amountStr
            + "|"
            + transDate
            + "|"
            + user
            + "|"
            + createDate
            + "|"
            + ipAddress
            + "|"
            + orderInfo;

    String secureHash = VNPayUtil.hmacSHA512(vnPayConfig.getHashSecret(), hashData);
    requestBody.put("vnp_SecureHash", secureHash);

    return callVNPayAPI(vnPayConfig.getApiUrl() + "/refund", requestBody);
  }

  // ============================================================
  // HELPER: Gọi API VNPAY
  // ============================================================
  private Map<String, Object> callVNPayAPI(String url, Map<String, Object> body) throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    String jsonBody = mapper.writeValueAsString(body);

    HttpClient client = HttpClient.newHttpClient();
    HttpRequest httpRequest =
        HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

    HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    log.info("VNPAY API response: {}", response.body());

    return mapper.readValue(response.body(), Map.class);
  }

  // ============================================================
  // HELPER: Mô tả mã lỗi VNPAY
  // ============================================================
  private String getResponseMessage(String responseCode) {
    return switch (responseCode) {
      case "00" -> "Giao dịch thành công";
      case "07" -> "Trừ tiền thành công. GD bị nghi ngờ gian lận";
      case "09" -> "Thẻ/Tài khoản chưa đăng ký dịch vụ InternetBanking";
      case "10" -> "Xác thực thông tin thẻ/TK không đúng quá 3 lần";
      case "11" -> "Đã hết hạn chờ thanh toán";
      case "12" -> "Thẻ/Tài khoản bị khóa";
      case "13" -> "Nhập sai OTP";
      case "24" -> "Khách hàng hủy giao dịch";
      case "51" -> "Tài khoản không đủ số dư";
      case "65" -> "Vượt hạn mức giao dịch trong ngày";
      case "75" -> "Ngân hàng thanh toán đang bảo trì";
      case "79" -> "Nhập sai mật khẩu thanh toán quá số lần quy định";
      default -> "Giao dịch thất bại (code: " + responseCode + ")";
    };
  }

  public void updatePaymentSuccess(
      String txnRef, String transactionNo, String payDate, long amount) {
    try {
      // Tìm giao dịch theo txnRef VNPay, lấy hoá đơn tương ứng
      ThanhToan thanhToan =
          hinhThucThanhToanRepository
              .findByTxnRef(txnRef)
              .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch: " + txnRef));
      HoaDon hoaDon = thanhToan.getHoaDon();

      // VNPay bắn cả /return lẫn /ipn, người dùng lại có thể tải lại URL trả về, nên hàm này
      // chạy nhiều lần cho cùng một giao dịch. Ghi nhớ trạng thái trước khi ghi đè để phân biệt
      // lần ghi nhận đầu tiên với các lần gọi lặp.
      boolean daGhiNhanThanhToanTruocDo =
          EntityTrangThaiThanhToan.SUCCESS.equals(thanhToan.getTrangThaiThanhToan());

      // 2. Update
      thanhToan.setMaGiaoDich(transactionNo);
      thanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.SUCCESS);
      LocalDateTime thoiGianThanhToan =
          LocalDateTime.parse(payDate, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

      thanhToan.setThoiGianThanhToan(thoiGianThanhToan);
      hinhThucThanhToanRepository.save(thanhToan);

      // Chuyển hoá đơn sang CHO_XAC_NHAN.
      // Nhận cả đơn đang DA_HUY: đơn quá hạn có thể bị scheduler tự huỷ ngay trong lúc khách
      // đang trả tiền trên trang VNPay. Tiền đã bị trừ nên phải khôi phục đơn, nếu bỏ qua thì
      // khách mất tiền mà đơn vẫn hiện "Đã huỷ" và admin không hề được báo.
      EntityTrangThaiHoaDon trangThaiTruocThanhToan = hoaDon.getTrangThaiHoaDon();
      // Chỉ khôi phục đơn đã huỷ ở đúng lần ghi nhận thanh toán đầu tiên, và khi admin chưa
      // hoàn tiền. Nếu khách đã thanh toán xong rồi mới bấm huỷ thì lần gọi lặp sau đó không
      // được phép dựng đơn dậy, nếu không sẽ phá luồng huỷ đơn và hoàn tiền bên quản lý hoá đơn.
      boolean duocKhoiPhucDonDaHuy =
          trangThaiTruocThanhToan == EntityTrangThaiHoaDon.DA_HUY
              && !daGhiNhanThanhToanTruocDo
              && !udpm.hn.server.infrastructure.constant.EntityDaHoanPhi.DA_HOAN_PHI.equals(
                  hoaDon.getDaHoanPhi());
      if (trangThaiTruocThanhToan == EntityTrangThaiHoaDon.TAO_MOI || duocKhoiPhucDonDaHuy) {
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.CHO_XAC_NHAN);
        hoaDonRepository.save(hoaDon);
        udpm.hn.server.entity.LichSuHoaDon ls = new udpm.hn.server.entity.LichSuHoaDon();
        ls.setHoaDon(hoaDon);
        ls.setHanhDong("Chờ xác nhận");
        if (trangThaiTruocThanhToan == EntityTrangThaiHoaDon.DA_HUY) {
          ls.setGhiChu(
              "Đơn đã bị huỷ trước đó nhưng khách thanh toán VNPay thành công, khôi phục lại đơn");
          log.warn(
              "VNPay - đơn {} đang ở trạng thái Đã huỷ nhưng thanh toán thành công, đã khôi phục",
              hoaDon.getMaHoaDon());
        }
        ls.setThoiGianHanhDong(java.time.LocalDateTime.now());
        ls.setLoaiNguoiThucHien(
            udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien.HE_THONG);
        ls.setTenNguoiThucHien("VNPay");
        lichSuHoaDonRepository.save(ls);

        // Thông báo admin: chỉ khi đơn đã sang Chờ xác nhận
        try {
          ThongBao thongBao = new ThongBao();
          thongBao.setMaHoaDon(hoaDon.getMaHoaDon());
          thongBao.setHoVaTenKhachHang(hoaDon.getHoVaTenKhachHang());
          thongBao.setTongTien(
              hoaDon
                  .getTongTienSauGiam()
                  .add(
                      hoaDon.getPhiVanChuyen() != null
                          ? hoaDon.getPhiVanChuyen()
                          : java.math.BigDecimal.ZERO));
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
          messagingTemplate.convertAndSend("/topic/admin/thong-bao", wsMessage);
        } catch (Exception ex) {
          log.error("Lỗi gửi thông báo admin VNPay: {}", ex.getMessage());
        }
      }

      List<HoaDonChiTiet> chiTietPhieuDatLichList = hoaDonChiTietRepository.findByHoaDon(hoaDon);

      // Kiểm tra lại đơn ở bước cuối của VNPay (sau khi khách nhập OTP và thanh toán xong):
      // số tiền VNPay thực thu phải khớp tổng tiền đơn, và hàng phải còn bán được. Tiền đã bị
      // trừ nên không chặn giao dịch ở đây, nhưng phải ghi lại rõ để admin xử lý trước khi
      // xác nhận đơn.
      ghiNhanSaiLechSauThanhToan(hoaDon, chiTietPhieuDatLichList, amount);

      // Gửi email xác nhận thanh toán
      if (hoaDon.getEmailKhachHang() != null && !hoaDon.getEmailKhachHang().isBlank()) {
        accountEmailService.sendOrderConfirmationEmail(
            hoaDon,
            chiTietPhieuDatLichList,
            "VNPay - Chuyển khoản",
            "Chờ xác nhận",
            "Thanh toán thành công"
        );
      }

    } catch (Exception e) {
      log.error("❌ Update payment failed - txnRef: {}", txnRef, e);
    }
  }

  /**
   * Đối chiếu đơn hàng với dữ liệu mới nhất ngay sau khi VNPay báo thanh toán thành công. Ghi một
   * dòng lịch sử cảnh báo nếu số tiền thực thu lệch với tổng tiền đơn, hoặc nếu sản phẩm đã ngừng
   * kinh doanh / không còn đủ tồn kho trong lúc khách đang thanh toán.
   */
  private void ghiNhanSaiLechSauThanhToan(
      HoaDon hoaDon, List<HoaDonChiTiet> chiTietList, long amount) {
    try {
      List<String> canhBao = new ArrayList<>();

      java.math.BigDecimal tienPhaiTra =
          (hoaDon.getTongTienSauGiam() != null
                  ? hoaDon.getTongTienSauGiam()
                  : java.math.BigDecimal.ZERO)
              .add(
                  hoaDon.getPhiVanChuyen() != null
                      ? hoaDon.getPhiVanChuyen()
                      : java.math.BigDecimal.ZERO);
      java.math.BigDecimal tienDaTra = java.math.BigDecimal.valueOf(amount);
      if (tienPhaiTra.compareTo(tienDaTra) != 0) {
        canhBao.add(
            "Số tiền VNPay thu được ("
                + tienDaTra.toPlainString()
                + ") lệch so với tổng tiền đơn hàng ("
                + tienPhaiTra.toPlainString()
                + ")");
      }

      for (HoaDonChiTiet ct : chiTietList) {
        udpm.hn.server.entity.SanPhamChiTiet spct = ct.getSanPhamChiTiet();
        if (spct == null) {
          continue;
        }
        String tenSanPham =
            spct.getSanPham() != null
                ? spct.getSanPham().getTenSanPham()
                : spct.getMaSanPhamChiTiet();
        boolean ngungKinhDoanh =
            EntityStatus.INACTIVE.equals(spct.getTrangThai())
                || (spct.getSanPham() != null
                    && EntityStatus.INACTIVE.equals(spct.getSanPham().getTrangThai()));
        if (ngungKinhDoanh) {
          canhBao.add(
              "Sản phẩm " + tenSanPham + " đã ngừng kinh doanh trong lúc khách thanh toán");
        } else if (spct.getSoLuong() != null
            && ct.getSoLuong() != null
            && spct.getSoLuong() < ct.getSoLuong()) {
          canhBao.add(
              "Sản phẩm "
                  + tenSanPham
                  + " chỉ còn "
                  + spct.getSoLuong()
                  + " trong kho nhưng đơn đặt "
                  + ct.getSoLuong());
        }
      }

      if (canhBao.isEmpty()) {
        return;
      }

      log.warn(
          "VNPay - đơn {} có sai lệch sau khi thanh toán: {}", hoaDon.getMaHoaDon(), canhBao);
      udpm.hn.server.entity.LichSuHoaDon lichSu = new udpm.hn.server.entity.LichSuHoaDon();
      lichSu.setHoaDon(hoaDon);
      lichSu.setHanhDong("Cảnh báo sau thanh toán");
      lichSu.setGhiChu(String.join("; ", canhBao));
      lichSu.setThoiGianHanhDong(LocalDateTime.now());
      lichSu.setLoaiNguoiThucHien(
          udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien.HE_THONG);
      lichSu.setTenNguoiThucHien("VNPay");
      lichSuHoaDonRepository.save(lichSu);
    } catch (Exception e) {
      log.error("Lỗi đối chiếu đơn sau thanh toán VNPay: {}", e.getMessage());
    }
  }

  public void updatePaymentCancelled(
      String txnRef, String transactionNo, String payDate, long amount) {
    try {
      // Tìm giao dịch theo txnRef VNPay, lấy hoá đơn tương ứng
      ThanhToan thanhToan =
          hinhThucThanhToanRepository
              .findByTxnRef(txnRef)
              .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch: " + txnRef));
      HoaDon hoaDon = thanhToan.getHoaDon();

      // 2. Update
      thanhToan.setMaGiaoDich(transactionNo);
      thanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.CANCELLED);
      LocalDateTime thoiGianThanhToan =
          LocalDateTime.parse(payDate, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

      thanhToan.setThoiGianThanhToan(thoiGianThanhToan);
      hinhThucThanhToanRepository.save(thanhToan);

      // Hủy đơn nếu chưa xác nhận
      if (hoaDon.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.TAO_MOI) {
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
        hoaDonRepository.save(hoaDon);
        udpm.hn.server.entity.LichSuHoaDon ls = new udpm.hn.server.entity.LichSuHoaDon();
        ls.setHoaDon(hoaDon);
        ls.setHanhDong("Đã hủy");
        ls.setThoiGianHanhDong(java.time.LocalDateTime.now());
        ls.setLoaiNguoiThucHien(
            udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien.HE_THONG);
        ls.setTenNguoiThucHien("VNPay");
        ls.setGhiChu("Khách hàng hủy thanh toán VNPay");
        lichSuHoaDonRepository.save(ls);
      }

    } catch (Exception e) {
      log.error("❌ Update payment failed - txnRef: {}", txnRef, e);
    }
  }

  public void updatePaymentFailed(
      String txnRef, String transactionNo, String payDate, long amount) {
    try {
      // Tìm giao dịch theo txnRef VNPay, lấy hoá đơn tương ứng
      ThanhToan thanhToan =
          hinhThucThanhToanRepository
              .findByTxnRef(txnRef)
              .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch: " + txnRef));
      HoaDon hoaDon = thanhToan.getHoaDon();

      // 2. Update
      thanhToan.setMaGiaoDich(transactionNo);
      thanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.FAILED);
      LocalDateTime thoiGianThanhToan =
          LocalDateTime.parse(payDate, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

      thanhToan.setThoiGianThanhToan(thoiGianThanhToan);
      hinhThucThanhToanRepository.save(thanhToan);

      // Hủy đơn nếu chưa xác nhận
      if (hoaDon.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.TAO_MOI) {
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
        hoaDonRepository.save(hoaDon);
        udpm.hn.server.entity.LichSuHoaDon ls = new udpm.hn.server.entity.LichSuHoaDon();
        ls.setHoaDon(hoaDon);
        ls.setHanhDong("Đã hủy");
        ls.setThoiGianHanhDong(java.time.LocalDateTime.now());
        ls.setLoaiNguoiThucHien(
            udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien.HE_THONG);
        ls.setTenNguoiThucHien("VNPay");
        ls.setGhiChu("Thanh toán VNPay thất bại");
        lichSuHoaDonRepository.save(ls);
      }

    } catch (Exception e) {
      log.error("❌ Update payment failed - txnRef: {}", txnRef, e);
    }
  }
}
