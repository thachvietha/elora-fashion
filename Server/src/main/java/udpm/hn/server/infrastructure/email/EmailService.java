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

  @Async
  public void sendShippingFeeChangeEmail(
      String to,
      String maHoaDon,
      java.math.BigDecimal oldFee,
      java.math.BigDecimal newFee,
      java.math.BigDecimal totalAmount) {
    if (to == null || to.trim().isEmpty()) {
      return;
    }

    java.text.NumberFormat format =
        java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("vi", "VN"));
    String oldShipStr = format.format(oldFee);
    String newShipStr = format.format(newFee);
    String totalStr = format.format(totalAmount);

    String subject = "Cập nhật phí giao hàng đơn hàng " + maHoaDon;
    String content =
        """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="UTF-8"/>
          <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
          <title>Cập nhật thông tin đơn hàng</title>
        </head>
        <body style="margin:0;padding:0;background:#f4f1ec;font-family:'Segoe UI',Arial,sans-serif;">
          <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                 style="background:#f4f1ec;padding:36px 16px;">
            <tr><td align="center">
              <table width="600" cellpadding="0" cellspacing="0" border="0"
                     style="max-width:600px;width:100%%;background:#ffffff;
                            border-radius:20px;overflow:hidden;
                            box-shadow:0 4px 32px rgba(169,130,72,.13);">
                <!-- HEADER -->
                <tr>
                  <td style="background:linear-gradient(135deg,#1a0f00 0%%,#3a2410 50%%,#A98248 100%%);
                              padding:40px 40px 36px;">
                    <table width="100%%" cellpadding="0" cellspacing="0">
                      <tr>
                        <td>
                          <table cellpadding="0" cellspacing="0">
                            <tr>
                              <td style="background:#ffffff;
                                         border:1.5px solid rgba(255,255,255,.2);
                                         border-radius:10px;
                                         padding:8px 14px;">
                                <table cellpadding="0" cellspacing="0" border="0">
                                  <tr>
                                    <td style="padding-right: 12px;">
                                      <img src="https://res.cloudinary.com/dkeb5f3nm/image/upload/v1786701334/elora_fashion/j6hnhghgf3dpru2tf5eg.png" alt="Logo" style="height: 48px; display: block;" />
                                    </td>
                                    <td>
                                      <span style="font-size:14px;font-weight:700;letter-spacing:.15em;color:rgba(0,0,0,.8);text-transform:uppercase;">ELORA FASHION</span>
                                    </td>
                                  </tr>
                                </table>
                              </td>
                            </tr>
                          </table>
                        </td>
                        <td align="right">
                          <div style="width:10px;height:10px;border-radius:50%%;
                                      background:#A98248;display:inline-block;margin-right:6px;"></div>
                          <div style="width:6px;height:6px;border-radius:50%%;
                                      background:rgba(255,255,255,.4);display:inline-block;"></div>
                        </td>
                      </tr>
                    </table>
                    <div style="margin-top:28px;">
                      <div style="display:inline-block;background:rgba(169,130,72,.25);
                                  border-radius:20px;padding:4px 12px;
                                  font-size:11px;font-weight:600;
                                  letter-spacing:.08em;color:#e8c97a;
                                  text-transform:uppercase;margin-bottom:10px;">
                        Thông báo đơn hàng
                      </div>
                      <h1 style="margin:0;font-size:26px;font-weight:700;
                                 color:#ffffff;line-height:1.3;letter-spacing:-.01em;">
                        Cập nhật phí giao hàng<br/>
                        <span style="color:#e8c97a;">Đơn hàng %s</span>
                      </h1>
                    </div>
                  </td>
                </tr>

                <!-- BODY -->
                <tr>
                  <td style="padding:36px 40px 0;">
                    <p style="margin:0 0 6px;font-size:15px;color:#374151;">
                      Kính chào quý khách,
                    </p>
                    <p style="margin:0 0 28px;font-size:14.5px;color:#4b5563;line-height:1.7;">
                      Địa chỉ giao hàng của quý khách đã được cập nhật thành công. Dưới đây là thông tin chi phí mới nhất cho đơn hàng của bạn.
                    </p>

                    <!-- Info Card -->
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="background:#fdf8f1;border:1.5px solid #e8d9bc;
                                  border-radius:14px;overflow:hidden;margin-bottom:24px;">
                      <tr>
                        <td colspan="2"
                            style="background:linear-gradient(90deg,#A98248 0%%,#c9a86c 100%%);
                                   padding:12px 20px;">
                          <span style="font-size:12px;font-weight:600;
                                       letter-spacing:.07em;color:#fff;text-transform:uppercase;">
                            &#128176;&nbsp; Thông tin chi phí cập nhật
                          </span>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:16px 20px 8px;width:140px;
                                   font-size:13px;color:#6b7280;font-weight:500;">
                          Phí vận chuyển cũ
                        </td>
                        <td style="padding:16px 20px 8px;">
                          <span style="font-size:14px;color:#374151;font-weight:500;text-decoration:line-through;color:#9ca3af;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:8px 20px 8px;font-size:13px;color:#6b7280;font-weight:500;">
                          Phí vận chuyển mới
                        </td>
                        <td style="padding:8px 20px 8px;">
                          <span style="display:inline-block;background:#1e293b;
                                       border-radius:8px;padding:4px 10px;
                                       font-size:13px;font-weight:700;
                                       color:#e8c97a;letter-spacing:.05em;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:8px 20px 16px;font-size:13px;color:#6b7280;font-weight:700;">
                          Tổng thanh toán
                        </td>
                        <td style="padding:8px 20px 16px;">
                          <span style="font-size:16px;font-weight:700;color:#ef4444;">
                            %s
                          </span>
                        </td>
                      </tr>
                    </table>

                    <p style="margin:0 0 32px;font-size:14px;color:#374151;line-height:1.7;">
                      Trân trọng,<br/>
                      <strong style="color:#A98248;">Elora Fashion Team</strong>
                    </p>
                  </td>
                </tr>

                <!-- FOOTER -->
                <tr>
                  <td style="padding:20px 40px 28px;
                             border-top:1px solid #f1f5f9;
                             text-align:center;">
                    <p style="margin:0;font-size:12px;color:#9ca3af;line-height:1.6;">
                      Đây là email được gửi tự động từ hệ thống Elora Fashion.<br/>
                      Vui lòng không trả lời email này.
                    </p>
                  </td>
                </tr>
              </table>
            </td></tr>
          </table>
        </body>
        </html>
        """
            .formatted(maHoaDon, oldShipStr, newShipStr, totalStr);

    sendEmail(to, subject, content);
  }

  @Async
  public void sendOrderStatusChangeEmail(String to, String maHoaDon, String newStatus, String ghiChu) {
    if (to == null || to.trim().isEmpty()) {
      return;
    }

    String subject = "Cập nhật trạng thái đơn hàng " + maHoaDon;
    String ghiChuHtml = "";
    if (ghiChu != null && !ghiChu.trim().isEmpty()) {
      ghiChuHtml = """
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:8px 20px 16px;font-size:13px;color:#6b7280;font-weight:700;">
                          Ghi chú
                        </td>
                        <td style="padding:8px 20px 16px;">
                          <span style="font-size:14px;color:#374151;">
                            %s
                          </span>
                        </td>
                      </tr>
      """.formatted(ghiChu);
    }

    String content =
        """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="UTF-8"/>
          <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
          <title>Cập nhật trạng thái đơn hàng</title>
        </head>
        <body style="margin:0;padding:0;background:#f4f1ec;font-family:'Segoe UI',Arial,sans-serif;">
          <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                 style="background:#f4f1ec;padding:36px 16px;">
            <tr><td align="center">
              <table width="600" cellpadding="0" cellspacing="0" border="0"
                     style="max-width:600px;width:100%%;background:#ffffff;
                            border-radius:20px;overflow:hidden;
                            box-shadow:0 4px 32px rgba(169,130,72,.13);">
                <!-- HEADER -->
                <tr>
                  <td style="background:linear-gradient(135deg,#1a0f00 0%%,#3a2410 50%%,#A98248 100%%);
                              padding:40px 40px 36px;">
                    <table width="100%%" cellpadding="0" cellspacing="0">
                      <tr>
                        <td>
                          <table cellpadding="0" cellspacing="0">
                            <tr>
                              <td>
                                <div style="display:inline-block;background:rgba(169,130,72,.25);
                                            border-radius:20px;padding:4px 12px;font-size:11px;
                                            font-weight:600;letter-spacing:.08em;color:#e8c97a;
                                            text-transform:uppercase;margin-bottom:10px;">
                                  Thông báo đơn hàng
                                </div>
                              </td>
                            </tr>
                            <tr>
                              <td>
                                <h1 style="margin:0;font-size:26px;font-weight:700;color:#ffffff;
                                           line-height:1.3;letter-spacing:-.01em;">
                                  Trạng thái đơn hàng<br/>
                                  <span style="color:#e8c97a;">đã được cập nhật</span>
                                </h1>
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>

                <!-- BODY -->
                <tr>
                  <td style="padding:36px 40px 0;">
                    <p style="margin:0 0 28px;font-size:14.5px;color:#4b5563;line-height:1.7;">
                      Trạng thái đơn hàng của quý khách đã được cập nhật thành công. Dưới đây là thông tin mới nhất.
                    </p>

                    <!-- Info Card -->
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="background:#fdf8f1;border:1.5px solid #e8d9bc;
                                  border-radius:14px;overflow:hidden;margin-bottom:24px;">
                      <tr>
                        <td colspan="2"
                            style="background:linear-gradient(90deg,#A98248 0%%,#c9a86c 100%%);
                                   padding:12px 20px;">
                          <span style="font-size:12px;font-weight:600;
                                       letter-spacing:.07em;color:#fff;text-transform:uppercase;">
                            &#128230;&nbsp; Trạng thái đơn hàng
                          </span>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:16px 20px 8px;width:140px;
                                   font-size:13px;color:#6b7280;font-weight:500;">
                          Mã đơn hàng
                        </td>
                        <td style="padding:16px 20px 8px;">
                          <span style="font-size:14px;color:#374151;font-weight:700;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding:8px 20px 8px;font-size:13px;color:#6b7280;font-weight:500;">
                          Trạng thái mới
                        </td>
                        <td style="padding:8px 20px 8px;">
                          <span style="display:inline-block;background:#1e293b;
                                       border-radius:8px;padding:4px 10px;
                                       font-size:13px;font-weight:700;
                                       color:#e8c97a;letter-spacing:.05em;">
                            %s
                          </span>
                        </td>
                      </tr>
                      %s
                    </table>

                    <p style="margin:0 0 32px;font-size:14px;color:#374151;line-height:1.7;">
                      Trân trọng,<br/>
                      <strong style="color:#A98248;">Elora Fashion Team</strong>
                    </p>
                  </td>
                </tr>

                <!-- FOOTER -->
                <tr>
                  <td style="padding:20px 40px 28px;
                             border-top:1px solid #f1f5f9;
                             text-align:center;">
                    <p style="margin:0;font-size:12px;color:#9ca3af;line-height:1.6;">
                      Đây là email được gửi tự động từ hệ thống Elora Fashion.<br/>
                      Vui lòng không trả lời email này.
                    </p>
                  </td>
                </tr>
              </table>
            </td></tr>
          </table>
        </body>
        </html>
        """
            .formatted(maHoaDon, newStatus, ghiChuHtml);

    sendEmail(to, subject, content);
  }
}
