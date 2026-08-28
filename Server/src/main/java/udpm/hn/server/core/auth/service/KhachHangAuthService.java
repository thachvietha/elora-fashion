package udpm.hn.server.core.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.auth.dto.*;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.AuthProvider;
import udpm.hn.server.infrastructure.constant.EntityUserType;
import udpm.hn.server.repository.DiaChiRepository;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
public class KhachHangAuthService {

  private final KhachHangRepository khachHangRepository;
  private final DiaChiRepository diaChiRepository;
  private final ObjectMapper objectMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final MailService mailService;
  private final AuthRefreshTokenService authRefreshTokenService;
  private final PasswordResetOtpService passwordResetOtpService;

  private final Map<String, OtpData> otpStore = new ConcurrentHashMap<>();
  private final Map<String, RegisterKhachHangRequest> registerStore = new ConcurrentHashMap<>();

  private static class OtpData {
    private String code;
    private LocalDateTime expiredAt;

    public OtpData(String code, LocalDateTime expiredAt) {
      this.code = code;
      this.expiredAt = expiredAt;
    }
  }

  public ResponseObject<String> register(RegisterKhachHangRequest request) {

    if (khachHangRepository.findByEmail(request.getEmail()).isPresent()) {
      return ResponseObject.errorForward("Email đã tồn tại", HttpStatus.BAD_REQUEST);
    }

    String otp = generateOtp();
    otpStore.put(request.getEmail(), new OtpData(otp, LocalDateTime.now().plusMinutes(5)));
    registerStore.put(request.getEmail(), request);
    mailService.sendOtp(request.getEmail(), otp);
    return ResponseObject.successForward(null, "Đã gửi OTP. Nhập mã xác thực để tạo tài khoản");
  }

  public ResponseObject<KhachHangAuthResponse> verifyRegisterOtp(String email, String otp) {
    OtpData data = otpStore.get(email);
    if (data == null) {
      return ResponseObject.errorForward("Mã OTP không tồn tại", HttpStatus.BAD_REQUEST);
    }

    if (LocalDateTime.now().isAfter(data.expiredAt)) {
      otpStore.remove(email);
      registerStore.remove(email);
      return ResponseObject.errorForward("Mã OTP đã hết hạn", HttpStatus.BAD_REQUEST);
    }
    if (!data.code.equals(otp)) {
      return ResponseObject.errorForward("Mã OTP không đúng", HttpStatus.BAD_REQUEST);
    }
    RegisterKhachHangRequest request = registerStore.get(email);

    if (request == null) {
      return ResponseObject.errorForward(
          "Không tìm thấy thông tin đăng ký", HttpStatus.BAD_REQUEST);
    }

    // Chỉ tạo tài khoản khi OTP đúng
    KhachHang kh = new KhachHang();
    kh.setHoVaTen(request.getHoVaTen());
    kh.setTaiKhoan(request.getTaiKhoan());
    kh.setEmail(request.getEmail());
    kh.setSoDienThoai(request.getSoDienThoai());
    kh.setMatKhau(passwordEncoder.encode(request.getPassword()));
    kh.setProvider(AuthProvider.local);

    khachHangRepository.save(kh);

    otpStore.remove(email);
    registerStore.remove(email);

    String token = jwtService.generateToken(kh);

    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(kh.getId(), EntityUserType.KHACH_HANG)
            .getRefreshToken();

    KhachHangAuthResponse response =
        new KhachHangAuthResponse(token, refreshToken, kh.getTaiKhoan(), kh.getHoVaTen());

    return ResponseObject.successForward(response, "Đăng ký thành công");
  }

  public ResponseObject<KhachHangAuthResponse> login(LoginKhachHangRequest request) {

    KhachHang kh = khachHangRepository.findByEmail(request.getTaiKhoan()).orElse(null);

    if (kh == null) {
      return ResponseObject.errorForward("Tài khoản không tồn tại", HttpStatus.BAD_REQUEST);
    }

    if (!passwordEncoder.matches(request.getPassword(), kh.getMatKhau())) {
      return ResponseObject.errorForward("Sai mật khẩu", HttpStatus.BAD_REQUEST);
    }

    String token = jwtService.generateToken(kh);
    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(kh.getId(), EntityUserType.KHACH_HANG)
            .getRefreshToken();

    KhachHangAuthResponse response =
        new KhachHangAuthResponse(token, refreshToken, kh.getTaiKhoan(), kh.getHoVaTen());

    return ResponseObject.successForward(response, "Đăng nhập thành công");
  }

  public ResponseObject<String> forgotPassword(String email) {
    if (email == null || email.isBlank()) {
      return ResponseObject.errorForward("Vui lòng nhập email", HttpStatus.BAD_REQUEST);
    }
    String normalizedEmail = email.trim().toLowerCase();
    KhachHang kh = khachHangRepository.findByEmail(normalizedEmail).orElse(null);
    if (kh == null) {
      return ResponseObject.errorForward("Email không tồn tại", HttpStatus.BAD_REQUEST);
    }
    String otp = passwordResetOtpService.createOtp(normalizedEmail, EntityUserType.KHACH_HANG);
    mailService.sendOtp(normalizedEmail, otp);

    return ResponseObject.successForward(null, "Đã gửi OTP về email");
  }

  public ResponseObject<String> resetPassword(ResetPasswordRequest request) {
    if (request.getEmail() == null || request.getEmail().isBlank()) {
      return ResponseObject.errorForward("Vui lòng nhập email", HttpStatus.BAD_REQUEST);
    }
    if (request.getNewPassword() == null || request.getNewPassword().length() < 8) {
      return ResponseObject.errorForward(
          "Mật khẩu mới phải có ít nhất 8 ký tự", HttpStatus.BAD_REQUEST);
    }
    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      return ResponseObject.errorForward("Mật khẩu xác nhận không khớp", HttpStatus.BAD_REQUEST);
    }

    KhachHang kh =
        khachHangRepository.findByEmail(request.getEmail().trim().toLowerCase()).orElse(null);

    if (kh == null) {
      return ResponseObject.errorForward("Email không tồn tại", HttpStatus.BAD_REQUEST);
    }

    try {
      passwordResetOtpService.verifyAndConsume(
          kh.getEmail(), EntityUserType.KHACH_HANG, request.getOtp());
    } catch (AppException exception) {
      return ResponseObject.errorForward(exception.getMessage(), exception.getStatus());
    }

    kh.setMatKhau(passwordEncoder.encode(request.getNewPassword()));
    khachHangRepository.save(kh);
    authRefreshTokenService.deleteByUserId(kh.getId());

    return ResponseObject.successForward(null, "Đổi mật khẩu thành công");
  }

  private String generateOtp() {
    return String.valueOf((int) (100000 + Math.random() * 900000));
  }

  public ResponseObject<KhachHangAuthResponse> loginWithGoogle(GoogleLoginRequest request) {
    if (request.getEmail() == null || request.getEmail().isBlank()) {
      return ResponseObject.errorForward("Email không hợp lệ", HttpStatus.BAD_REQUEST);
    }

    if (request.getGoogleId() == null || request.getGoogleId().isBlank()) {
      return ResponseObject.errorForward("Google ID không hợp lệ", HttpStatus.BAD_REQUEST);
    }
    Optional<KhachHang> existingByEmail = khachHangRepository.findByEmail(request.getEmail());
    Optional<KhachHang> existingByProviderId =
        khachHangRepository.findByProviderId(request.getGoogleId());

    KhachHang kh;
    if (existingByProviderId.isPresent()) {
      kh = existingByProviderId.get();
      // Update user info
      kh.setHoVaTen(request.getName());
      kh.setEmail(request.getEmail());
      updateGoogleAvatar(kh, request.getPicture());
    } else if (existingByEmail.isPresent()) {
      kh = existingByEmail.get();
      kh.setProviderId(request.getGoogleId());
      kh.setProvider(AuthProvider.google);
      kh.setHoVaTen(request.getName());
      updateGoogleAvatar(kh, request.getPicture());
    } else {
      kh = new KhachHang();
      kh.setEmail(request.getEmail());
      kh.setHoVaTen(request.getName());
      kh.setProviderId(request.getGoogleId());
      kh.setProvider(AuthProvider.google);
      kh.setTaiKhoan(request.getEmail());
      updateGoogleAvatar(kh, request.getPicture());
    }

    khachHangRepository.save(kh);
    String token = jwtService.generateToken(kh);
    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(kh.getId(), EntityUserType.KHACH_HANG)
            .getRefreshToken();
    KhachHangAuthResponse response =
        new KhachHangAuthResponse(token, refreshToken, kh.getTaiKhoan(), kh.getHoVaTen());

    return ResponseObject.successForward(response, "Đăng nhập Google thành công");
  }

  private void updateGoogleAvatar(KhachHang khachHang, String googlePicture) {
    if (googlePicture != null && !googlePicture.isBlank()) {
      khachHang.setAnhKhachHang(googlePicture);
    } else if (khachHang.getAnhKhachHang() == null || khachHang.getAnhKhachHang().isBlank()) {
      khachHang.setAnhKhachHang(Helper.DEFAULT_AVATAR_URL);
    }
  }

  public ResponseObject<String> updateProfile(String email, UpdateProfileRequest request) {
    KhachHang kh = khachHangRepository.findByEmail(email).orElse(null);
    if (kh == null) {
      kh = khachHangRepository.findById(email).orElse(null);
    }
    if (kh == null) {
      return ResponseObject.errorForward("Tài khoản không tồn tại", HttpStatus.BAD_REQUEST);
    }
    kh.setHoVaTen(request.getHoVaTen());
    kh.setSoDienThoai(request.getSoDienThoai());
    kh.setNgaySinh(request.getNgaySinh());

    khachHangRepository.save(kh);

    return ResponseObject.successForward(null, "Cập nhật thông tin cá nhân thành công");
  }

  public ResponseObject<String> changePassword(String email, ChangePasswordRequest request) {
    KhachHang kh = khachHangRepository.findByEmail(email).orElse(null);

    if (kh == null) {
      kh = khachHangRepository.findById(email).orElse(null);
    }

    if (kh == null) {
      return ResponseObject.errorForward("Tài khoản không tồn tại", HttpStatus.BAD_REQUEST);
    }
    if (AuthProvider.google.equals(kh.getProvider())) {
      return ResponseObject.errorForward(
          "Tài khoản đăng nhập bằng Google không thể đổi mật khẩu", HttpStatus.BAD_REQUEST);
    }
    if (!passwordEncoder.matches(request.getOldPassword(), kh.getMatKhau())) {
      return ResponseObject.errorForward(
          "Mật khẩu hiện tại không chính xác", HttpStatus.BAD_REQUEST);
    }
    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      return ResponseObject.errorForward(
          "Mật khẩu xác nhận không trùng khớp", HttpStatus.BAD_REQUEST);
    }
    kh.setMatKhau(passwordEncoder.encode(request.getNewPassword()));
    khachHangRepository.save(kh);

    return ResponseObject.successForward(null, "Đổi mật khẩu thành công");
  }

  public ResponseObject<KhachHangProfileResponse> getProfile(String email) {
    KhachHang kh = khachHangRepository.findByEmail(email).orElse(null);

    if (kh == null) {
      kh = khachHangRepository.findById(email).orElse(null);
    }

    if (kh == null) {
      return ResponseObject.errorForward("Tài khoản không tồn tại", HttpStatus.NOT_FOUND);
    }

    KhachHangProfileResponse response = new KhachHangProfileResponse();
    response.setId(kh.getId());
    response.setHoVaTen(kh.getHoVaTen());
    response.setEmail(kh.getEmail());
    response.setSoDienThoai(kh.getSoDienThoai());
    response.setAnhKhachHang(kh.getAnhKhachHang());
    response.setProvider(kh.getProvider());
    response.setNgaySinh(kh.getNgaySinh());

    List<DiaChi> diaChis =
        diaChiRepository.findByKhachHang_IdOrderByDiaChiMacDinhDescNgayTaoDesc(kh.getId());
    List<KhachHangDiaChiProfileResponse> diaChiList = new ArrayList<>();
    for (DiaChi diaChi : diaChis) {
      diaChiList.add(
          new KhachHangDiaChiProfileResponse(
              diaChi.getId(),
              diaChi.getMaTinhThanh(),
              diaChi.getTinhThanh(),
              diaChi.getMaPhuongXa(),
              diaChi.getPhuongXa(),
              diaChi.getDiaChiChiTiet(),
              diaChi.getDiaChiMacDinh()));
    }
    response.setDiaChiList(diaChiList);

    if (!diaChis.isEmpty()) {
      response.setDiaChi(toLegacyProfileAddress(diaChis.get(0)));
    }
    return ResponseObject.successForward(response, "Lấy thông tin tài khoản thành công");
  }

  private String toLegacyProfileAddress(DiaChi diaChi) {
    Map<String, Object> address = new LinkedHashMap<>();
    address.put("detail", diaChi.getDiaChiChiTiet());
    Map<String, Object> province = new LinkedHashMap<>();
    province.put("code", diaChi.getMaTinhThanh());
    province.put("name", diaChi.getTinhThanh());
    address.put("province", province);

    Map<String, Object> ward = new LinkedHashMap<>();
    ward.put("code", diaChi.getMaPhuongXa());
    ward.put("name", diaChi.getPhuongXa());
    address.put("ward", ward);
    try {
      return objectMapper.writeValueAsString(address);
    } catch (JsonProcessingException exception) {
      throw new IllegalStateException("Không thể chuyển đổi địa chỉ khách hàng", exception);
    }
  }

  public ResponseObject<KhachHangAuthResponse> refreshToken(String refreshToken) {
    RefreshToken token =
        authRefreshTokenService
            .findByToken(refreshToken)
            .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ"));

    authRefreshTokenService.verifyExpiration(token);

    KhachHang kh =
        khachHangRepository
            .findById(token.getUserId())
            .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

    String newToken = jwtService.generateToken(kh);

    KhachHangAuthResponse response =
        new KhachHangAuthResponse(newToken, refreshToken, kh.getTaiKhoan(), kh.getHoVaTen());

    return ResponseObject.successForward(response, "Refresh token thành công");
  }
}
