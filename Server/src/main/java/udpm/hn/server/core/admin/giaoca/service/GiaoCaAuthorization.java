package udpm.hn.server.core.admin.giaoca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.Role;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.GiaoCaRepository;

@Component("giaoCaAuthorization")
@RequiredArgsConstructor
public class GiaoCaAuthorization {

  private final GiaoCaRepository giaoCaRepository;

  public boolean canUseBanHang(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()) {
      return false;
    }

    boolean isAdmin =
        authentication.getAuthorities().stream()
            .anyMatch(authority -> Role.ADMIN.name().equals(authority.getAuthority()));
    if (isAdmin) {
      return true;
    }

    boolean isStaff =
        authentication.getAuthorities().stream()
            .anyMatch(authority -> Role.STAFF.name().equals(authority.getAuthority()));
    if (!isStaff || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
      return false;
    }

    return giaoCaRepository.existsByNhanVien_IdAndTrangThaiGiaoCa(
        principal.getId(), EntityTrangThaiGiaoCa.DANG_LAM);
  }
}
