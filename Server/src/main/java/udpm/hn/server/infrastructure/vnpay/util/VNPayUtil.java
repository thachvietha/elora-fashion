package udpm.hn.server.infrastructure.vnpay.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class VNPayUtil {

  /**
   * HMAC SHA512 - Copy chính xác từ code demo VNPAY v2.1.0
   * Lưu ý: key.getBytes() dùng default charset, data.getBytes() dùng UTF-8
   */
  public static String hmacSHA512(final String key, final String data) {
    try {
      if (key == null || data == null) {
        throw new NullPointerException();
      }
      final Mac hmac512 = Mac.getInstance("HmacSHA512");
      byte[] hmacKeyBytes = key.getBytes();
      final SecretKeySpec secretKey = new SecretKeySpec(hmacKeyBytes, "HmacSHA512");
      hmac512.init(secretKey);
      byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
      byte[] result = hmac512.doFinal(dataBytes);
      StringBuilder sb = new StringBuilder(2 * result.length);
      for (byte b : result) {
        sb.append(String.format("%02x", b & 0xff));
      }
      return sb.toString();
    } catch (Exception ex) {
      return "";
    }
  }

  /**
   * Build query string và hash data - Đúng chuẩn VNPAY v2.1.0 Java sample
   * hashData: fieldName (raw) + "=" + URLEncoder.encode(fieldValue)
   * query: URLEncoder.encode(fieldName) + "=" + URLEncoder.encode(fieldValue)
   */
  public static String buildQueryString(Map<String, String> params) {
    List fieldNames = new ArrayList(params.keySet());
    Collections.sort(fieldNames);

    StringBuilder hashData = new StringBuilder();
    StringBuilder query = new StringBuilder();
    Iterator itr = fieldNames.iterator();

    while (itr.hasNext()) {
      String fieldName = (String) itr.next();
      String fieldValue = (String) params.get(fieldName);
      if ((fieldValue != null) && (fieldValue.length() > 0)) {
        // Build hash data
        hashData.append(fieldName);
        hashData.append('=');
        hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));

        // Build query
        query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII));
        query.append('=');
        query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));

        if (itr.hasNext()) {
          query.append('&');
          hashData.append('&');
        }
      }
    }

    return query.toString() + "|" + hashData.toString();
  }

  public static String getClientIpAddress(jakarta.servlet.http.HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getRemoteAddr();
    }
    if (ip != null && ip.contains(",")) {
      ip = ip.split(",")[0].trim();
    }
    if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
      ip = "127.0.0.1";
    }
    return ip;
  }

  public static String getCurrentDateTime() {
    java.time.LocalDateTime now = java.time.LocalDateTime.now();
    java.time.format.DateTimeFormatter formatter =
        java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    return now.format(formatter);
  }

  public static String getExpireDateTime() {
    java.time.LocalDateTime now = java.time.LocalDateTime.now().plusMinutes(15);
    java.time.format.DateTimeFormatter formatter =
        java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    return now.format(formatter);
  }

  public static String generateTxnRef() {
    return getCurrentDateTime() + "_" + (int) (Math.random() * 1000000);
  }
}
