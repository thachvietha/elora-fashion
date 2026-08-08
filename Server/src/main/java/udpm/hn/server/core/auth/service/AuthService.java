package udpm.hn.server.core.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.nhanvien.repository.ADNhanVienExtendRepository;
import udpm.hn.server.core.auth.dto.AuthResponse;
import udpm.hn.server.core.auth.dto.LoginRequest;
import udpm.hn.server.core.auth.dto.RegisterRequest;
import udpm.hn.server.core.auth.dto.ResetPasswordRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.entity.VaiTro;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.AuthProvider;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityUserType;
import udpm.hn.server.repository.VaiTroRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final ADNhanVienExtendRepository repository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final VaiTroRepository vaiTroRepository;
  private final AuthRefreshTokenService authRefreshTokenService;
  private final PasswordResetOtpService passwordResetOtpService;
  private final MailService mailService;

  public AuthResponse register(RegisterRequest request) {

    if (repository.existsByEmail(request.getEmail())) {
      throw AppException.badRequest("Email đã tồn tại");
    }

    VaiTro role = vaiTroRepository.findByTenVaiTro("ADMIN").orElseThrow();

    NhanVien nv = new NhanVien();
    nv.setEmail(request.getEmail());
    nv.setHoVaTen(request.getHoVaTen());
    nv.setMatKhau(passwordEncoder.encode(request.getPassword()));
    nv.setProvider(AuthProvider.local);

    nv.setVaiTro(role);

    repository.save(nv);

    String token = jwtService.generateToken(nv);
    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(nv.getId(), EntityUserType.NHAN_VIEN)
            .getRefreshToken();

    return new AuthResponse(
        token,
        nv.getEmail(),
        role.getTenVaiTro(),
        refreshToken,
        nv.getFirstLogin() != null ? nv.getFirstLogin() : true);
  }

  public AuthResponse login(LoginRequest request) {
    NhanVien nv =
        repository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> AppException.notFound("Email không tồn tại"));

    ensureAccountIsActive(nv);

    if (!passwordEncoder.matches(request.getPassword(), nv.getMatKhau())) {
      throw AppException.badRequest("Sai mật khẩu");
    }

    String token = jwtService.generateToken(nv);
    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(nv.getId(), EntityUserType.NHAN_VIEN)
            .getRefreshToken();

    return new AuthResponse(
        token,
        nv.getEmail(),
        nv.getVaiTro().getMaVaiTro(),
        refreshToken,
        nv.getFirstLogin() != null ? nv.getFirstLogin() : true);
  }

  public AuthResponse refreshToken(String refreshToken) {
    RefreshToken token =
        authRefreshTokenService
            .findByToken(refreshToken)
            .orElseThrow(() -> AppException.badRequest("Refresh token không hợp lệ"));

    authRefreshTokenService.verifyExpiration(token);

    NhanVien nv =
        repository
            .findById(token.getUserId())
            .orElseThrow(() -> AppException.notFound("Người dùng không tồn tại"));

    ensureAccountIsActive(nv);

    String newToken = jwtService.generateToken(nv);

    return new AuthResponse(
        newToken,
        nv.getEmail(),
        nv.getVaiTro().getMaVaiTro(),
        refreshToken,
        nv.getFirstLogin() != null ? nv.getFirstLogin() : true);
  }

  private void ensureAccountIsActive(NhanVien nhanVien) {
    if (nhanVien.getTrangThai() != EntityStatus.ACTIVE) {
      authRefreshTokenService.deleteByUserId(nhanVien.getId());
      throw AppException.forbidden("Tài khoản đã ngừng hoạt động");
    }
  }

  public ResponseObject<String> forgotPassword(String email) {
    if (email == null || email.isBlank()) {
      throw AppException.badRequest("Vui lòng nhập email");
    }

    NhanVien nhanVien =
        repository
            .findByEmail(email.trim())
            .orElseThrow(() -> AppException.notFound("Email không tồn tại"));
    String otp = passwordResetOtpService.createOtp(nhanVien.getEmail(), EntityUserType.NHAN_VIEN);
    mailService.sendOtp(nhanVien.getEmail(), otp);
    return ResponseObject.successForward(null, "Đã gửi mã OTP về email");
  }

  public ResponseObject<String> resetPassword(ResetPasswordRequest request) {
    validateResetPasswordRequest(request);
    NhanVien nhanVien =
        repository
            .findByEmail(request.getEmail().trim())
            .orElseThrow(() -> AppException.notFound("Email không tồn tại"));

    passwordResetOtpService.verifyAndConsume(
        nhanVien.getEmail(), EntityUserType.NHAN_VIEN, request.getOtp());
    nhanVien.setMatKhau(passwordEncoder.encode(request.getNewPassword()));
    nhanVien.setFirstLogin(false);
    repository.save(nhanVien);
    authRefreshTokenService.deleteByUserId(nhanVien.getId());
    return ResponseObject.successForward(null, "Đặt lại mật khẩu thành công");
  }

  private void validateResetPasswordRequest(ResetPasswordRequest request) {
    if (request.getEmail() == null || request.getEmail().isBlank()) {
      throw AppException.badRequest("Vui lòng nhập email");
    }
    if (request.getNewPassword() == null || request.getNewPassword().length() < 8) {
      throw AppException.badRequest("Mật khẩu mới phải có ít nhất 8 ký tự");
    }
    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      throw AppException.badRequest("Mật khẩu xác nhận không khớp");
    }
  }

  public udpm.hn.server.core.common.base.ResponseObject<String> changePassword(
      String email, udpm.hn.server.core.auth.dto.ChangePasswordRequest request) {
    NhanVien nv =
        repository
            .findByEmail(email)
            .orElseThrow(() -> AppException.notFound("Người dùng không tồn tại"));

    if (!passwordEncoder.matches(request.getOldPassword(), nv.getMatKhau())) {
      throw AppException.badRequest("Mật khẩu cũ không chính xác");
    }

    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      throw AppException.badRequest("Mật khẩu xác nhận không khớp");
    }

    nv.setMatKhau(passwordEncoder.encode(request.getNewPassword()));
    nv.setFirstLogin(false);
    repository.save(nv);

    return udpm.hn.server.core.common.base.ResponseObject.successForward(
        null, "Đổi mật khẩu thành công");
  }

  public udpm.hn.server.core.common.base.ResponseObject<
          udpm.hn.server.core.auth.dto.NhanVienProfileResponse>
      getProfile(String identifier) {
    NhanVien nv =
        repository
            .findByEmail(identifier)
            .or(() -> repository.findById(identifier))
            .orElseThrow(() -> AppException.notFound("Tài khoản không tồn tại"));
    udpm.hn.server.core.auth.dto.NhanVienProfileResponse response =
        new udpm.hn.server.core.auth.dto.NhanVienProfileResponse(
            nv.getId(),
            nv.getMaNhanVien(),
            nv.getHoVaTen(),
            nv.getEmail(),
            nv.getSoDienThoai(),
            nv.getAnhNhanVien(),
            nv.getGioiTinh(),
            nv.getNgaySinh(),
            nv.getDiaChi(),
            nv.getVaiTro() != null ? nv.getVaiTro().getTenVaiTro() : null,
            nv.getVaiTro() != null ? nv.getVaiTro().getMaVaiTro() : null);
    return udpm.hn.server.core.common.base.ResponseObject.successForward(
        response, "Lấy thông tin tài khoản thành công");
  }

  public udpm.hn.server.core.common.base.ResponseObject<String> updateProfile(
      String identifier, udpm.hn.server.core.auth.dto.UpdateNhanVienProfileRequest request) {
    NhanVien nv =
        repository
            .findByEmail(identifier)
            .or(() -> repository.findById(identifier))
            .orElseThrow(() -> AppException.notFound("Tài khoản không tồn tại"));
    nv.setHoVaTen(request.getHoVaTen());
    nv.setSoDienThoai(request.getSoDienThoai());
    nv.setAnhNhanVien(request.getAnhNhanVien());
    nv.setGioiTinh(request.getGioiTinh());
    nv.setNgaySinh(request.getNgaySinh());
    nv.setDiaChi(request.getDiaChi());
    repository.save(nv);
    return udpm.hn.server.core.common.base.ResponseObject.successForward(
        null, "Cập nhật thông tin cá nhân thành công");
  }
}
