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

  @Async
  public void sendAccountEmail(NhanVien nhanVien, String rawPassword) {
    if (nhanVien == null || isBlank(nhanVien.getEmail())) return;
    String content =
        """
        <h2>Tài khoản nhân viên Elora Fashion</h2>
        <p>Xin chào %s,</p>
        <p>Tài khoản nhân viên của bạn đã được tạo.</p>
        <p><b>Email:</b> %s</p>
        <p><b>Mật khẩu tạm thời:</b> %s</p>
        <p>Vui lòng đăng nhập và đổi mật khẩu sau khi nhận tài khoản.</p>
        """
            .formatted(value(nhanVien.getHoVaTen(), "Nhân viên"), nhanVien.getEmail(), rawPassword);
    emailService.sendEmail(nhanVien.getEmail(), "Tài khoản nhân viên - Elora Fashion", content);
  }

  @Async
  public void sendPhieuGiamGiaSapBatDauEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(khachHang, phieu, "Phiếu giảm giá sắp bắt đầu", "Phiếu giảm giá của bạn sắp có hiệu lực.");
  }

  @Async
  public void sendPhieuGiamGiaBatDauEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(khachHang, phieu, "Phiếu giảm giá đã sẵn sàng", "Bạn có thể sử dụng phiếu giảm giá này khi mua áo sơ mi.");
  }

  @Async
  public void sendPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendPhieuGiamGiaBatDauEmail(khachHang, phieu);
  }

  @Async
  public void sendHuyPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(khachHang, phieu, "Phiếu giảm giá không còn hiệu lực", "Phiếu giảm giá này đã hết hạn hoặc bị huỷ.");
  }

  @Async
  public void sendCapNhatPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(khachHang, phieu, "Phiếu giảm giá được cập nhật", "Thông tin phiếu giảm giá của bạn vừa được cập nhật.");
  }

  @Async
  public void sendHetLuotPhieuGiamGiaEmail(KhachHang khachHang, PhieuGiamGia phieu) {
    sendVoucherEmail(khachHang, phieu, "Phiếu giảm giá đã hết lượt", "Phiếu giảm giá này đã hết số lượt sử dụng.");
  }

  private void sendVoucherEmail(KhachHang khachHang, PhieuGiamGia phieu, String subject, String message) {
    if (khachHang == null || isBlank(khachHang.getEmail()) || phieu == null) return;
    String content =
        """
        <h2>Elora Fashion</h2>
        <p>Xin chào %s,</p>
        <p>%s</p>
        <p><b>Mã phiếu:</b> %s</p>
        <p><b>Giá trị giảm:</b> %s</p>
        """
            .formatted(
                value(khachHang.getHoVaTen(), "Quý khách"),
                message,
                value(phieu.getMaPhieuGiamGia(), "N/A"),
                phieu.getGiaTriGiam() == null ? "N/A" : phieu.getGiaTriGiam().toString());
    emailService.sendEmail(khachHang.getEmail(), subject + " - Elora Fashion", content);
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private String value(String value, String fallback) {
    return isBlank(value) ? fallback : value;
  }
}
