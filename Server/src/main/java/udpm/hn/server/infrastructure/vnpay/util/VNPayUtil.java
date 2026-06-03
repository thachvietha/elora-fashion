package udpm.hn.server.infrastructure.vnpay.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class VNPayUtil {

  public static String hmacSHA512(String key, String data) {
    try {
      Mac hmac512 = Mac.getInstance("HmacSHA512");
      SecretKeySpec secretKey =
          new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
      hmac512.init(secretKey);
      byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : bytes) {
        sb.append(String.format("%02x", b));
      }
      return sb.toString();
    } catch (Exception e) {
      throw new RuntimeException("Error generating HMAC SHA512", e);
    }
  }

  public static String buildQueryString(Map<String, String> params) {
    List<String> fieldNames = new ArrayList<>(params.keySet());
    Collections.sort(fieldNames);
    StringBuilder query = new StringBuilder();
    StringBuilder hashData = new StringBuilder();

    for (String fieldName : fieldNames) {
      String value = params.get(fieldName);
      if (value != null && !value.isEmpty()) {
        hashData
            .append(fieldName)
            .append('=')
            .append(URLEncoder.encode(value, StandardCharsets.US_ASCII));
        query
            .append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII))
            .append('=')
            .append(URLEncoder.encode(value, StandardCharsets.US_ASCII));
        query.append('&');
        hashData.append('&');
      }
    }

    // Remove trailing &
    if (hashData.length() > 0) hashData.deleteCharAt(hashData.length() - 1);
    if (query.length() > 0) query.deleteCharAt(query.length() - 1);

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
    return ip;
  }

  public static String getCurrentDateTime() {
    java.time.LocalDateTime now = java.time.LocalDateTime.now();
    java.time.format.DateTimeFormatter formatter =
        java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    return now.format(formatter);
  }

  public static String generateTxnRef() {
    return getCurrentDateTime() + "_" + (int) (Math.random() * 1000000);
  }
}
