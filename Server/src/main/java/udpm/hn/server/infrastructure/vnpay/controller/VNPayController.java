package udpm.hn.server.infrastructure.vnpay.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.ThanhToan;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.vnpay.config.VNPayConfig;
import udpm.hn.server.infrastructure.vnpay.service.VNPayService;
import udpm.hn.server.infrastructure.vnpay.util.VNPayUtil;
import udpm.hn.server.repository.HinhThucThanhToanRepository;
import udpm.hn.server.repository.HoaDonRepository;

@Slf4j
@RestController
@RequestMapping(MappingConstants.API_VNPAY)
@RequiredArgsConstructor
public class VNPayController {

  private final VNPayService vnPayService;
  private final VNPayConfig vnPayConfig;
  private final HoaDonRepository hoaDonRepository;
  private final HinhThucThanhToanRepository hinhThucThanhToanRepository;

  @Value("${frontend.url}")
  private String frontendUrl;

  // ============================================================
  // 1. TẠO URL THANH TOÁN
  // POST /api/vnpay/create-payment
  // Body: { "amount": 100000, "orderInfo": "Thanh toan don hang #123",
  //         "txnRef": "DH123", "bankCode": "", "language": "vn" }
  // ============================================================
  @PostMapping("/create-payment")
  public ResponseEntity<Map<String, Object>> createPayment(
      @RequestBody Map<String, Object> body, HttpServletRequest request) {
    Map<String, Object> result = new HashMap<>();
    try {
      long amount = Long.parseLong(body.get("amount").toString());
      String orderInfo = body.getOrDefault("orderInfo", "Thanh toan").toString();
      String txnRef =
          body.containsKey("txnRef") ? body.get("txnRef").toString() : VNPayUtil.generateTxnRef();
      String bankCode = body.getOrDefault("bankCode", "").toString();
      String language = body.getOrDefault("language", "vn").toString();

      String paymentUrl =
          vnPayService.createPaymentUrl(amount, orderInfo, txnRef, bankCode, language, request);

      result.put("code", "00");
      result.put("message", "success");
      result.put("paymentUrl", paymentUrl);
      result.put("txnRef", txnRef);

    } catch (Exception e) {
      log.error("Create payment error", e);
      result.put("code", "99");
      result.put("message", e.getMessage());
    }
    return ResponseEntity.ok(result);
  }

  // ============================================================
  // 2. RETURN URL (VNPAY redirect user về sau thanh toán)
  // GET /api/vnpay/return?vnp_ResponseCode=00&...
  // ============================================================
  @GetMapping("/return")
  public void paymentReturn(
      @RequestParam Map<String, String> params, jakarta.servlet.http.HttpServletResponse response)
      throws java.io.IOException {
    Map<String, Object> result = vnPayService.processReturn(params);

    Boolean isValid = (Boolean) result.get("isValid");
    String responseCode = params.get("vnp_ResponseCode");
    String txnRef = params.get("vnp_TxnRef");
    String transactionNo = params.get("vnp_TransactionNo");
    String payDate = params.get("vnp_PayDate");
    long amount = Long.parseLong(params.getOrDefault("vnp_Amount", "0")) / 100;

    String redirectPath = "/dat-san/thanh-toan/ket-qua";
    try {
      HoaDon hoaDon = resolveHoaDonByTxnRef(txnRef);
      if (hoaDon != null && EntityLoaiHoaDon.TRUC_TUYEN.equals(hoaDon.getLoaiHoaDon())) {
        redirectPath = "/customer/checkout/result";
      }
    } catch (Exception e) {
      log.error("Error finding HoaDon for VNPay redirect", e);
    }

    String maHoaDon = "";
    try {
      HoaDon hd = resolveHoaDonByTxnRef(txnRef);
      if (hd != null) maHoaDon = hd.getMaHoaDon();
    } catch (Exception e) {
      log.error("Error finding HoaDon for maHoaDon", e);
    }

    String feUrl =
        frontendUrl
            + redirectPath
            + "?code="
            + responseCode
            + "&txnRef="
            + txnRef
            + "&maHoaDon="
            + (maHoaDon.isEmpty() ? txnRef : maHoaDon)
            + "&isValid="
            + isValid
            + "&amount="
            + amount
            + "&transactionNo="
            + transactionNo
            + "&payDate="
            + payDate;

    if (Boolean.TRUE.equals(isValid) && "00".equals(responseCode)) {
      vnPayService.updatePaymentSuccess(txnRef, transactionNo, payDate, amount);
    } else if ("24".equals(responseCode)) {
      vnPayService.updatePaymentCancelled(txnRef, transactionNo, payDate, amount);
    } else {
      vnPayService.updatePaymentFailed(txnRef, transactionNo, payDate, amount);
    }
    response.sendRedirect(feUrl);
  }

  // Resolve hoá đơn từ txnRef VNPay (txnRef giờ là mã duy nhất của giao dịch, không còn là ID hoá đơn)
  private HoaDon resolveHoaDonByTxnRef(String txnRef) {
    return hinhThucThanhToanRepository
        .findByTxnRef(txnRef)
        .map(ThanhToan::getHoaDon)
        .orElse(null);
  }

  // ============================================================
  // 3. IPN - VNPAY gọi server của bạn để xác nhận giao dịch
  // GET /api/vnpay/ipn?vnp_ResponseCode=00&...
  // Lưu ý: URL này phải public, VNPAY cần gọi được từ internet
  // ============================================================
  @GetMapping("/ipn")
  public ResponseEntity<Map<String, String>> paymentIPN(@RequestParam Map<String, String> params) {
    Map<String, String> result = vnPayService.processIPN(params);
    return ResponseEntity.ok(result);
  }

  // ============================================================
  // 4. QUERY TRANSACTION
  // POST /api/vnpay/query
  // Body: { "txnRef": "DH123", "transDate": "20240101120000", "orderInfo": "Query DH123" }
  // ============================================================
  @PostMapping("/query")
  public ResponseEntity<Map<String, Object>> queryTransaction(
      @RequestBody Map<String, String> body, HttpServletRequest request) {
    try {
      Map<String, Object> result =
          vnPayService.queryTransaction(
              body.get("txnRef"),
              body.get("transDate"),
              body.getOrDefault("orderInfo", "Query transaction " + body.get("txnRef")),
              request);
      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("Query transaction error", e);
      Map<String, Object> error = new HashMap<>();
      error.put("code", "99");
      error.put("message", e.getMessage());
      return ResponseEntity.ok(error);
    }
  }

  // ============================================================
  // 5. REFUND
  // POST /api/vnpay/refund
  // Body: { "txnRef": "DH123", "amount": 100000, "transactionType": "02",
  //         "transDate": "20240101120000", "user": "admin", "orderInfo": "Hoan tien" }
  // ============================================================
  @PostMapping("/refund")
  public ResponseEntity<Map<String, Object>> refundTransaction(
      @RequestBody Map<String, Object> body, HttpServletRequest request) {
    try {
      Map<String, Object> result =
          vnPayService.refundTransaction(
              body.get("txnRef").toString(),
              Long.parseLong(body.get("amount").toString()),
              body.getOrDefault("transactionType", "02").toString(),
              body.get("transDate").toString(),
              body.getOrDefault("user", "system").toString(),
              body.getOrDefault("orderInfo", "Hoan tien don hang " + body.get("txnRef")).toString(),
              request);
      return ResponseEntity.ok(result);
    } catch (Exception e) {
      log.error("Refund error", e);
      Map<String, Object> error = new HashMap<>();
      error.put("code", "99");
      error.put("message", e.getMessage());
      return ResponseEntity.ok(error);
    }
  }
}
