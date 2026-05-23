package udpm.hn.server.infrastructure.security.service;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.infrastructure.constant.EntityUserType;
import udpm.hn.server.infrastructure.security.repository.AuthRefreshTokenRepository;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {

  private final long REFRESH_EXPIRED_TIME = 6 * 60 * 60 * 1000;

  private final AuthRefreshTokenRepository authRefreshTokenRepository;

  private final NhanVienRepository nhanVienRepository;
  private final KhachHangRepository khachHangRepository;

  public Optional<RefreshToken> findByToken(String token) {
    return authRefreshTokenRepository.findByRefreshToken(token);
  }

  public RefreshToken createRefreshToken(Authentication authentication) {
    UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
    log.info("Creating new refresh token for user {}", principal.toString());
    return createRefreshToken(principal.getId());
  }

  public RefreshToken createRefreshToken(String userID) {
    Optional<RefreshToken> optionalRefreshToken = authRefreshTokenRepository.findByUserId(userID);

    if (optionalRefreshToken.isPresent()) {
      RefreshToken refreshToken = optionalRefreshToken.get();
      if (refreshToken.getRevokedAt() != null) {
        refreshToken.setRevokedAt(null);
      }
      refreshToken.setExpiredAt(System.currentTimeMillis() + REFRESH_EXPIRED_TIME);
      refreshToken.setRefreshToken(UUID.randomUUID().toString());
      return authRefreshTokenRepository.save(refreshToken);
    }

    EntityUserType userType = null;
    if (nhanVienRepository.existsById(userID)) {
      userType = EntityUserType.NHAN_VIEN;
    } else if (khachHangRepository.existsById(userID)) {
      userType = EntityUserType.KHACH_HANG;
    } else {
      throw new RuntimeException("User not found with id: " + userID);
    }

    RefreshToken refreshToken = new RefreshToken();
    refreshToken.setUserId(userID);
    refreshToken.setUserType(userType);
    refreshToken.setExpiredAt(System.currentTimeMillis() + REFRESH_EXPIRED_TIME);
    refreshToken.setRefreshToken(UUID.randomUUID().toString());
    return authRefreshTokenRepository.save(refreshToken);
  }

  public RefreshToken verifyExpiration(RefreshToken refreshToken) {
    if (refreshToken.getExpiredAt() < System.currentTimeMillis()) {
      authRefreshTokenRepository.delete(refreshToken);
      return null;
    }

    return refreshToken;
  }
}
