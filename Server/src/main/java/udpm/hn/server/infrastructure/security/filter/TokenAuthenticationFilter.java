package udpm.hn.server.infrastructure.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import udpm.hn.server.core.auth.service.JwtService;
import udpm.hn.server.infrastructure.security.service.CustomUserDetailsService;
import udpm.hn.server.infrastructure.security.service.TokenProvider;

@Slf4j
@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {
  @Setter(onMethod = @__({@Autowired}))
  private TokenProvider tokenProvider;

  @Setter(onMethod = @__({@Autowired}))
  private JwtService jwtService;

  @Setter(onMethod = @__({@Autowired}))
  private CustomUserDetailsService customUserDetailsService;

  private boolean isRefreshEndpoint(HttpServletRequest request) {
    String uri = request.getRequestURI();
    return uri.contains("/auth/refresh");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    try {
      String jwt = getJwtFromRequest(request);
      log.debug("JWT nhận được: {}", StringUtils.hasText(jwt) ? "[present]" : "[empty]");
      if (StringUtils.hasText(jwt)) {
        // ===== TOKEN GOOGLE =====
        if (tokenProvider.validateToken(jwt)) {
          log.debug("Token thuộc loại GOOGLE");
          String email = tokenProvider.getEmailFormToken(jwt);
          UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
          if (!userDetails.isEnabled()) {
            SecurityContextHolder.clearContext();
            sendUnauthorizedResponse(
                response, "Tài khoản đã ngừng hoạt động. Vui lòng liên hệ quản trị viên.");
            return;
          }
          UsernamePasswordAuthenticationToken authenticationToken =
              new UsernamePasswordAuthenticationToken(
                  userDetails, null, userDetails.getAuthorities());
          authenticationToken.setDetails(
              new WebAuthenticationDetailsSource().buildDetails(request));
          SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } // ===== TOKEN LOGIN EMAIL =====
        else if (jwtService.isTokenValid(jwt)) {
          log.debug("Token thuộc loại LOGIN");
          String email = jwtService.extractEmail(jwt);
          UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
          if (!userDetails.isEnabled()) {
            SecurityContextHolder.clearContext();
            sendUnauthorizedResponse(
                response, "Tài khoản đã ngừng hoạt động. Vui lòng liên hệ quản trị viên.");
            return;
          }
          UsernamePasswordAuthenticationToken authenticationToken =
              new UsernamePasswordAuthenticationToken(
                  userDetails, null, userDetails.getAuthorities());
          authenticationToken.setDetails(
              new WebAuthenticationDetailsSource().buildDetails(request));
          SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } else if (jwtService.isTokenExpired(jwt)) {
          // Token hết hạn: nếu đang gọi refresh endpoint thì cho đi tiếp,
          // còn lại trả 401 để client tự refresh
          if (isRefreshEndpoint(request)) {
            log.info("Token hết hạn nhưng đây là refresh endpoint → cho qua");
          } else {
            log.warn("JWT đã hết hạn, yêu cầu client refresh token");
            sendUnauthorizedResponse(response, "Token đã hết hạn. Vui lòng làm mới token.");
            return;
          }
        } else {
          log.warn("JWT không hợp lệ");
        }
      }
    } catch (Exception e) {
      log.error("Không thể set authentication", e);
    }
    filterChain.doFilter(request, response);
  }

  private void sendUnauthorizedResponse(HttpServletResponse response, String message)
      throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    Map<String, Object> body =
        Map.of(
            "status", HttpStatus.UNAUTHORIZED.value(), "error", "Unauthorized", "message", message);
    new ObjectMapper().writeValue(response.getOutputStream(), body);
  }

  private String getJwtFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");
    if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
      return bearerToken.substring(7);
    }
    return null;
  }
}
