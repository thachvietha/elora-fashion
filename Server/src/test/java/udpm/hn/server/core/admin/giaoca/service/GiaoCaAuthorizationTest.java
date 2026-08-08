package udpm.hn.server.core.admin.giaoca.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.Role;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.GiaoCaRepository;

@ExtendWith(MockitoExtension.class)
class GiaoCaAuthorizationTest {

  private static final String NHAN_VIEN_ID = "nhan-vien-1";

  @Mock private GiaoCaRepository giaoCaRepository;

  private GiaoCaAuthorization authorization;

  @BeforeEach
  void setUp() {
    authorization = new GiaoCaAuthorization(giaoCaRepository);
  }

  @Test
  void canUseBanHang_allowsAdminWithoutCheckingForActiveShift() {
    Authentication authentication = authentication("admin", Role.ADMIN);

    assertTrue(authorization.canUseBanHang(authentication));
    verifyNoInteractions(giaoCaRepository);
  }

  @Test
  void canUseBanHang_allowsStaffWithActiveShift() {
    UserPrincipal principal = principal(Role.STAFF);
    Authentication authentication = authentication(principal, Role.STAFF);
    when(giaoCaRepository.existsByNhanVien_IdAndTrangThaiGiaoCa(
            NHAN_VIEN_ID, EntityTrangThaiGiaoCa.DANG_LAM))
        .thenReturn(true);

    assertTrue(authorization.canUseBanHang(authentication));
    verify(giaoCaRepository)
        .existsByNhanVien_IdAndTrangThaiGiaoCa(
            NHAN_VIEN_ID, EntityTrangThaiGiaoCa.DANG_LAM);
  }

  @Test
  void canUseBanHang_rejectsStaffWithoutActiveShift() {
    UserPrincipal principal = principal(Role.STAFF);
    Authentication authentication = authentication(principal, Role.STAFF);
    when(giaoCaRepository.existsByNhanVien_IdAndTrangThaiGiaoCa(
            NHAN_VIEN_ID, EntityTrangThaiGiaoCa.DANG_LAM))
        .thenReturn(false);

    assertFalse(authorization.canUseBanHang(authentication));
  }

  @Test
  void canUseBanHang_rejectsUnauthenticatedRequest() {
    UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken("anonymous", null);

    assertFalse(authorization.canUseBanHang(authentication));
    verifyNoInteractions(giaoCaRepository);
  }

  @Test
  void canUseBanHang_rejectsNonStaffRole() {
    Authentication authentication = authentication(principal(Role.CUSTOMER), Role.CUSTOMER);

    assertFalse(authorization.canUseBanHang(authentication));
    verifyNoInteractions(giaoCaRepository);
  }

  private Authentication authentication(Object principal, Role role) {
    return new UsernamePasswordAuthenticationToken(
        principal, null, List.of(new SimpleGrantedAuthority(role.name())));
  }

  private UserPrincipal principal(Role role) {
    return new UserPrincipal(
        NHAN_VIEN_ID,
        "nhanvien@example.com",
        "Nhân viên",
        List.of(new SimpleGrantedAuthority(role.name())),
        true);
  }
}
