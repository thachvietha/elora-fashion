package udpm.hn.server.infrastructure.security.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.infrastructure.constant.EntityUserType;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.constant.Role;
import udpm.hn.server.infrastructure.security.response.TokenInfoResponse;
import udpm.hn.server.infrastructure.security.service.RefreshTokenService;
import udpm.hn.server.infrastructure.security.service.TokenProvider;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;

@RestController
@RequestMapping(MappingConstants.API_AUTH_PREFIX)
@RequiredArgsConstructor
public class AuthController {

  private final AuthenticationManager authenticationManager;

  private final RefreshTokenService refreshTokenService;

  private final TokenProvider tokenProvider;

  private final NhanVienRepository nhanVienRepository;
  private final KhachHangRepository khachHangRepository;

  @GetMapping("/user-info")
  public ResponseEntity<?> getUserInfo() {

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ResponseObject<>(null, HttpStatus.UNAUTHORIZED, "Unauthorized"));
    }

    UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

    Map<String, Object> userInfo = new HashMap<>();
    userInfo.put("id", userPrincipal.getId());
    userInfo.put("email", userPrincipal.getEmail());
    userInfo.put("name", userPrincipal.getUsername());

    String role =
        userPrincipal.getAuthorities().stream()
            .findFirst()
            .map(GrantedAuthority::getAuthority)
            .orElse(null);

    userInfo.put("role", role);

    return ResponseEntity.ok(
        new ResponseObject<>(userInfo, HttpStatus.OK, "Get user info successfully"));
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
    return ResponseEntity.ok(new ResponseObject<>(null, HttpStatus.OK, "Logout successfully"));
  }

  @PostMapping("/refresh-token")
  public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> requestBody) {
    String token = requestBody.get("refreshToken");
    if (token == null || token.isBlank()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Refresh token không hợp lệ"));
    }

    Optional<RefreshToken> refreshToken = refreshTokenService.findByToken(token);
    if (refreshToken.isPresent()) {
      RefreshToken verifiedToken = refreshTokenService.verifyExpiration(refreshToken.get());
      if (verifiedToken != null) {
        try {
          String newToken;
          if (EntityUserType.NHAN_VIEN.equals(verifiedToken.getUserType())) {
            NhanVien nhanVien = nhanVienRepository.findById(verifiedToken.getUserId()).orElse(null);
            if (nhanVien == null) {
              return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                  .body(
                      new ResponseObject<>(
                          null, HttpStatus.BAD_REQUEST, "Người dùng không tồn tại"));
            }
            TokenInfoResponse tokenInfo = new TokenInfoResponse();
            tokenInfo.setUserId(nhanVien.getId());
            tokenInfo.setUserCode(nhanVien.getMaNhanVien());
            tokenInfo.setFullName(nhanVien.getHoVaTen());
            tokenInfo.setEmail(nhanVien.getEmail());
            tokenInfo.setPictureUrl(nhanVien.getAnhNhanVien());
            tokenInfo.setRolesCode(
                nhanVien.getVaiTro() != null
                    ? java.util.List.of(nhanVien.getVaiTro().getMaVaiTro())
                    : java.util.List.of());
            tokenInfo.setRolesName(tokenInfo.getRolesCode());
            tokenInfo.setHost(null);
            tokenInfo.setRoleScreen(
                nhanVien.getVaiTro() != null ? nhanVien.getVaiTro().getMaVaiTro() : null);
            tokenInfo.setRoleSwitch("true");
            newToken = tokenProvider.generateToken(tokenInfo);
          } else {
            var khachHang = khachHangRepository.findById(verifiedToken.getUserId()).orElse(null);
            if (khachHang == null) {
              return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                  .body(
                      new ResponseObject<>(
                          null, HttpStatus.BAD_REQUEST, "Người dùng không tồn tại"));
            }
            TokenInfoResponse tokenInfo = new TokenInfoResponse();
            tokenInfo.setUserId(khachHang.getId());
            tokenInfo.setUserCode(khachHang.getMaKhachHang());
            tokenInfo.setFullName(khachHang.getHoVaTen());
            tokenInfo.setEmail(khachHang.getEmail());
            tokenInfo.setPictureUrl(khachHang.getAnhKhachHang());
            tokenInfo.setRolesCode(java.util.List.of(Role.CUSTOMER.name()));
            tokenInfo.setRolesName(tokenInfo.getRolesCode());
            tokenInfo.setHost(null);
            tokenInfo.setRoleScreen(Role.CUSTOMER.name());
            tokenInfo.setRoleSwitch("true");
            newToken = tokenProvider.generateToken(tokenInfo);
          }

          RefreshToken newRefreshToken =
              refreshTokenService.createRefreshToken(verifiedToken.getUserId());
          Map<String, String> data = new HashMap<>();
          data.put("token", newToken);
          data.put("refreshToken", newRefreshToken.getRefreshToken());
          return ResponseEntity.ok(
              new ResponseObject<>(data, HttpStatus.OK, "Refresh token thành công"));
        } catch (JsonProcessingException e) {
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
              .body(
                  new ResponseObject<>(
                      null, HttpStatus.INTERNAL_SERVER_ERROR, "Không thể tạo token mới"));
        }
      }
    }
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Invalid refresh token"));
  }
}
