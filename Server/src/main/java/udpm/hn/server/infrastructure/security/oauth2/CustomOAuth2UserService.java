package udpm.hn.server.infrastructure.security.oauth2;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import udpm.hn.server.infrastructure.constant.AuthProvider;
import udpm.hn.server.infrastructure.constant.CookieConstant;
import udpm.hn.server.infrastructure.constant.OAuth2Constant;
import udpm.hn.server.infrastructure.exception.OAuth2AuthenticationProcessingException;
import udpm.hn.server.infrastructure.security.oauth2.user.OAuth2UserInfo;
import udpm.hn.server.infrastructure.security.oauth2.user.OAuth2UserInfoFactory;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.utils.CookieUtils;
import udpm.hn.server.utils.Helper;

@RequiredArgsConstructor
@Service
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

  private final HttpServletRequest request;

  private final HttpServletResponse response;

  private final NhanVienRepository nhanVienRepository;
  private final KhachHangRepository khachHangRepository;

  @Override
  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2User oAuth2User = super.loadUser(userRequest);

    log.info("OAuth2User loadUser: {}", oAuth2User.toString());

    try {
      return processOAuth2User(userRequest, oAuth2User);
    } catch (AuthenticationException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new InternalAuthenticationServiceException(ex.getMessage(), ex.getCause());
    }
  }

  private OAuth2User processOAuth2User(OAuth2UserRequest oAuth2UserRequest, OAuth2User oAuth2User) {
    log.info("Starting process ==>: {}", oAuth2User.toString());
    log.info("Client name : {}", oAuth2UserRequest.getClientRegistration().getClientName());
    log.info("OAuth2User atttributes : {}", oAuth2User.getAttributes());

    OAuth2UserInfo oAuth2UserInfo =
        OAuth2UserInfoFactory.getOAuth2UserInfo(
            oAuth2UserRequest.getClientRegistration().getRegistrationId(),
            oAuth2User.getAttributes());

    log.info("Extracted user email from OAuth2UserInfo: {}", oAuth2UserInfo.getEmail());

    if (oAuth2UserInfo.getEmail() == null || oAuth2UserInfo.getEmail().isBlank()) {
      log.warn("Email is null or blank, adding failure cookie and throwing exception.");
      CookieUtils.addCookie(
          response, CookieConstant.ACCOUNT_NOT_EXIST, CookieConstant.ACCOUNT_NOT_EXIST);
      throw new OAuth2AuthenticationProcessingException(CookieConstant.ACCOUNT_NOT_EXIST);
    }

    Optional<Cookie> optionalCookieRole =
        CookieUtils.getCookie(request, OAuth2Constant.SCREEN_FOR_ROLE_COOKIE_NAME);

    if (optionalCookieRole.isPresent()) {
      String roleValue = optionalCookieRole.get().getValue();
      log.info("Role value : {}", roleValue);

      switch (roleValue) {
        case OAuth2Constant.ROLE_ADMIN -> {
          log.info("process role admin");
          return this.processNhanVien(oAuth2UserInfo, OAuth2Constant.ROLE_ADMIN);
        }

        default -> {
          log.info("unknown role : {}", roleValue);
        }
      }
    } else {
      log.warn("Role cookie not found");
    }

    log.warn("Invalid login attempt, adding failure cookie and throwing exception.");
    CookieUtils.addCookie(
        response, CookieConstant.ACCOUNT_NOT_EXIST, CookieConstant.ACCOUNT_NOT_EXIST);
    throw new OAuth2AuthenticationProcessingException(CookieConstant.ACCOUNT_NOT_EXIST);
  }

  private OAuth2User processNhanVien(OAuth2UserInfo oAuth2UserInfo, String role) {
    log.info("Starting process NhanVien ==>: {}", oAuth2UserInfo.toString());
    Optional<udpm.hn.server.entity.NhanVien> optionalNhanVien =
        nhanVienRepository.findByEmail(oAuth2UserInfo.getEmail());

    if (optionalNhanVien.isPresent()) {
      udpm.hn.server.entity.NhanVien nhanVien = optionalNhanVien.get();

      if (nhanVien.getVaiTro() != null
          && nhanVien.getVaiTro().getMaVaiTro() != null
          && nhanVien.getVaiTro().getMaVaiTro().equals(role)) {

        String email = oAuth2UserInfo.getEmail();
        nhanVien.setHoVaTen(oAuth2UserInfo.getName());

        nhanVien.setProvider(AuthProvider.google);
        nhanVien.setProviderId(oAuth2UserInfo.getId());
        if (oAuth2UserInfo.getImageUrl() != null && !oAuth2UserInfo.getImageUrl().isBlank()) {
          nhanVien.setAnhNhanVien(oAuth2UserInfo.getImageUrl());
        } else if (nhanVien.getAnhNhanVien() == null || nhanVien.getAnhNhanVien().isBlank()) {
          nhanVien.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
        }

        nhanVienRepository.save(nhanVien);

        return UserPrincipal.create(nhanVien);
      } else {
        CookieUtils.addCookie(
            response, CookieConstant.ACCOUNT_NOT_EXIST, CookieConstant.ACCOUNT_NOT_EXIST);
        throw new OAuth2AuthenticationProcessingException(CookieConstant.ACCOUNT_NOT_EXIST);
      }
    } else {
      CookieUtils.addCookie(
          response, CookieConstant.ACCOUNT_NOT_EXIST, CookieConstant.ACCOUNT_NOT_EXIST);
      throw new OAuth2AuthenticationProcessingException(CookieConstant.ACCOUNT_NOT_EXIST);
    }
  }
}
