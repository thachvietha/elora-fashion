package udpm.hn.server.infrastructure.email;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.PhieuGiamGia;

@Service
@RequiredArgsConstructor
public class AccountEmailService {
  private final EmailService emailService;

  //  @Async
  //  public void sendAccountEmail(NhanVien nhanVien, String rawPassword) {
  //    if (nhanVien == null || isBlank(nhanVien.getEmail())) return;
  //
  //    String hoTen = value(nhanVien.getHoVaTen(), "Nhân viên");
  //    String email = nhanVien.getEmail();
  //
  //    String content = buildAccountEmailHtml(hoTen, email, rawPassword);
  //
  //    emailService.sendEmail(email, "Tài khoản nhân viên - Elora Fashion", content);
  //  }
  //
  //  /** Template email đơn giản, không có trường Tài khoản */
  //  private String buildAccountEmailHtml(String hoTen, String email, String rawPassword) {
  //    return """
  //        <!DOCTYPE html>
  //        <html lang="vi">
  //        <head>
  //          <meta charset="UTF-8"/>
  //          <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
  //          <title>Tài khoản nhân viên – Elora Fashion</title>
  //        </head>
  //        <body style="margin:0;padding:0;background:#f4f1ec;font-family:'Segoe
  // UI',Arial,sans-serif;">
  //
  //          <table width="100%%" cellpadding="0" cellspacing="0" border="0"
  // style="background:#f4f1ec;padding:36px 16px;">
  //            <tr><td align="center">
  //              <table width="600" cellpadding="0" cellspacing="0" border="0"
  //
  // style="max-width:600px;width:100%%;background:#ffffff;border-radius:20px;overflow:hidden;box-shadow:0 4px 32px rgba(169,130,72,.13);">
  //
  //                <!-- HEADER -->
  //                <tr>
  //                  <td style="background:linear-gradient(135deg,#1a0f00 0%%,#3a2410 50%%,#A98248
  // 100%%);padding:40px 40px 36px;">
  //                    <div style="margin-top:28px;">
  //                      <div
  // style="display:inline-block;background:rgba(169,130,72,.25);border-radius:20px;padding:4px
  // 12px;font-size:11px;font-weight:600;letter-spacing:.08em;color:#e8c97a;text-transform:uppercase;margin-bottom:10px;">
  //                        Thông báo hệ thống
  //                      </div>
  //                      <h1
  // style="margin:0;font-size:26px;font-weight:700;color:#ffffff;line-height:1.3;letter-spacing:-.01em;">
  //                        Tài khoản nhân viên<br/>
  //                        <span style="color:#e8c97a;">đã được tạo</span>
  //                      </h1>
  //                      <p style="margin:10px 0
  // 0;font-size:13.5px;color:rgba(255,255,255,.65);line-height:1.6;">
  //                        Chào mừng bạn đến với hệ thống quản lý của Elora Fashion
  //                      </p>
  //                    </div>
  //                  </td>
  //                </tr>
  //
  //                <!-- BODY -->
  //                <tr>
  //                  <td style="padding:36px 40px 0;">
  //                    <p style="margin:0 0 6px;font-size:15px;color:#374151;">
  //                      Xin chào <strong style="color:#1e293b;">%s</strong>,
  //                    </p>
  //                    <p style="margin:0 0 28px;font-size:14.5px;color:#4b5563;line-height:1.7;">
  //                      Tài khoản nhân viên của bạn đã được tạo thành công trên hệ thống
  //                      <strong style="color:#A98248;">Elora Fashion</strong>.
  //                    </p>
  //
  //                    <!-- Info Card -->
  //                    <table width="100%%" cellpadding="0" cellspacing="0"
  //                           style="background:#fdf8f1;border:1.5px solid
  // #e8d9bc;border-radius:14px;overflow:hidden;margin-bottom:24px;">
  //                      <tr>
  //                        <td colspan="2" style="background:linear-gradient(90deg,#A98248
  // 0%%,#c9a86c 100%%);padding:12px 20px;">
  //                          <span
  // style="font-size:12px;font-weight:600;letter-spacing:.07em;color:#fff;text-transform:uppercase;">
  //                            &#128274;&nbsp; Thông tin đăng nhập
  //                          </span>
  //                        </td>
  //                      </tr>
  //                      <tr>
  //                        <td style="padding:16px 20px
  // 8px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
  //                          Email
  //                        </td>
  //                        <td style="padding:16px 20px 8px;font-size:14px;color:#374151;">%s</td>
  //                      </tr>
  //                      <tr>
  //                        <td colspan="2" style="padding:0 20px;">
  //                          <div style="height:1px;background:#ede0c4;"></div>
  //                        </td>
  //                      </tr>
  //                      <tr>
  //                        <td style="padding:8px 20px
  // 16px;font-size:13px;color:#6b7280;font-weight:500;">
  //                          Mật khẩu
  //                        </td>
  //                        <td style="padding:8px 20px 16px;">
  //                          <span
  // style="display:inline-block;background:#1e293b;border-radius:8px;padding:6px
  // 14px;font-size:14px;font-weight:700;color:#e8c97a;letter-spacing:.05em;font-family:monospace;">
  //                            %s
  //                          </span>
  //                        </td>
  //                      </tr>
  //                    </table>
  //
  //                    <!-- Security notice -->
  //                    <table width="100%%" cellpadding="0" cellspacing="0"
  //                           style="background:#fffbeb;border:1.5px solid
  // #fcd34d;border-radius:12px;margin-bottom:28px;">
  //                      <tr>
  //                        <td style="padding:14px 16px 14px 8px;">
  //                          <p style="margin:0;font-size:13.5px;color:#92400e;line-height:1.6;">
  //                            <strong>Lưu ý bảo mật:</strong> Sau khi đăng nhập lần đầu, bạn nên
  // đổi mật khẩu ngay để bảo vệ tài khoản.
  //                          </p>
  //                        </td>
  //                      </tr>
  //                    </table>
  //
  //                    <p style="margin:0 0 32px;font-size:14px;color:#374151;line-height:1.7;">
  //                      Trân trọng,<br/>
  //                      <strong style="color:#A98248;">Elora Fashion Team</strong>
  //                    </p>
  //                  </td>
  //                </tr>
  //
  //                <!-- FOOTER -->
  //                <tr>
  //                  <td style="padding:20px 40px 28px;border-top:1px solid
  // #f1f5f9;text-align:center;">
  //                    <p style="margin:0;font-size:12px;color:#9ca3af;line-height:1.6;">
  //                      Đây là email được gửi tự động từ hệ thống Elora Fashion.<br/>
  //                      Vui lòng không trả lời email này.
  //                    </p>
  //                  </td>
  //                </tr>
  //              </table>
  //            </td></tr>
  //          </table>
  //        </body>
  //        </html>
  //        """.formatted(hoTen, email, rawPassword);
  //  }
  @Async
  public void sendAccountEmail(NhanVien nhanVien, String rawPassword) {
    if (nhanVien == null || isBlank(nhanVien.getEmail())) return;

    String hoTen = value(nhanVien.getHoVaTen(), "Nhân viên");
    String email = nhanVien.getEmail();

    String content = buildAccountEmailHtml(hoTen, email, rawPassword);

    emailService.sendEmail(email, "Tài khoản nhân viên - Elora Fashion", content);
  }

  /** Trả về chuỗi HTML hoàn chỉnh cho mail tạo tài khoản */
  /** Trả về chuỗi HTML hoàn chỉnh cho mail tạo tài khoản */
  private String buildAccountEmailHtml(String hoTen, String email, String rawPassword) {
    return """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="UTF-8"/>
          <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
          <title>Tài khoản nhân viên – Elora Fashion</title>
        </head>
        <body style="margin:0;padding:0;background:#f4f1ec;font-family:'Segoe UI',Arial,sans-serif;">

          <!-- Wrapper -->
          <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                 style="background:#f4f1ec;padding:36px 16px;">
            <tr><td align="center">
              <table width="600" cellpadding="0" cellspacing="0" border="0"
                     style="max-width:600px;width:100%%;background:#ffffff;
                            border-radius:20px;overflow:hidden;
                            box-shadow:0 4px 32px rgba(169,130,72,.13);">

                <!-- ══ HEADER ══ -->
                <tr>
                  <td style="background:linear-gradient(135deg,#1a0f00 0%%,#3a2410 50%%,#A98248 100%%);
                              padding:40px 40px 36px;">
                    <!-- Logo row -->
                    <table width="100%%" cellpadding="0" cellspacing="0">
                      <tr>
                        <td>
                          <!-- Logo mark -->
                          <table cellpadding="0" cellspacing="0">
                            <tr>
                              <td style="background:rgba(255,255,255,.12);
                                         border:1.5px solid rgba(255,255,255,.2);
                                         border-radius:10px;
                                         padding:8px 14px;
                                         font-size:11px;font-weight:700;
                                         letter-spacing:.15em;
                                         color:rgba(255,255,255,.9);
                                         text-transform:uppercase;">
                                ELORA FASHION
                              </td>
                            </tr>
                          </table>
                        </td>
                        <td align="right">
                          <!-- Decorative circle -->
                          <div style="width:10px;height:10px;border-radius:50%%;
                                      background:#A98248;display:inline-block;margin-right:6px;"></div>
                          <div style="width:6px;height:6px;border-radius:50%%;
                                      background:rgba(255,255,255,.4);display:inline-block;"></div>
                        </td>
                      </tr>
                    </table>

                    <!-- Title block -->
                    <div style="margin-top:28px;">
                      <div style="display:inline-block;background:rgba(169,130,72,.25);
                                  border-radius:20px;padding:4px 12px;
                                  font-size:11px;font-weight:600;
                                  letter-spacing:.08em;color:#e8c97a;
                                  text-transform:uppercase;margin-bottom:10px;">
                        Thông báo hệ thống
                      </div>
                      <h1 style="margin:0;font-size:26px;font-weight:700;
                                 color:#ffffff;line-height:1.3;letter-spacing:-.01em;">
                        Tài khoản nhân viên<br/>
                        <span style="color:#e8c97a;">đã được tạo</span>
                      </h1>
                      <p style="margin:10px 0 0;font-size:13.5px;
                                color:rgba(255,255,255,.65);line-height:1.6;">
                        Chào mừng bạn đến với hệ thống quản lý của Elora Fashion
                      </p>
                    </div>
                  </td>
                </tr>

                <!-- ══ BODY ══ -->
                <tr>
                  <td style="padding:36px 40px 0;">

                    <!-- Greeting -->
                    <p style="margin:0 0 6px;font-size:15px;color:#374151;">
                      Xin chào <strong style="color:#1e293b;">%s</strong>,
                    </p>
                    <p style="margin:0 0 28px;font-size:14.5px;color:#4b5563;line-height:1.7;">
                      Tài khoản nhân viên của bạn đã được tạo thành công trên hệ thống
                      <strong style="color:#A98248;">Elora Fashion</strong>.
                      Bạn có thể sử dụng thông tin dưới đây để đăng nhập.
                    </p>

                    <!-- Info Card -->
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="background:#fdf8f1;border:1.5px solid #e8d9bc;
                                  border-radius:14px;overflow:hidden;margin-bottom:24px;">
                      <!-- Card header -->
                      <tr>
                        <td colspan="2"
                            style="background:linear-gradient(90deg,#A98248 0%%,#c9a86c 100%%);
                                   padding:12px 20px;">
                          <span style="font-size:12px;font-weight:600;
                                       letter-spacing:.07em;color:#fff;text-transform:uppercase;">
                            &#128274;&nbsp; Thông tin đăng nhập
                          </span>
                        </td>
                      </tr>
                      <!-- Row: Email -->
                      <tr>
                        <td style="padding:16px 20px 8px;width:120px;
                                   font-size:13px;color:#6b7280;font-weight:500;">
                          Email
                        </td>
                        <td style="padding:16px 20px 8px;">
                          <span style="display:inline-block;background:#fff;
                                       border:1.5px solid #e8d9bc;border-radius:8px;
                                       padding:6px 14px;font-size:14px;
                                       font-weight:600;color:#1e293b;
                                       letter-spacing:.03em;font-family:monospace;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>
                      <!-- Row: Mật khẩu -->
                      <tr>
                        <td style="padding:8px 20px 16px;font-size:13px;color:#6b7280;font-weight:500;">
                          Mật khẩu
                        </td>
                        <td style="padding:8px 20px 16px;">
                          <span style="display:inline-block;background:#1e293b;
                                       border-radius:8px;padding:6px 14px;
                                       font-size:14px;font-weight:700;
                                       color:#e8c97a;letter-spacing:.05em;font-family:monospace;">
                            %s
                          </span>
                        </td>
                      </tr>
                    </table>

                    <!-- Security notice -->
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="background:#fffbeb;border:1.5px solid #fcd34d;
                                  border-radius:12px;margin-bottom:28px;">
                      <tr>
                        <td style="padding:4px 0 0 16px;vertical-align:top;
                                   font-size:18px;line-height:1;">&#9888;&#65039;</td>
                        <td style="padding:14px 16px 14px 8px;">
                          <p style="margin:0;font-size:13.5px;color:#92400e;line-height:1.6;">
                            <strong>Lưu ý bảo mật:</strong>
                            Sau khi đăng nhập lần đầu, bạn nên đổi mật khẩu ngay
                            để bảo vệ tài khoản.
                          </p>
                        </td>
                      </tr>
                    </table>

                    <!-- Closing text -->
                    <p style="margin:0 0 8px;font-size:13.5px;color:#6b7280;line-height:1.7;">
                      Nếu bạn không phải người nhận email này, vui lòng liên hệ quản trị viên
                      hệ thống để được hỗ trợ.
                    </p>
                    <p style="margin:0 0 32px;font-size:14px;color:#374151;line-height:1.7;">
                      Trân trọng,<br/>
                      <strong style="color:#A98248;">Elora Fashion Team</strong>
                    </p>

                  </td>
                </tr>

                <!-- ══ FOOTER ══ -->
                <tr>
                  <td style="padding:20px 40px 28px;
                             border-top:1px solid #f1f5f9;
                             text-align:center;">
                    <p style="margin:0;font-size:12px;color:#9ca3af;line-height:1.6;">
                      Đây là email được gửi tự động từ hệ thống Elora Fashion.<br/>
                      Vui lòng không trả lời email này.
                    </p>
                  </td>
                </table>

              </table>
            </td></tr>
          </table>

        </body>
        </html>
        """
        .formatted(hoTen, email, rawPassword);
  }

  @Async
  public void sendPhieuGiamGiaSapBatDauEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(
        khachHang, phieu, "Phiếu giảm giá sắp bắt đầu", "Phiếu giảm giá của bạn sắp có hiệu lực.");
  }

  @Async
  public void sendPhieuGiamGiaBatDauEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(
        khachHang,
        phieu,
        "Phiếu giảm giá đã sẵn sàng",
        "Bạn có thể sử dụng phiếu giảm giá này khi mua áo sơ mi.");
  }

  @Async
  public void sendPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendPhieuGiamGiaBatDauEmail(khachHang, phieu);
  }

  @Async
  public void sendHuyPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendHuyVoucherEmail(
        khachHang,
        phieu,
        "Phiếu giảm giá không còn hiệu lực",
        "Phiếu giảm giá này đã hết hạn hoặc bị huỷ.");
  }

  @Async
  public void sendCapNhatPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(
        khachHang,
        phieu,
        "Phiếu giảm giá được cập nhật",
        "Thông tin phiếu giảm giá của bạn vừa được cập nhật.");
  }

  @Async
  public void sendHetLuotPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(
        khachHang,
        phieu,
        "Phiếu giảm giá đã hết lượt",
        "Phiếu giảm giá này đã hết số lượt sử dụng.");
  }

  private void sendVoucherEmail(
      KhachHang khachHang, PhieuGiamGia phieu, String subject, String message) {
    if (khachHang == null || isBlank(khachHang.getEmail()) || phieu == null) return;

    String loai =
        phieu.getLoaiGiamGia() != null && phieu.getLoaiGiamGia().name().equals("PHAN_TRAM")
            ? "%"
            : " VNĐ";
    String giaTriGiamText =
        phieu.getGiaTriGiam() != null
            ? String.format("%,.0f%s", phieu.getGiaTriGiam(), loai)
            : "N/A";

    java.time.format.DateTimeFormatter formatter =
        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    String startDate =
        phieu.getThoiGianBatDau() != null ? phieu.getThoiGianBatDau().format(formatter) : "N/A";
    String endDate =
        phieu.getThoiGianKetThuc() != null ? phieu.getThoiGianKetThuc().format(formatter) : "N/A";
    String thoiGianApDung = startDate + " đến " + endDate;

    String content =
        buildVoucherEmailHtml(
            value(khachHang.getHoVaTen(), "Quý khách"),
            message,
            value(phieu.getMaPhieuGiamGia(), "N/A"),
            giaTriGiamText,
            value(phieu.getTenPhieuGiamGia(), "Ưu đãi đặc biệt"),
            thoiGianApDung);
    emailService.sendEmail(khachHang.getEmail(), subject + " - Elora Fashion", content);
  }

  private String buildVoucherEmailHtml(
      String hoTen,
      String message,
      String maPhieu,
      String giaTriGiamText,
      String tenPhieu,
      String thoiGianApDung) {
    return """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="UTF-8"/>
          <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
          <title>Phiếu giảm giá – Elora Fashion</title>
        </head>
        <body style="margin:0;padding:0;background:#f4f1ec;font-family:'Segoe UI',Arial,sans-serif;">

          <!-- Wrapper -->
          <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                 style="background:#f4f1ec;padding:36px 16px;">
            <tr><td align="center">
              <table width="600" cellpadding="0" cellspacing="0" border="0"
                     style="max-width:600px;width:100%%;background:#ffffff;
                            border-radius:20px;overflow:hidden;
                            box-shadow:0 4px 32px rgba(169,130,72,.13);">

                <!-- ══ HEADER ══ -->
                <tr>
                  <td style="background:linear-gradient(135deg,#1a0f00 0%%,#3a2410 50%%,#A98248 100%%);
                              padding:40px 40px 36px;">
                    <!-- Logo row -->
                    <table width="100%%" cellpadding="0" cellspacing="0">
                      <tr>
                        <td>
                          <!-- Logo mark -->
                          <table cellpadding="0" cellspacing="0">
                            <tr>
                              <td style="background:rgba(255,255,255,.12);
                                         border:1.5px solid rgba(255,255,255,.2);
                                         border-radius:10px;
                                         padding:8px 14px;
                                         font-size:11px;font-weight:700;
                                         letter-spacing:.15em;
                                         color:rgba(255,255,255,.9);
                                         text-transform:uppercase;">
                                ELORA FASHION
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

                    <!-- Title block -->
                    <div style="margin-top:28px;">
                      <div style="display:inline-block;background:rgba(169,130,72,.25);
                                  border-radius:20px;padding:4px 12px;
                                  font-size:11px;font-weight:600;
                                  letter-spacing:.08em;color:#e8c97a;
                                  text-transform:uppercase;margin-bottom:10px;">
                        Thông báo hệ thống
                      </div>
                      <h1 style="margin:0;font-size:26px;font-weight:700;
                                 color:#ffffff;line-height:1.3;letter-spacing:-.01em;">
                        Phiếu giảm giá<br/>
                        <span style="color:#e8c97a;">dành cho bạn</span>
                      </h1>
                    </div>
                  </td>
                </tr>

                <!-- ══ BODY ══ -->
                <tr>
                  <td style="padding:36px 40px 0;">

                    <!-- Greeting -->
                    <p style="margin:0 0 6px;font-size:15px;color:#374151;">
                      Xin chào <strong style="color:#1e293b;">%s</strong>,
                    </p>
                    <p style="margin:0 0 28px;font-size:14.5px;color:#4b5563;line-height:1.7;">
                      %s
                    </p>

                    <!-- Info Card -->
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="background:#fdf8f1;border:1.5px solid #e8d9bc;
                                  border-radius:14px;overflow:hidden;margin-bottom:24px;">
                      <!-- Card header -->
                      <tr>
                        <td colspan="2"
                            style="background:linear-gradient(90deg,#A98248 0%%,#c9a86c 100%%);
                                   padding:12px 20px;">
                          <span style="font-size:12px;font-weight:600;
                                       letter-spacing:.07em;color:#fff;text-transform:uppercase;">
                            &#127873;&nbsp; Thông tin khuyến mãi
                          </span>
                        </td>
                      </tr>

                      <!-- Row: Tên Phiếu -->
                      <tr>
                        <td style="padding:16px 20px 8px;width:120px;
                                   font-size:13px;color:#6b7280;font-weight:500;">
                          Chương trình
                        </td>
                        <td style="padding:16px 20px 8px;">
                          <span style="font-size:14px;font-weight:600;color:#1e293b;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>

                      <!-- Row: Mã Phiếu -->
                      <tr>
                        <td style="padding:8px 20px 8px;width:120px;
                                   font-size:13px;color:#6b7280;font-weight:500;">
                          Mã phiếu
                        </td>
                        <td style="padding:8px 20px 8px;">
                          <span style="display:inline-block;background:#fff;
                                       border:1.5px solid #e8d9bc;border-radius:8px;
                                       padding:6px 14px;font-size:14px;
                                       font-weight:600;color:#dc2626;
                                       letter-spacing:.03em;font-family:monospace;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>

                      <!-- Row: Giá trị giảm -->
                      <tr>
                        <td style="padding:8px 20px 8px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
                          Mức giảm
                        </td>
                        <td style="padding:8px 20px 8px;">
                          <span style="font-size:15px;font-weight:700;color:#059669;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#ede0c4;"></div>
                        </td>
                      </tr>

                      <!-- Row: Thời gian áp dụng -->
                      <tr>
                        <td style="padding:8px 20px 16px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
                          Hạn sử dụng
                        </td>
                        <td style="padding:8px 20px 16px;">
                          <span style="font-size:14px;font-weight:600;color:#1e293b;">
                            %s
                          </span>
                        </td>
                      </tr>
                    </table>

                    <!-- Closing text -->
                    <p style="margin:0 0 32px;font-size:14px;color:#374151;line-height:1.7;">
                      Nhanh tay mua sắm tại Elora Fashion để không bỏ lỡ ưu đãi này nhé!<br/><br/>
                      Trân trọng,<br/>
                      <strong style="color:#A98248;">Elora Fashion Team</strong>
                    </p>

                  </td>
                </tr>

                <!-- ══ FOOTER ══ -->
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
        .formatted(hoTen, message, tenPhieu, maPhieu, giaTriGiamText, thoiGianApDung);
  }

  private void sendHuyVoucherEmail(
      KhachHang khachHang, PhieuGiamGia phieu, String subject, String message) {
    if (khachHang == null || isBlank(khachHang.getEmail()) || phieu == null) return;

    String loai =
        phieu.getLoaiGiamGia() != null && phieu.getLoaiGiamGia().name().equals("PHAN_TRAM")
            ? "%"
            : " VNĐ";
    String giaTriGiamText =
        phieu.getGiaTriGiam() != null
            ? String.format("%,.0f%s", phieu.getGiaTriGiam(), loai)
            : "N/A";

    java.time.format.DateTimeFormatter formatter =
        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    String startDate =
        phieu.getThoiGianBatDau() != null ? phieu.getThoiGianBatDau().format(formatter) : "N/A";
    String endDate =
        phieu.getThoiGianKetThuc() != null ? phieu.getThoiGianKetThuc().format(formatter) : "N/A";
    String thoiGianApDung = startDate + " đến " + endDate;

    String content =
        buildHuyVoucherEmailHtml(
            value(khachHang.getHoVaTen(), "Quý khách"),
            message,
            value(phieu.getMaPhieuGiamGia(), "N/A"),
            giaTriGiamText,
            value(phieu.getTenPhieuGiamGia(), "Ưu đãi đặc biệt"),
            thoiGianApDung);
    emailService.sendEmail(khachHang.getEmail(), subject + " - Elora Fashion", content);
  }

  private String buildHuyVoucherEmailHtml(
      String hoTen,
      String message,
      String maPhieu,
      String giaTriGiamText,
      String tenPhieu,
      String thoiGianApDung) {
    return """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="UTF-8"/>
          <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
          <title>Huỷ Phiếu giảm giá – Elora Fashion</title>
        </head>
        <body style="margin:0;padding:0;background:#f4f1ec;font-family:'Segoe UI',Arial,sans-serif;">

          <!-- Wrapper -->
          <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                 style="background:#f4f1ec;padding:36px 16px;">
            <tr><td align="center">
              <table width="600" cellpadding="0" cellspacing="0" border="0"
                     style="max-width:600px;width:100%%;background:#ffffff;
                            border-radius:20px;overflow:hidden;
                            box-shadow:0 4px 32px rgba(169,130,72,.13);">

                <!-- ══ HEADER ══ -->
                <tr>
                  <td style="background:linear-gradient(135deg,#374151 0%%,#1f2937 50%%,#ef4444 100%%);
                              padding:40px 40px 36px;">
                    <!-- Logo row -->
                    <table width="100%%" cellpadding="0" cellspacing="0">
                      <tr>
                        <td>
                          <!-- Logo mark -->
                          <table cellpadding="0" cellspacing="0">
                            <tr>
                              <td style="background:rgba(255,255,255,.12);
                                         border:1.5px solid rgba(255,255,255,.2);
                                         border-radius:10px;
                                         padding:8px 14px;
                                         font-size:11px;font-weight:700;
                                         letter-spacing:.15em;
                                         color:rgba(255,255,255,.9);
                                         text-transform:uppercase;">
                                ELORA FASHION
                              </td>
                            </tr>
                          </table>
                        </td>
                        <td align="right">
                          <div style="width:10px;height:10px;border-radius:50%%;
                                      background:#ef4444;display:inline-block;margin-right:6px;"></div>
                          <div style="width:6px;height:6px;border-radius:50%%;
                                      background:rgba(255,255,255,.4);display:inline-block;"></div>
                        </td>
                      </tr>
                    </table>

                    <!-- Title block -->
                    <div style="margin-top:28px;">
                      <div style="display:inline-block;background:rgba(239,68,68,.25);
                                  border-radius:20px;padding:4px 12px;
                                  font-size:11px;font-weight:600;
                                  letter-spacing:.08em;color:#fca5a5;
                                  text-transform:uppercase;margin-bottom:10px;">
                        Thông báo hệ thống
                      </div>
                      <h1 style="margin:0;font-size:26px;font-weight:700;
                                 color:#ffffff;line-height:1.3;letter-spacing:-.01em;">
                        Phiếu giảm giá<br/>
                        <span style="color:#fca5a5;">không còn hiệu lực</span>
                      </h1>
                    </div>
                  </td>
                </tr>

                <!-- ══ BODY ══ -->
                <tr>
                  <td style="padding:36px 40px 0;">

                    <!-- Greeting -->
                    <p style="margin:0 0 6px;font-size:15px;color:#374151;">
                      Xin chào <strong style="color:#1e293b;">%s</strong>,
                    </p>
                    <p style="margin:0 0 28px;font-size:14.5px;color:#4b5563;line-height:1.7;">
                      %s
                    </p>

                    <!-- Info Card -->
                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="background:#fef2f2;border:1.5px solid #fecaca;
                                  border-radius:14px;overflow:hidden;margin-bottom:24px;">
                      <!-- Card header -->
                      <tr>
                        <td colspan="2"
                            style="background:linear-gradient(90deg,#ef4444 0%%,#f87171 100%%);
                                   padding:12px 20px;">
                          <span style="font-size:12px;font-weight:600;
                                       letter-spacing:.07em;color:#fff;text-transform:uppercase;">
                            &#10060;&nbsp; Thông tin phiếu
                          </span>
                        </td>
                      </tr>

                      <!-- Row: Tên Phiếu -->
                      <tr>
                        <td style="padding:16px 20px 8px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
                          Chương trình
                        </td>
                        <td style="padding:16px 20px 8px;">
                          <span style="font-size:14px;font-weight:600;color:#1e293b;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#fecaca;"></div>
                        </td>
                      </tr>

                      <!-- Row: Mã Phiếu -->
                      <tr>
                        <td style="padding:8px 20px 8px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
                          Mã phiếu
                        </td>
                        <td style="padding:8px 20px 8px;">
                          <span style="display:inline-block;background:#fff;
                                       border:1.5px solid #fecaca;border-radius:8px;
                                       padding:6px 14px;font-size:14px;
                                       font-weight:600;color:#6b7280;
                                       letter-spacing:.03em;font-family:monospace;text-decoration:line-through;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#fecaca;"></div>
                        </td>
                      </tr>

                      <!-- Row: Giá trị giảm -->
                      <tr>
                        <td style="padding:8px 20px 8px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
                          Mức giảm
                        </td>
                        <td style="padding:8px 20px 8px;">
                          <span style="font-size:15px;font-weight:700;color:#6b7280;">
                            %s
                          </span>
                        </td>
                      </tr>
                      <!-- Divider -->
                      <tr>
                        <td colspan="2" style="padding:0 20px;">
                          <div style="height:1px;background:#fecaca;"></div>
                        </td>
                      </tr>

                      <!-- Row: Thời gian áp dụng -->
                      <tr>
                        <td style="padding:8px 20px 16px;width:120px;font-size:13px;color:#6b7280;font-weight:500;">
                          Hạn sử dụng
                        </td>
                        <td style="padding:8px 20px 16px;">
                          <span style="font-size:14px;font-weight:600;color:#1e293b;">
                            %s
                          </span>
                        </td>
                      </tr>
                    </table>

                    <!-- Closing text -->
                    <p style="margin:0 0 32px;font-size:14px;color:#374151;line-height:1.7;">
                      Rất tiếc vì sự bất tiện này. Quý khách vui lòng theo dõi các chương trình khuyến mãi khác của Elora Fashion nhé!<br/><br/>
                      Trân trọng,<br/>
                      <strong style="color:#A98248;">Elora Fashion Team</strong>
                    </p>

                  </td>
                </tr>

                <!-- ══ FOOTER ══ -->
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
        .formatted(hoTen, message, tenPhieu, maPhieu, giaTriGiamText, thoiGianApDung);
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private String value(String value, String fallback) {
    return isBlank(value) ? fallback : value;
  }
}
