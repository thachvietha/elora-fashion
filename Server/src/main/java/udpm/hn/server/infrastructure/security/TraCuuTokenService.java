package udpm.hn.server.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Cấp và kiểm tra "vé tra cứu" cho khách vãng lai.
 *
 * <p>Khách không đăng nhập nên không có token đăng nhập, nhưng vẫn cần chứng minh mình đã vượt qua
 * bước tra cứu bằng mã đơn + số điện thoại trước khi được xem hay huỷ đơn. Vé chính là bằng chứng
 * đó: một chuỗi ký bằng HMAC-SHA256, gắn với đúng một hoá đơn và có hạn dùng ngắn.
 *
 * <p>Không dùng id hoá đơn làm bằng chứng vì id nằm trên thanh địa chỉ — nó đi vào lịch sử trình
 * duyệt, link chia sẻ, header referer. Vé nằm trong header nên không bị lộ theo đường đó.
 */
@Service
@Slf4j
public class TraCuuTokenService {

  /** Vé chỉ sống trong một phiên tra cứu, đủ để xem và thao tác rồi hết hạn. */
  private static final int HAN_VE_PHUT = 30;

  private static final String THUAT_TOAN = "HmacSHA256";
  private static final String DAU_PHAN_CACH = ".";

  private final String khoaKy;

  public TraCuuTokenService(@Value("${jwt.secret}") String khoaKy) {
    this.khoaKy = khoaKy;
  }

  /** Phát vé cho một hoá đơn. Trả về null nếu không phát được, nơi gọi tự quyết cách xử lý. */
  public String phatVe(String hoaDonId) {
    if (hoaDonId == null || hoaDonId.isBlank()) {
      return null;
    }
    long hetHan = System.currentTimeMillis() + HAN_VE_PHUT * 60_000L;
    String noiDung = hoaDonId + "|" + hetHan;
    String chuKy = ky(noiDung);
    if (chuKy == null) {
      return null;
    }
    return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(noiDung.getBytes(StandardCharsets.UTF_8))
        + DAU_PHAN_CACH
        + chuKy;
  }

  /**
   * Vé có hợp lệ cho đúng hoá đơn này không: chữ ký đúng, chưa hết hạn, và id trong vé khớp id đang
   * được thao tác. Kiểm cả ba nên vé của đơn A không dùng được cho đơn B.
   */
  public boolean veHopLe(String ve, String hoaDonId) {
    if (ve == null || ve.isBlank() || hoaDonId == null || hoaDonId.isBlank()) {
      return false;
    }
    int viTriPhanCach = ve.lastIndexOf(DAU_PHAN_CACH);
    if (viTriPhanCach <= 0 || viTriPhanCach == ve.length() - 1) {
      return false;
    }

    try {
      String phanNoiDung = ve.substring(0, viTriPhanCach);
      String chuKyNhanDuoc = ve.substring(viTriPhanCach + 1);
      String noiDung =
          new String(Base64.getUrlDecoder().decode(phanNoiDung), StandardCharsets.UTF_8);

      String chuKyMongDoi = ky(noiDung);
      if (chuKyMongDoi == null) {
        return false;
      }
      // So sánh hằng thời gian, không dùng equals để tránh dò chữ ký qua thời gian phản hồi
      if (!MessageDigest.isEqual(
          chuKyMongDoi.getBytes(StandardCharsets.UTF_8),
          chuKyNhanDuoc.getBytes(StandardCharsets.UTF_8))) {
        return false;
      }

      int viTriGach = noiDung.lastIndexOf('|');
      if (viTriGach <= 0) {
        return false;
      }
      String idTrongVe = noiDung.substring(0, viTriGach);
      long hetHan = Long.parseLong(noiDung.substring(viTriGach + 1));

      return hoaDonId.equals(idTrongVe) && System.currentTimeMillis() < hetHan;
    } catch (Exception e) {
      // Vé rác, sai định dạng, base64 hỏng — đều coi như không hợp lệ
      return false;
    }
  }

  private String ky(String noiDung) {
    try {
      Mac mac = Mac.getInstance(THUAT_TOAN);
      mac.init(new SecretKeySpec(khoaKy.getBytes(StandardCharsets.UTF_8), THUAT_TOAN));
      byte[] chuKy = mac.doFinal(noiDung.getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(chuKy);
    } catch (Exception e) {
      log.error("Không ký được vé tra cứu: {}", e.getMessage());
      return null;
    }
  }
}
