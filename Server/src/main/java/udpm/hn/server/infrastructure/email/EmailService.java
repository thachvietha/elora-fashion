package udpm.hn.server.infrastructure.email;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

  private final JavaMailSender mailSender;

  @Value("${spring.mail.username}")
  private String fromEmail;

  public EmailService(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  @Async
  public void sendEmail(String to, String subject, String content) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(fromEmail);
      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(content, true);
      mailSender.send(message);
      log.info("Gửi email thành công tới: {}", to);
    } catch (Exception e) {
      // KHÔNG throw exception trong @Async - chỉ log lỗi
      // Nếu throw, exception bị nuốt bởi thread pool và không có tác dụng gì
      log.error("Gửi email thất bại tới {}: {}", to, e.getMessage());
    }
  }

  /** Expose MimeMessage để các service khác đính kèm inline image (QR, ảnh...) */
  public MimeMessage createMimeMessage() {
    return mailSender.createMimeMessage();
  }

  /** Gửi MimeMessage đã được build sẵn (dùng khi cần addInline / attachment) */
  public void sendMimeMessage(MimeMessage message) {
    try {
      mailSender.send(message);
      log.info("Gửi MimeMessage thành công");
    } catch (Exception e) {
      log.error("Gửi MimeMessage thất bại: {}", e.getMessage());
    }
  }
}
