package udpm.hn.server.core.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

  private final JavaMailSender mailSender;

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
      throw new RuntimeException("Không gửi được email: " + e.getMessage());
    }
  }
}
