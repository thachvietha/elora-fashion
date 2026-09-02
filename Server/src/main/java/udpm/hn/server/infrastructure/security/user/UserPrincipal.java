package udpm.hn.server.infrastructure.security.user;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.infrastructure.constant.EntityStatus;

import static udpm.hn.server.infrastructure.constant.Role.CUSTOMER;

@Slf4j
@ToString
public class UserPrincipal implements UserDetails, OAuth2User {

  @Getter private final String id;

  @Getter private final String email;

  @Getter private final String hoVaTen;

  private String password;

  private final Collection<? extends GrantedAuthority> authorities;

  private final boolean enabled;

  @Setter private Map<String, Object> attributes;

  public UserPrincipal(
      String id,
      String email,
      String hoVaTen,
      Collection<? extends GrantedAuthority> authorities,
      boolean enabled) {
    this.id = id;
    this.email = email;
    this.hoVaTen = hoVaTen;
    this.authorities = authorities;
    this.enabled = enabled;
  }

  public static UserPrincipal create(NhanVien nhanVien) {
    List<SimpleGrantedAuthority> authorities =
        java.util.Collections.singletonList(
            new SimpleGrantedAuthority(nhanVien.getVaiTro().getMaVaiTro()));

    return new UserPrincipal(
        nhanVien.getId(),
        nhanVien.getEmail(),
        nhanVien.getHoVaTen(),
        authorities,
        EntityStatus.ACTIVE.equals(nhanVien.getTrangThai()));
  }

  public static UserPrincipal create(KhachHang khachHang) {
    List<SimpleGrantedAuthority> authorities =
        java.util.Collections.singletonList(
            new SimpleGrantedAuthority(
                CUSTOMER.name()));

    return new UserPrincipal(
        khachHang.getId(),
        khachHang.getEmail(),
        khachHang.getHoVaTen(),
        authorities,
        EntityStatus.ACTIVE.equals(khachHang.getTrangThai()));
  }

  @Override
  public String getName() {
    return String.valueOf(id);
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return this.password;
  }

  @Override
  public String getUsername() {
    return this.email;
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }

  @Override
  public Map<String, Object> getAttributes() {
    return attributes;
  }
}

