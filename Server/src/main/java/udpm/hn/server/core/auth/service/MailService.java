package udpm.hn.server.core.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

  private final JavaMailSender mailSender;

  @Async
  public void sendOtp(String toEmail, String otp) {
    try {
      SimpleMailMessage message = new SimpleMailMessage();
      message.setTo(toEmail);
      message.setSubject("Mã xác thực OTP");
      message.setText(
          "Xin chào,\n\n"
              + "Mã OTP của bạn là: "
              + otp
              + "\n"
              + "Mã có hiệu lực trong 5 phút.\n\n"
              + "Trân trọng.");

      mailSender.send(message);

    } catch (Exception e) {
      // Không giữ request HTTP phải chờ SMTP; lỗi gửi mail vẫn được ghi lại để theo dõi.
      log.error("Không gửi được email OTP đến {}", toEmail, e);
    }
  }
}
