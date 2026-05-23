package udpm.hn.server.utils;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidationUtil {

  private static final String EMAIL_REGEX =
      "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}(\\.[A-Za-z]{2,})?$";

  private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

  private static final String PHONE_REGEX = "^0\\d{9}$";

  private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);

  private static final String CODE_REGEX = "^[a-zA-Z0-9._]+$";

  private static final String EMAIL_FPT_REGEX = "^[A-Za-z0-9._+-]+@fpt\\.edu\\.vn$";

  private static final String EMAIL_FE_REGEX = "^[A-Za-z0-9._+-]+@fe\\.edu\\.vn$";

  private static final String FULLNAME_REGEX = "^[\\p{L}]+([\\s'-][\\p{L}]+)+$";

  private static final String NAME_REGEX = "^[\\p{L}\\d\\s_#-]+$";

  private static final String URL_REGEX = "^(https?)://[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+([/?].*)?$";

  private static final String EMAIL_GMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@gmail\\.com$";

  private static final String DOMAIN_REGEX = "^(?=.{1,253}$)([a-zA-Z0-9-]{1,63}\\.)+[a-zA-Z]{2,}$";

  public static boolean isValidEmail(String email) {
    if (email == null) {
      return false;
    }
    Matcher matcher = EMAIL_PATTERN.matcher(email);
    return matcher.matches();
  }

  public static boolean isValidPhoneNumber(String phoneNumber) {
    if (phoneNumber == null) {
      return false;
    }
    Matcher matcher = PHONE_PATTERN.matcher(phoneNumber);
    return matcher.matches();
  }

  public static boolean isValidFullname(String name) {
    Pattern pattern = Pattern.compile(FULLNAME_REGEX);
    return name != null && pattern.matcher(name).matches();
  }

  public static boolean isValidName(String name) {
    Pattern pattern = Pattern.compile(NAME_REGEX);
    return name != null && pattern.matcher(name).matches();
  }

  public static boolean isValidCode(String code) {
    return code != null && code.matches(CODE_REGEX);
  }

  public static boolean isValidEmailFE(String email) {
    Pattern pattern = Pattern.compile(EMAIL_FE_REGEX);
    return email != null && pattern.matcher(email).matches();
  }

  public static boolean isValidEmailFPT(String email) {
    Pattern pattern = Pattern.compile(EMAIL_FPT_REGEX);
    return email != null && pattern.matcher(email).matches();
  }

  public static boolean isValidEmailGmail(String email) {
    Pattern pattern = Pattern.compile(EMAIL_GMAIL_REGEX);
    return email != null && pattern.matcher(email).matches();
  }

  public static boolean isValidDomain(String domain) {
    Pattern pattern = Pattern.compile(DOMAIN_REGEX);
    return domain != null && pattern.matcher(domain).matches();
  }

  public static boolean isValidIPv6CIDR(String cidr) {
    return cidr.matches("^([0-9a-fA-F:]+:+)+[0-9a-fA-F]+/\\d{1,3}$");
  }

  public static boolean isLocalhost(String ip) {
    if (ip == null) {
      return false;
    }
    return ip.equals("127.0.0.1") || ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1");
  }

  public static boolean isValidURL(String url) {
    try {
      URL u = new URL(url);
      u.toURI();
      return Pattern.compile(URL_REGEX).matcher(url).matches();
    } catch (MalformedURLException | URISyntaxException e) {
      return false;
    }
  }
}
