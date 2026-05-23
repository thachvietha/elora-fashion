package udpm.hn.server.infrastructure.security.service;

import jakarta.transaction.Transactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.NhanVienRepository;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final NhanVienRepository nhanVienRepository;
  private final KhachHangRepository khachHangRepository;

  @Override
  @Transactional
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Optional<NhanVien> nhanVienOptional = nhanVienRepository.findByEmail(username);
    if (nhanVienOptional.isPresent()) {
      return UserPrincipal.create(nhanVienOptional.get());
    }

    Optional<KhachHang> khachHangOptional = khachHangRepository.findByEmail(username);
    if (khachHangOptional.isPresent()) {
      return UserPrincipal.create(khachHangOptional.get());
    }

    throw new UsernameNotFoundException("User not found with email: " + username);
  }
}
