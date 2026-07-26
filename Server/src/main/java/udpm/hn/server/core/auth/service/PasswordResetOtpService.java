package udpm.hn.server.core.auth.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityUserType;

@Service
public class PasswordResetOtpService {

  private static final int OTP_EXPIRE_MINUTES = 5;
  private static final int MAX_ATTEMPTS = 5;
  private final SecureRandom secureRandom = new SecureRandom();
  private final Map<String, OtpData> otpStore = new ConcurrentHashMap<>();

  public String createOtp(String email, EntityUserType userType) {
    String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
    otpStore.put(
        key(email, userType),
        new OtpData(otp, LocalDateTime.now().plusMinutes(OTP_EXPIRE_MINUTES), 0));
    return otp;
  }

  public void verifyAndConsume(String email, EntityUserType userType, String otp) {
    String key = key(email, userType);
    OtpData data = otpStore.get(key);

    if (data == null) {
      throw AppException.badRequest("Mã OTP không tồn tại hoặc đã được sử dụng");
    }
    if (LocalDateTime.now().isAfter(data.expiredAt())) {
      otpStore.remove(key);
      throw AppException.badRequest("Mã OTP đã hết hạn");
    }
    if (data.attempts() >= MAX_ATTEMPTS) {
      otpStore.remove(key);
      throw AppException.badRequest("Bạn đã nhập sai OTP quá số lần cho phép");
    }
    if (otp == null || !data.code().equals(otp.trim())) {
      otpStore.put(key, new OtpData(data.code(), data.expiredAt(), data.attempts() + 1));
      throw AppException.badRequest("Mã OTP không đúng");
    }

    otpStore.remove(key);
  }

  private String key(String email, EntityUserType userType) {
    return userType.name() + ":" + email.trim().toLowerCase();
  }

  private record OtpData(String code, LocalDateTime expiredAt, int attempts) {}
}
