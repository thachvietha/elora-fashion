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

@Slf4j
@ToString
public class UserPrincipal implements UserDetails, OAuth2User {

  @Getter private final String id;

  @Getter private final String email;

  @Getter private final String hoVaTen;

  private String password;

  private final Collection<? extends GrantedAuthority> authorities;

  @Setter private Map<String, Object> attributes;

  public UserPrincipal(
      String id, String email, String hoVaTen, Collection<? extends GrantedAuthority> authorities) {
    this.id = id;
    this.email = email;
    this.hoVaTen = hoVaTen;
    this.authorities = authorities;
  }

  public static UserPrincipal create(NhanVien nhanVien) {
    List<SimpleGrantedAuthority> authorities =
        java.util.Collections.singletonList(
            new SimpleGrantedAuthority(nhanVien.getVaiTro().getMaVaiTro()));

    return new UserPrincipal(
        nhanVien.getId(), nhanVien.getEmail(), nhanVien.getHoVaTen(), authorities);
  }

  public static UserPrincipal create(KhachHang khachHang) {
    List<SimpleGrantedAuthority> authorities =
        java.util.Collections.singletonList(
            new SimpleGrantedAuthority(
                udpm.hn.server.infrastructure.constant.Role.CUSTOMER.name()));

    return new UserPrincipal(
        khachHang.getId(), khachHang.getEmail(), khachHang.getHoVaTen(), authorities);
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
  public Map<String, Object> getAttributes() {
    return attributes;
  }
}
