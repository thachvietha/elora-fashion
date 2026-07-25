package udpm.hn.server.core.auth.service;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.infrastructure.constant.EntityUserType;
import udpm.hn.server.repository.RefreshTokenRepository;

@Service
@RequiredArgsConstructor
public class AuthRefreshTokenService {

  private final RefreshTokenRepository refreshTokenRepository;

  @Value("${jwt.refresh-expiration:604800000}")
  private Long refreshTokenDurationMs;

  public RefreshToken createRefreshToken(String userId, EntityUserType userType) {
    RefreshToken refreshToken = new RefreshToken();
    refreshToken.setUserId(userId);
    refreshToken.setUserType(userType);
    // expiredAt is current time + configured refresh token duration
    refreshToken.setExpiredAt(System.currentTimeMillis() + refreshTokenDurationMs);
    refreshToken.setRefreshToken(UUID.randomUUID().toString());
    return refreshTokenRepository.save(refreshToken);
  }

  public Optional<RefreshToken> findByToken(String token) {
    return refreshTokenRepository.findByRefreshToken(token);
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void deleteByUserId(String userId) {
    refreshTokenRepository.deleteByUserId(userId);
  }

  public RefreshToken verifyExpiration(RefreshToken token) {
    // Kiểm tra hết hạn hoặc bị thu hồi (revoked)
    if (token.getExpiredAt() < System.currentTimeMillis() || token.getRevokedAt() != null) {
      refreshTokenRepository.delete(token);
      throw new RuntimeException(
          "Refresh token đã hết hạn hoặc bị vô hiệu hóa. Vui lòng đăng nhập lại!");
    }
    return token;
  }
}
