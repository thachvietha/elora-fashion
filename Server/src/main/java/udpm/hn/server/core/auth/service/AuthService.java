package udpm.hn.server.core.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.nhanvien.repository.ADNhanVienExtendRepository;
import udpm.hn.server.core.auth.dto.AuthResponse;
import udpm.hn.server.core.auth.dto.LoginRequest;
import udpm.hn.server.core.auth.dto.RegisterRequest;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.RefreshToken;
import udpm.hn.server.entity.VaiTro;
import udpm.hn.server.infrastructure.constant.AuthProvider;
import udpm.hn.server.infrastructure.constant.EntityUserType;
import udpm.hn.server.repository.VaiTroRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final ADNhanVienExtendRepository repository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final VaiTroRepository vaiTroRepository;
  private final AuthRefreshTokenService authRefreshTokenService;

  public AuthResponse register(RegisterRequest request) {

    if (repository.existsByEmail(request.getEmail())) {
      throw new RuntimeException("Email đã tồn tại");
    }

    VaiTro role = vaiTroRepository.findByTenVaiTro("ADMIN").orElseThrow();

    NhanVien nv = new NhanVien();
    nv.setEmail(request.getEmail());
    nv.setHoVaTen(request.getHoVaTen());
    nv.setMatKhau(passwordEncoder.encode(request.getPassword()));
    nv.setProvider(AuthProvider.local);

    nv.setVaiTro(role);

    repository.save(nv);

    String token = jwtService.generateToken(nv);
    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(nv.getId(), EntityUserType.NHAN_VIEN)
            .getRefreshToken();

    return new AuthResponse(token, nv.getEmail(), role.getTenVaiTro(), refreshToken);
  }

  public AuthResponse login(LoginRequest request) {
    NhanVien nv =
        repository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("Email không tồn tại"));

    if (!passwordEncoder.matches(request.getPassword(), nv.getMatKhau())) {
      throw new RuntimeException("Sai mật khẩu");
    }

    String token = jwtService.generateToken(nv);
    String refreshToken =
        authRefreshTokenService
            .createRefreshToken(nv.getId(), EntityUserType.NHAN_VIEN)
            .getRefreshToken();

    return new AuthResponse(token, nv.getEmail(), nv.getVaiTro().getMaVaiTro(), refreshToken);
  }

  public AuthResponse refreshToken(String refreshToken) {
    RefreshToken token =
        authRefreshTokenService
            .findByToken(refreshToken)
            .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ"));

    authRefreshTokenService.verifyExpiration(token);

    NhanVien nv =
        repository
            .findById(token.getUserId())
            .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

    String newToken = jwtService.generateToken(nv);

    return new AuthResponse(newToken, nv.getEmail(), nv.getVaiTro().getMaVaiTro(), refreshToken);
  }
}
