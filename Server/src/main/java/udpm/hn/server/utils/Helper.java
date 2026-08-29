package udpm.hn.server.utils;

import static java.util.Map.entry;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.PaginationConstant;

@Slf4j
public class Helper {
  private static final ObjectMapper objectMapper = new ObjectMapper();

  public static String getIdUser() {
    try {
      udpm.hn.server.infrastructure.security.user.UserPrincipal userPrincipal =
          (udpm.hn.server.infrastructure.security.user.UserPrincipal)
              org.springframework.security.core.context.SecurityContextHolder.getContext()
                  .getAuthentication()
                  .getPrincipal();
      return userPrincipal.getId();
    } catch (Exception e) {
      return null;
    }
  }

  public static String appendWildcard(String url) {
    return url + "/**";
  }

  private static final SecureRandom random = new SecureRandom();
  private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
  public static final String DEFAULT_AVATAR_URL =
      "https://res.cloudinary.com/dkeb5f3nm/image/upload/v1771331932/circle_avatar_l5obre.png";

  public static long getCurrentTime() {
    return Calendar.getInstance().getTimeInMillis();
  }

  public static Pageable createPageable(PageableRequest request, String defaultSortBy) {
    return PageRequest.of(
        request.getPage() - 1,
        request.getSize() == 0 ? PaginationConstant.DEFAULT_SIZE : request.getSize(),
        Sort.by(
            (Sort.Direction.fromString(request.getOrderBy()) == Sort.Direction.DESC
                    || request.getOrderBy() == null)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC,
            (request.getSortBy() == null || request.getSortBy().isEmpty())
                ? defaultSortBy
                : request.getSortBy()));
  }

  public static Pageable createPageable(
      PageableRequest request, String defaultSortBy, String defaultOrderBy) {
    int page = request.getPage() - 1;
    int size = request.getSize() == 0 ? PaginationConstant.DEFAULT_SIZE : request.getSize();
    Sort.Direction direction =
        request.getOrderBy() == null || request.getOrderBy().isEmpty()
            ? Sort.Direction.fromString(defaultOrderBy)
            : Sort.Direction.fromString(request.getOrderBy());
    String sortBy = request.getSortBy();
    if (sortBy == null || sortBy.isEmpty()) {
      sortBy = defaultSortBy;
    }
    return PageRequest.of(page, size, Sort.by(direction, sortBy));
  }

  public static Pageable createPageable(PageableRequest request) {
    return createPageable(request, "created_date", "DESC");
  }

  public static ResponseEntity<?> createResponseEntity(ResponseObject<?> responseObject) {
    return new ResponseEntity<>(responseObject, responseObject.getStatus());
  }

  public static boolean isValidPhoneNumber(String phoneNumber) {
    String regex = "^0[0-9]{9,10}$";
    Pattern pattern = Pattern.compile(regex);
    Matcher matcher = pattern.matcher(phoneNumber);
    return !matcher.matches();
  }

  public static String replaceManySpaceToOneSpace(String name) {
    // Thay thế tất cả khoảng trắng liên tiếp bằng dấu gạch dưới
    return name.replaceAll("\\s+", " ");
  }

  public static String replaceSpaceToEmpty(String name) {
    // Thay thế tất cả khoảng trắng liên tiếp bằng dấu gạch dưới
    return name.replaceAll("\\s+", "");
  }

  public static String normalizeSpace(String name) {
    return name.trim().replaceAll("\\s+", " ");
  }

  private static final Map<Character, Character> SPECIAL_CHAR_MAP = new HashMap<>();

  static {
    SPECIAL_CHAR_MAP.put('đ', 'd');
    SPECIAL_CHAR_MAP.put('Đ', 'D');
    SPECIAL_CHAR_MAP.put('ơ', 'o');
    SPECIAL_CHAR_MAP.put('Ơ', 'O');
    SPECIAL_CHAR_MAP.put('ớ', 'o');
    SPECIAL_CHAR_MAP.put('ờ', 'o');
    SPECIAL_CHAR_MAP.put('ở', 'o');
    SPECIAL_CHAR_MAP.put('ỡ', 'o');
    SPECIAL_CHAR_MAP.put('ợ', 'o');
    SPECIAL_CHAR_MAP.put('ố', 'o');
    SPECIAL_CHAR_MAP.put('ồ', 'o');
    SPECIAL_CHAR_MAP.put('ổ', 'o');
    SPECIAL_CHAR_MAP.put('ỗ', 'o');
    SPECIAL_CHAR_MAP.put('ộ', 'o');
    SPECIAL_CHAR_MAP.put('ớ', 'o');
    SPECIAL_CHAR_MAP.put('ờ', 'o');
    SPECIAL_CHAR_MAP.put('ở', 'o');
    SPECIAL_CHAR_MAP.put('ỡ', 'o');
    SPECIAL_CHAR_MAP.put('ợ', 'o');
    SPECIAL_CHAR_MAP.put('ă', 'a');
    SPECIAL_CHAR_MAP.put('ắ', 'a');
    SPECIAL_CHAR_MAP.put('ằ', 'a');
    SPECIAL_CHAR_MAP.put('ẵ', 'a');
    SPECIAL_CHAR_MAP.put('ặ', 'a');
    SPECIAL_CHAR_MAP.put('â', 'a');
    SPECIAL_CHAR_MAP.put('ấ', 'a');
    SPECIAL_CHAR_MAP.put('ầ', 'a');
    SPECIAL_CHAR_MAP.put('ẩ', 'a');
    SPECIAL_CHAR_MAP.put('ẫ', 'a');
    SPECIAL_CHAR_MAP.put('ậ', 'a');
    SPECIAL_CHAR_MAP.put('ư', 'u');
    SPECIAL_CHAR_MAP.put('ứ', 'u');
    SPECIAL_CHAR_MAP.put('ừ', 'u');
    SPECIAL_CHAR_MAP.put('ử', 'u');
    SPECIAL_CHAR_MAP.put('ữ', 'u');
    SPECIAL_CHAR_MAP.put('ự', 'u');
    // Thêm các ký tự khác nếu cần
  }

  public static String generateCodeFromName(String name) {
    // Chuyển role name chuỗi thành chữ hoa
    String upperCaseString = name.toUpperCase();

    // Thay thế các ký tự đặc biệt
    StringBuilder stringBuilder = new StringBuilder();
    for (char c : upperCaseString.toCharArray()) {
      if (SPECIAL_CHAR_MAP.containsKey(c)) {
        stringBuilder.append(SPECIAL_CHAR_MAP.get(c));
      } else {
        stringBuilder.append(c);
      }
    }
    String replacedString = stringBuilder.toString();

    // Loại bỏ dấu
    String normalizedString = Normalizer.normalize(replacedString, Normalizer.Form.NFD);
    String withoutAccentString = normalizedString.replaceAll("\\p{M}", "");

    // Thay thế tất cả khoảng trắng liên tiếp bằng dấu gạch dưới
    return withoutAccentString.replaceAll("\\s+", "_");
  }

  public static final Map<String, String> PROVINCE_SHORT_CODE =
      Map.ofEntries(
          entry("01", "HN"),
          entry("79", "HCM"),
          entry("HP", "HP"),
          entry("48", "DN"),
          entry("46", "TT_HU"),
          entry("92", "CT"),
          entry("22", "QN"),
          entry("04", "CB"),
          entry("20", "LS"),
          entry("11", "DB"),
          entry("12", "LC"),
          entry("14", "SL"),
          entry("38", "TH"),
          entry("40", "NA"),
          entry("42", "HT"),
          entry("08", "TQ"),
          entry("15", "LCai"),
          entry("19", "TN"),
          entry("25", "PT"),
          entry("24", "BN"),
          entry("33", "HY"),
          entry("37", "NB"),
          entry("44", "QT"),
          entry("51", "QNg"),
          entry("52", "GL"),
          entry("56", "KH"),
          entry("68", "LD"),
          entry("66", "DakL"),
          entry("75", "DNai"),
          entry("80", "TNin"),
          entry("86", "VL"),
          entry("82", "DT"),
          entry("96", "CM"),
          entry("91", "AG"));

  public static <T> T readJson(String json, Class<T> clazz) {
    try {
      if (json == null || json.isBlank()) {
        return null;
      }
      return objectMapper.readValue(json, clazz);
    } catch (Exception e) {
      return null;
    }
  }

  public static String randomMaALLEntity(String ma) {
    StringBuilder sb = new StringBuilder();

    // 1. Thêm tiền tố nhập vào (Ví dụ: HD) -> HD-
    sb.append(ma.toUpperCase()).append("-");

    // 2. Random 3 chữ cái ngẫu nhiên cho phần ở giữa -> HD-BYT-
    for (int i = 0; i < 3; i++) {
      sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
    }
    sb.append("-");

    // 3. Random 6 ký tự (chữ + số) cho phần đuôi -> HD-BYT-47HU9K
    for (int i = 0; i < 6; i++) {
      sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
    }

    return sb.toString();
  }

  public static String extractPublicId(String url) {
    try {
      String[] parts = url.split("/upload/");
      String path = parts[1];

      if (path.startsWith("v")) {
        path = path.substring(path.indexOf("/") + 1);
      }

      return path.substring(0, path.lastIndexOf("."));

    } catch (Exception e) {
      return null;
    }
  }

  public static String removeAccent(String input) {
    if (input == null) return "";

    String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
    Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    return pattern.matcher(normalized).replaceAll("").replaceAll("đ", "d").replaceAll("Đ", "D");
  }

  public static String generateBaseUsername(String hoVaTen) {
    if (hoVaTen == null || hoVaTen.trim().isEmpty()) {
      return "";
    }

    // 🔥 Bỏ dấu trước
    String noAccent = removeAccent(hoVaTen);

    String[] parts = noAccent.trim().split("\\s+");

    String lastName = parts[parts.length - 1];
    StringBuilder sb = new StringBuilder();

    // Lấy toàn bộ tên cuối
    sb.append(lastName.substring(0, 1).toUpperCase() + lastName.substring(1).toLowerCase());

    // Lấy chữ cái đầu các phần phía trước
    for (int i = 0; i < parts.length - 1; i++) {
      sb.append(parts[i].substring(0, 1).toLowerCase());
    }

    return sb.toString();
  }

  public static String generateRandomPassword() {
    String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    SecureRandom random = new SecureRandom();

    StringBuilder password = new StringBuilder();

    for (int i = 0; i < 10; i++) {
      int index = random.nextInt(chars.length());
      password.append(chars.charAt(index));
    }

    return password.toString();
  }

  public static String normalizeDiaChiExcel(String input) {
    String temp = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD);
    temp = temp.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    return temp.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_");
  }

  public static String getCellValue(Cell cell) {

    if (cell == null) {
      return null;
    }

    switch (cell.getCellType()) {
      case STRING:
        return cell.getStringCellValue().trim();

      case NUMERIC:
        if (DateUtil.isCellDateFormatted(cell)) {
          return cell.getLocalDateTimeCellValue().toLocalDate().toString(); // yyyy-MM-dd
        }
        return String.valueOf((long) cell.getNumericCellValue());

      case BOOLEAN:
        return String.valueOf(cell.getBooleanCellValue());

      case FORMULA:
        return cell.getCellFormula();

      case BLANK:
      default:
        return null;
    }
  }

  public static String getCellValue2(
      Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {

    if (cell == null) return null;

    return formatter.formatCellValue(cell, evaluator).trim();
  }

  public static String generateQRBase64(String content) {
    try {
      Map<com.google.zxing.EncodeHintType, Object> hints =
          new java.util.EnumMap<>(com.google.zxing.EncodeHintType.class);
      hints.put(com.google.zxing.EncodeHintType.CHARACTER_SET, "UTF-8");
      hints.put(
          com.google.zxing.EncodeHintType.ERROR_CORRECTION,
          com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M);
      hints.put(com.google.zxing.EncodeHintType.MARGIN, 1);

      com.google.zxing.common.BitMatrix bitMatrix =
          new com.google.zxing.qrcode.QRCodeWriter()
              .encode(content, com.google.zxing.BarcodeFormat.QR_CODE, 250, 250, hints);

      java.awt.image.BufferedImage qrImage =
          com.google.zxing.client.j2se.MatrixToImageWriter.toBufferedImage(bitMatrix);

      java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
      javax.imageio.ImageIO.write(qrImage, "PNG", bos);
      return java.util.Base64.getEncoder().encodeToString(bos.toByteArray());

    } catch (Exception e) {
      log.error("Lỗi tạo QR: {}", e.getMessage());
      throw new RuntimeException("Không thể tạo mã QR", e);
    }
  }

  /**
   * Định dạng LocalDate sang chuỗi String theo pattern mong muốn. Ví dụ: 2026-03-22 -> "22-03-2026"
   */
  public static String formatDate(java.time.LocalDate date, String pattern) {
    if (date == null) {
      return "";
    }
    try {
      java.time.format.DateTimeFormatter formatter =
          java.time.format.DateTimeFormatter.ofPattern(pattern);
      return date.format(formatter);
    } catch (Exception e) {
      log.error("Lỗi định dạng ngày tháng: {}", e.getMessage());
      return date.toString();
    }
  }

  // ================= HÀM UTILS BỔ TRỢ ĐỂ CODE SẠCH HƠN =================

  // Hàm gán viền nhanh
  public static void setBorders(CellStyle style) {
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
  }

  // Hàm tạo nhanh cell style có cấu hình màu chữ, màu nền dựa theo RGB
  public static CellStyle createColorStyle(
      XSSFWorkbook workbook, java.awt.Color bgColor, java.awt.Color textColor) {
    CellStyle style = workbook.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setVerticalAlignment(VerticalAlignment.CENTER);
    setBorders(style);

    // Gán màu nền tinh tế
    XSSFColor xssfBgColor = new XSSFColor(bgColor, null);
    ((XSSFCellStyle) style).setFillForegroundColor(xssfBgColor);
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

    // Gán màu chữ tương ứng đi kèm
    Font font = workbook.createFont();
    font.setBold(true); // Để chữ đậm trông như các tag badge ngoài Frontend
    XSSFColor xssfTextColor = new XSSFColor(textColor, null);
    ((XSSFFont) font).setColor(xssfTextColor);
    style.setFont(font);

    return style;
  }

  /** Overload hàm formatDate với định dạng mặc định dd/MM/yyyy (phổ biến tại VN) */
  public static String formatDateMacDinh(java.time.LocalDate date) {
    return formatDate(date, "dd/MM/yyyy");
  }

  public static String chuyenTT(
      EntityTrangThaiHoaDon currentStatus, EntityTrangThaiHoaDon nextStatus) {
    if (currentStatus == null || nextStatus == null) {
      return "Trạng thái không hợp lệ";
    }

    // Bạn có thể tùy biến hiển thị chữ đẹp hơn thay vì dùng tên gốc của Enum (ví dụ: CHO_XAC_NHAN
    // -> Chờ xác nhận)
    String currentName = getTenTrangThai(currentStatus);
    String nextName = getTenTrangThai(nextStatus);
    return "Nhân viên đã chuyển trạng thái từ: " + currentName + " -> " + nextName;
  }

  // Hàm bổ trợ để "vietsub" hiển thị cho đẹp, phục vụ việc ghi log hoặc hiển thị timeline hiển thị
  private static String getTenTrangThai(EntityTrangThaiHoaDon status) {
    switch (status) {
      case TAO_MOI:
        return "Tạo mới";
      case CHO_NHAP_HANG:
        return "Chờ nhập hàng";
      case CHO_XAC_NHAN:
        return "Chờ xác nhận";
      case DA_XAC_NHAN:
        return "Đã xác nhận";
      case CHO_GIAO_HANG:
        return "Chờ giao hàng";
      case DANG_GIAO_HANG:
        return "Đang giao hàng";
      case GAP_SU_CO:
        return "Gặp sự cố";
      case DA_GIAO_HANG:
        return "Đã giao hàng";
      case DA_HOAN_THANH:
        return "Đã hoàn thành";
      case DA_HUY:
        return "Đã hủy";
      default:
        return status.name();
    }
  }
}
