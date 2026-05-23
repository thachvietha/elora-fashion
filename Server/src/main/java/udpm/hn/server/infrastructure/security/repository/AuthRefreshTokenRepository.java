package udpm.hn.server.infrastructure.security.repository;

import java.util.Optional;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.repository.RefreshTokenRepository;

@Repository
public interface AuthRefreshTokenRepository extends RefreshTokenRepository {

  Optional<RefreshToken> findByRefreshToken(String refreshToken);

  Optional<RefreshToken> findByUserId(String userId);
}
