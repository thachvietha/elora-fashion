package udpm.hn.server.core.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.auth.dto.AuthResponse;
import udpm.hn.server.core.auth.dto.ForgotPasswordRequest;
import udpm.hn.server.core.auth.dto.LoginRequest;
import udpm.hn.server.core.auth.dto.RefreshTokenRequest;
import udpm.hn.server.core.auth.dto.RegisterRequest;
import udpm.hn.server.core.auth.dto.ResetPasswordRequest;
import udpm.hn.server.core.auth.service.AuthService;

import udpm.hn.server.core.auth.dto.ChangePasswordRequest;
import udpm.hn.server.core.auth.dto.UpdateNhanVienProfileRequest;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthLoginController {

  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
    return ResponseEntity.ok(authService.register(request));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
    return ResponseEntity.ok(authService.login(request));
  }

  @PostMapping("/forgot-password")
  public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
    return ResponseEntity.ok(authService.forgotPassword(request.getEmail()));
  }

  @PostMapping("/reset-password")
  public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
    return ResponseEntity.ok(authService.resetPassword(request));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
    return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
  }

  @org.springframework.web.bind.annotation.PutMapping("/change-password")
  public ResponseEntity<?> changePassword(
      java.security.Principal principal,
      @RequestBody ChangePasswordRequest request) {

    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }

    String email = principal.getName();
    return ResponseEntity.ok(authService.changePassword(email, request));
  }

  @org.springframework.web.bind.annotation.GetMapping("/profile")
  public ResponseEntity<?> getProfile(java.security.Principal principal) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    return ResponseEntity.ok(authService.getProfile(principal.getName()));
  }

  @org.springframework.web.bind.annotation.PutMapping("/profile")
  public ResponseEntity<?> updateProfile(
      java.security.Principal principal,
      @jakarta.validation.Valid
          @RequestBody
          UpdateNhanVienProfileRequest request) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    return ResponseEntity.ok(authService.updateProfile(principal.getName(), request));
  }
}
