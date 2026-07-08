package udpm.hn.server.infrastructure.security.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.infrastructure.constant.CookieConstant;
import udpm.hn.server.infrastructure.constant.OAuth2Constant;
import udpm.hn.server.infrastructure.constant.Role;
import udpm.hn.server.infrastructure.exception.RedirectException;
import udpm.hn.server.infrastructure.security.response.TokenInfoResponse;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.utils.CookieUtils;

@Service
@Slf4j
public class TokenProvider {

  @Value("${jwt.secret}")
  private String tokenSecret;

  @Value("${jwt.expiration:7200000}")
  private long tokenExpirationMs;

  @Autowired private NhanVienRepository nhanVienRepository;

  @Autowired private KhachHangRepository khachHangRepository;

  @Autowired private HttpServletRequest request;

  private Key getSignKey() {
    byte[] keyBytes = Decoders.BASE64.decode(tokenSecret);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public String createToken(Authentication authentication)
      throws BadRequestException, JsonProcessingException {
    log.info("Creating new token: {}", authentication.toString());

    UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

    Optional<String> screenForRole =
        CookieUtils.getCookie(request, OAuth2Constant.SCREEN_FOR_ROLE_COOKIE_NAME)
            .map(Cookie::getValue);

    TokenInfoResponse tokenInfoResponse = new TokenInfoResponse();
    if (screenForRole.isEmpty()) {
      Optional<NhanVien> nhanVien = nhanVienRepository.findByEmail(userPrincipal.getEmail());
      if (nhanVien.isPresent()) {
        NhanVien nv = nhanVien.get();
        if (nv.getVaiTro() != null) {
          String role = nv.getVaiTro().getMaVaiTro();
          tokenInfoResponse = getUserSubjectResponse(nv, role);
        } else {
          throw new RedirectException(CookieConstant.ACCOUNT_NOT_EXIST);
        }
      } else {
        Optional<KhachHang> khachHang = khachHangRepository.findByEmail(userPrincipal.getEmail());
        if (khachHang.isPresent()) {
          tokenInfoResponse = getUserSubjectResponse(khachHang.get());
        } else {
          throw new RedirectException(CookieConstant.ACCOUNT_NOT_EXIST);
        }
      }
    } else {
      String role = screenForRole.get();
      if (role.equals(OAuth2Constant.ROLE_ADMIN) || role.equals("STAFF")) {
        Optional<NhanVien> nhanVien = nhanVienRepository.findByEmail(userPrincipal.getEmail());
        if (nhanVien.isPresent()) {
          tokenInfoResponse = getUserSubjectResponse(nhanVien.get(), role);
        } else {
          throw new RedirectException(CookieConstant.ACCOUNT_NOT_EXIST);
        }
      } else {
        Optional<KhachHang> khachHang = khachHangRepository.findByEmail(userPrincipal.getEmail());
        if (khachHang.isPresent()) {
          tokenInfoResponse = getUserSubjectResponse(khachHang.get());
        } else {
          throw new RedirectException(CookieConstant.ACCOUNT_NOT_EXIST);
        }
      }
    }

    String subject = new ObjectMapper().writeValueAsString(tokenInfoResponse);
    Map<String, Object> claims = getBodyClaims(tokenInfoResponse);

    String token =
        Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + tokenExpirationMs))
            .setIssuer("udpm.hn")
            .signWith(getSignKey())
            .compact();

    log.info("Created token: {}", token);
    return token;
  }

  public String generateToken(Map<String, Object> claims) throws JsonProcessingException {
    String subject = new ObjectMapper().writeValueAsString(claims);
    return Jwts.builder()
        .setClaims(claims)
        .setSubject(subject)
        .setIssuedAt(new Date(System.currentTimeMillis()))
        .setExpiration(new Date(System.currentTimeMillis() + tokenExpirationMs))
        .setIssuer("udpm.hn")
        .signWith(getSignKey())
        .compact();
  }

  private Map<String, Object> getBodyClaims(TokenInfoResponse tokenInfoResponse) {
    Map<String, Object> claims = new HashMap<>();

    claims.put("userId", tokenInfoResponse.getUserId());
    claims.put("userName", tokenInfoResponse.getFullName());
    claims.put("userCode", tokenInfoResponse.getUserCode());
    claims.put("fullName", tokenInfoResponse.getFullName());
    claims.put("pictureUrl", tokenInfoResponse.getPictureUrl());
    List<String> rolesCode = tokenInfoResponse.getRolesCode();
    List<String> rolesName = tokenInfoResponse.getRolesName();
    claims.put("rolesCode", rolesCode);
    claims.put("rolesName", rolesName);
    claims.put("host", tokenInfoResponse.getHost());
    claims.put("roleScreen", tokenInfoResponse.getRoleScreen());
    claims.put("roleSwitch", tokenInfoResponse.getRoleSwitch());
    claims.put("email", tokenInfoResponse.getEmail());

    return claims;
  }

  private TokenInfoResponse getUserSubjectResponse(NhanVien nhanVien, String roleScreen) {
    TokenInfoResponse tokenInfoResponse = new TokenInfoResponse();

    tokenInfoResponse.setUserId(nhanVien.getId());
    tokenInfoResponse.setFullName(nhanVien.getHoVaTen());
    tokenInfoResponse.setUserCode(nhanVien.getMaNhanVien());
    tokenInfoResponse.setEmail(nhanVien.getEmail());
    tokenInfoResponse.setPictureUrl(nhanVien.getAnhNhanVien());

    List<String> rolesCode =
        nhanVien.getVaiTro() != null ? List.of(nhanVien.getVaiTro().getMaVaiTro()) : List.of();

    if (!rolesCode.isEmpty()) {
      tokenInfoResponse.setRolesCode(rolesCode);
      tokenInfoResponse.setRolesName(rolesCode);
    }

    tokenInfoResponse.setHost(request.getRemoteHost());
    tokenInfoResponse.setRoleScreen(roleScreen); // Use passed role as current screen role
    tokenInfoResponse.setRoleSwitch("true");

    return tokenInfoResponse;
  }

  private TokenInfoResponse getUserSubjectResponse(KhachHang khachHang) {
    TokenInfoResponse tokenInfoResponse = new TokenInfoResponse();

    tokenInfoResponse.setUserId(khachHang.getId());
    tokenInfoResponse.setFullName(khachHang.getHoVaTen());
    tokenInfoResponse.setUserCode(khachHang.getMaKhachHang());
    tokenInfoResponse.setEmail(khachHang.getEmail());
    tokenInfoResponse.setPictureUrl(khachHang.getAnhKhachHang());

    List<String> rolesCode = List.of(Role.CUSTOMER.name());

    tokenInfoResponse.setRolesCode(rolesCode);
    tokenInfoResponse.setRolesName(rolesCode);

    tokenInfoResponse.setHost(request.getRemoteHost());
    tokenInfoResponse.setRoleSwitch("true");

    return tokenInfoResponse;
  }

  public String getUserIdFormToken(String token) {
    Claims claims = getClaimsToken(token);
    return claims.get("userId", String.class);
  }

  public String getEmailFormToken(String token) {
    Claims claims = getClaimsToken(token);
    String email = claims.get("email", String.class);
    return email != null ? email : claims.getSubject();
  }

  private Claims getClaimsToken(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(getSignKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
  }

  public boolean validateToken(String authToken) {
    try {
      Jwts.parserBuilder()
          .setSigningKey(getSignKey())
          .build()
          .parseClaimsJws(authToken);
      return true;
    } catch (SignatureException ex) {
      log.debug("Invalid JWT signature");
    } catch (MalformedJwtException ex) {
      log.debug("Invalid JWT token");
    } catch (ExpiredJwtException ex) {
      log.debug("Expired JWT token");
    } catch (UnsupportedJwtException ex) {
      log.debug("Unsupported JWT token");
    } catch (IllegalArgumentException ex) {
      log.debug("JWT claims string is empty.");
    }
    return false;
  }

  public List<String> getRolesFormToken(String authToken) {
    Claims claims = getClaimsToken(authToken);
    return claims.get("rolesCode", List.class);
  }

  public String generateToken(TokenInfoResponse tokenInfoResponse) throws JsonProcessingException {
    String subject = new ObjectMapper().writeValueAsString(tokenInfoResponse);
    Map<String, Object> claims = getBodyClaims(tokenInfoResponse);
    return Jwts.builder()
        .setClaims(claims)
        .setSubject(subject)
        .setIssuedAt(new Date(System.currentTimeMillis()))
        .setExpiration(new Date(System.currentTimeMillis() + tokenExpirationMs))
        .setIssuer("udpm.hn")
        .signWith(getSignKey())
        .compact();
  }
}
