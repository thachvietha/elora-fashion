package udpm.hn.server.core.auth.controller;

import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.auth.dto.*;
import udpm.hn.server.core.auth.service.KhachHangAuthService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.repository.KhachHangRepository;

@RestController
@RequestMapping("/api/customer/auth")
@RequiredArgsConstructor
public class KhachHangAuthController {

  private final KhachHangAuthService service;
  private final KhachHangRepository khachHangRepository;

  @PostMapping("/register")
  public ResponseEntity<ResponseObject<String>> register(
      @RequestBody RegisterKhachHangRequest request) {
    ResponseObject<String> response = service.register(request);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PostMapping("/verify-register-otp")
  public ResponseEntity<ResponseObject<KhachHangAuthResponse>> verifyRegisterOtp(
      @RequestBody VerifyRegisterOtpRequest request) {

    ResponseObject<KhachHangAuthResponse> response =
        service.verifyRegisterOtp(request.getEmail(), request.getOtp());

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PostMapping("/login")
  public ResponseEntity<ResponseObject<KhachHangAuthResponse>> login(
      @RequestBody LoginKhachHangRequest request) {
    ResponseObject<KhachHangAuthResponse> response = service.login(request);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PostMapping("/forgot-password")
  public ResponseEntity<ResponseObject<String>> forgotPassword(@RequestParam String email) {
    ResponseObject<String> response = service.forgotPassword(email);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PostMapping("/reset-password")
  public ResponseEntity<ResponseObject<String>> resetPassword(
      @RequestBody Map<String, String> request) {
    ResponseObject<String> response =
        service.resetPassword(request.get("email"), request.get("otp"), request.get("newPassword"));
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PostMapping("/login-google")
  public ResponseEntity<ResponseObject<KhachHangAuthResponse>> loginWithGoogle(
      @RequestBody GoogleLoginRequest request) {
    ResponseObject<KhachHangAuthResponse> response = service.loginWithGoogle(request);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @GetMapping("/profile")
  public ResponseEntity<?> getProfile(Principal principal) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    udpm.hn.server.infrastructure.security.user.UserPrincipal userPrincipal =
        (udpm.hn.server.infrastructure.security.user.UserPrincipal)
            ((org.springframework.security.core.Authentication) principal).getPrincipal();
    // Thử lấy email, nếu không có thì lấy ID để tìm kiếm
    String identifier =
        userPrincipal.getEmail() != null ? userPrincipal.getEmail() : userPrincipal.getId();
    ResponseObject<KhachHangProfileResponse> response = service.getProfile(identifier);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PutMapping("/profile")
  public ResponseEntity<?> updateProfile(
      Principal principal, @RequestBody UpdateProfileRequest request) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    udpm.hn.server.infrastructure.security.user.UserPrincipal userPrincipal =
        (udpm.hn.server.infrastructure.security.user.UserPrincipal)
            ((org.springframework.security.core.Authentication) principal).getPrincipal();
    String identifier =
        userPrincipal.getEmail() != null ? userPrincipal.getEmail() : userPrincipal.getId();
    ResponseObject<String> response = service.updateProfile(identifier, request);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PutMapping("/change-password")
  public ResponseEntity<?> changePassword(
      java.security.Principal principal, @RequestBody ChangePasswordRequest request) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    udpm.hn.server.infrastructure.security.user.UserPrincipal userPrincipal =
        (udpm.hn.server.infrastructure.security.user.UserPrincipal)
            ((org.springframework.security.core.Authentication) principal).getPrincipal();
    String identifier =
        userPrincipal.getEmail() != null ? userPrincipal.getEmail() : userPrincipal.getId();
    ResponseObject<String> response = service.changePassword(identifier, request);
    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @PostMapping("/refresh")
  public ResponseEntity<ResponseObject<KhachHangAuthResponse>> refresh(
      @RequestBody RefreshTokenRequest request) {
    ResponseObject<KhachHangAuthResponse> response =
        service.refreshToken(request.getRefreshToken());
    return ResponseEntity.status(response.getStatus()).body(response);
  }
}
