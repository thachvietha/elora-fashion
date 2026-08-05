package udpm.hn.server.infrastructure.security.config;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.constant.Role;
import udpm.hn.server.infrastructure.exception.RestAuthenticationEntryPoint;
import udpm.hn.server.infrastructure.security.filter.TokenAuthenticationFilter;
import udpm.hn.server.infrastructure.security.oauth2.CustomOAuth2UserService;
import udpm.hn.server.infrastructure.security.oauth2.HttpCookieOAuth2AuthorizationRequestRepository;
import udpm.hn.server.infrastructure.security.oauth2.OAuth2AuthenticationFailureHandler;
import udpm.hn.server.infrastructure.security.oauth2.OAuth2AuthenticationSuccessHandler;
import udpm.hn.server.utils.Helper;

@EnableWebSecurity
@Configuration
@EnableGlobalMethodSecurity(securedEnabled = true, jsr250Enabled = true, prePostEnabled = true)
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

  private final CustomOAuth2UserService customOAuth2UserService;
  private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
  private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
  private final HttpCookieOAuth2AuthorizationRequestRepository
      httpCookieOAuth2AuthorizationRequestRepository;

  @Value("${frontend.url}")
  private String allowedOrigin;

  @Bean
  public TokenAuthenticationFilter tokenAuthenticationFilter() {
    return new TokenAuthenticationFilter();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean(BeanIds.AUTHENTICATION_MANAGER)
  public AuthenticationManager authenticationManager(
      PasswordEncoder passwordEncoder, UserDetailsService userDetailsService) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
    provider.setPasswordEncoder(passwordEncoder);
    provider.setUserDetailsService(userDetailsService);
    return new ProviderManager(provider);
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of(allowedOrigin, "http://localhost:8082"));
    config.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type", "*"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    config.setAllowCredentials(true);
    config.setExposedHeaders(List.of("Authorization"));

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);

    return source;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    log.info("Security Filter Chain Init");

    http.csrf(AbstractHttpConfigurer::disable)
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .exceptionHandling(e -> e.authenticationEntryPoint(new RestAuthenticationEntryPoint()));

    http.authorizeHttpRequests(
        auth ->
            auth

                // PUBLIC
                .requestMatchers(
                    "/",
                    "/error",
                    "/favicon.ico",
                    "/*/*.png",
                    "/*/*.gif",
                    "/*/*.svg",
                    "/*/*.jpg",
                    "/*/*.html",
                    "/*/*.css",
                    "/*/*.js")
                .permitAll()

                // AUTH API
                .requestMatchers(
                    "/auth/**",
                    "/api/customer/auth/register",
                    "/api/customer/auth/verify-register-otp",
                    "/api/customer/auth/login",
                    "/api/customer/auth/forgot-password",
                    "/api/customer/auth/reset-password",
                    "/api/customer/auth/login-google",
                    "/api/customer/auth/refresh",
                    Helper.appendWildcard(MappingConstants.API_AUTH_PREFIX),
                    Helper.appendWildcard(MappingConstants.API_CLOUD_PREFIX),
                    "/oauth/**")
                .permitAll()

                // STAFF + ADMIN — Khách hàng
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_KHACH_HANG))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Bán hàng tại quầy
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_BAN_HANG))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Hóa đơn
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_HOA_DON))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Lịch làm (GET only)
                .requestMatchers(
                    HttpMethod.GET, Helper.appendWildcard(MappingConstants.API_ADMIN_LICH_LAM))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Ca làm (GET only)
                .requestMatchers(
                    HttpMethod.GET, Helper.appendWildcard(MappingConstants.API_ADMIN_CA_LAM))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Nhân viên (GET only)
                .requestMatchers(
                    HttpMethod.GET, Helper.appendWildcard(MappingConstants.API_ADMIN_NHAN_VIEN))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Giao ca
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_GIAO_CA))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Quản lý đánh giá
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_DANH_GIA))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // STAFF + ADMIN — Thông báo
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_THONG_BAO))
                .hasAnyAuthority(Role.ADMIN.name(), Role.STAFF.name())

                // ADMIN ONLY
                .requestMatchers(Helper.appendWildcard(MappingConstants.API_ADMIN_PREFIX))
                .hasAuthority(Role.ADMIN.name())

                // PUBLIC CUSTOMER ENDPOINTS
                .requestMatchers(
                    "/api/v1/customer/checkout/**",
                    "/api/v1/customer/san-pham/**",
                    "/api/v1/customer/trang-chu/**",
                    "/api/v1/customer/gio-hang/**",
                    "/api/v1/public/**")
                .permitAll()

                // AUTHENTICATED CUSTOMER ENDPOINTS
                .requestMatchers("/api/v1/customer/**")
                .authenticated()

                // OTHER
                .anyRequest()
                .permitAll());

    http.oauth2Login(
        oauth2 ->
            oauth2
                .authorizationEndpoint(
                    a ->
                        a.baseUri("/oauth2/authorize")
                            .authorizationRequestRepository(
                                httpCookieOAuth2AuthorizationRequestRepository))
                .redirectionEndpoint(r -> r.baseUri("/oauth2/callback/**"))
                .userInfoEndpoint(u -> u.userService(customOAuth2UserService))
                .successHandler(oAuth2AuthenticationSuccessHandler)
                .failureHandler(oAuth2AuthenticationFailureHandler));
    http.addFilterBefore(tokenAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }
}
