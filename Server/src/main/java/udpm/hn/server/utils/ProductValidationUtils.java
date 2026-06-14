package udpm.hn.server.utils;

import java.text.Normalizer;
import java.util.Optional;
import java.util.regex.Pattern;

public final class ProductValidationUtils {

  private static final Pattern ALLOWED_NAME_PATTERN =
      Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N}\\s&.,:'’()/%+#°®™-]*$");
  private static final Pattern HAS_LETTER_PATTERN = Pattern.compile(".*\\p{L}.*");
  private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("^#[0-9A-F]{6}$");

  private ProductValidationUtils() {
  }

  public static String normalizeName(String value) {
    String normalized =
        Normalizer.normalize(
            Optional.ofNullable(value).orElse(""),
            Normalizer.Form.NFC);
    return normalized.trim().replaceAll("[\\p{Z}\\s]+", " ");
  }

  public static Optional<String> validateName(
      String value,
      String fieldLabel,
      int minLength,
      int maxLength,
      boolean allowNumericOnly) {
    if (value.isBlank()) {
      return Optional.of(fieldLabel + " không được để trống");
    }
    if (hasInvalidSpacing(value)) {
      return Optional.of(
          fieldLabel
              + " không được có khoảng trắng ở đầu, cuối hoặc nhiều khoảng trắng liên tiếp");
    }
    if (value.length() < minLength || value.length() > maxLength) {
      return Optional.of(
          fieldLabel + " phải từ " + minLength + " đến " + maxLength + " ký tự");
    }
    if (!ALLOWED_NAME_PATTERN.matcher(value).matches()) {
      return Optional.of(
          fieldLabel + " chứa ký tự không hợp lệ");
    }
    if (!allowNumericOnly && !HAS_LETTER_PATTERN.matcher(value).matches()) {
      return Optional.of(fieldLabel + " phải chứa ít nhất một chữ cái");
    }
    return Optional.empty();
  }

  private static boolean hasInvalidSpacing(String value) {
    boolean previousWasSpace = false;
    int index = 0;

    while (index < value.length()) {
      int codePoint = value.codePointAt(index);
      boolean isSpace = Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint);

      if (isSpace) {
        // Chỉ chấp nhận đúng một dấu cách thường giữa hai phần của tên.
        if (codePoint != ' '
            || index == 0
            || index + Character.charCount(codePoint) == value.length()
            || previousWasSpace) {
          return true;
        }
      }

      previousWasSpace = isSpace;
      index += Character.charCount(codePoint);
    }
    return false;
  }

  public static String normalizeHex(String value) {
    String hex = Optional.ofNullable(value).orElse("").trim().toUpperCase();
    return !hex.isBlank() && !hex.startsWith("#") ? "#" + hex : hex;
  }

  public static boolean isValidHex(String value) {
    return HEX_COLOR_PATTERN.matcher(value).matches();
  }
}
