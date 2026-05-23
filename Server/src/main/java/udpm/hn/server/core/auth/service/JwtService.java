package udpm.hn.server.core.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

  @Value("${jwt.secret}")
  private String secret;

  @Value("${jwt.expiration}")
  private long expiration;

  private Key getSignKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public String generateToken(NhanVien nv) {
    return Jwts.builder()
        .setSubject(nv.getEmail())
        .claim("role", nv.getVaiTro().getMaVaiTro())
        .claim("id", nv.getId())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(getSignKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public String generateToken(KhachHang kh) {
    return Jwts.builder()
        .setSubject(kh.getEmail())
        .claim("username", kh.getTaiKhoan())
        .claim("type", "KHACH_HANG")
        .claim("role", "CUSTOMER")
        .claim("id", kh.getId())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(getSignKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public String extractUsername(String token) {
    return extractAllClaims(token).getSubject();
  }

  public String extractEmail(String token) {
    return extractAllClaims(token).getSubject();
  }

  public String extractRole(String token) {
    return extractAllClaims(token).get("role", String.class);
  }

  public String extractType(String token) {
    return extractAllClaims(token).get("type", String.class);
  }

  public String extractId(String token) {
    return extractAllClaims(token).get("id", String.class);
  }

  public boolean isTokenValid(String token) {
    try {
      Claims claims = extractAllClaims(token);
      return !claims.getExpiration().before(new Date());
    } catch (ExpiredJwtException ex) {
      log.warn("JWT đã hết hạn: {}", ex.getMessage());
      return false;
    } catch (JwtException ex) {
      log.warn("JWT không hợp lệ: {}", ex.getMessage());
      return false;
    }
  }

  /**
   * Kiểm tra token có phải đã hết hạn hay không (để phân biệt với token sai chữ ký). Trả về true
   * nếu token expired, false nếu token invalid vì lý do khác.
   */
  public boolean isTokenExpired(String token) {
    try {
      extractAllClaims(token);
      return false;
    } catch (ExpiredJwtException ex) {
      return true;
    } catch (JwtException ex) {
      return false;
    }
  }

  private Claims extractAllClaims(String token) {
    return Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token).getBody();
  }
}
