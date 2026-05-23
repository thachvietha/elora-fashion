package udpm.hn.server.infrastructure.config.database;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.VaiTro;
import udpm.hn.server.infrastructure.config.database.repository.DBVaiTroRepository;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.Role;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.utils.Helper;

@Component
@RequiredArgsConstructor
public class DBGenerator {
  @Value("${db.generator.is-generated}")
  private String isGenerated;

  @Value("${db.generator.user-email}")
  private String userEmail;

  @Value("${db.generator.user-password}")
  private String userPassword;

  @Value("${db.generator.user-name}")
  private String userName;

  @Value("${db.generator.user-phone}")
  private String userPhone;

  private final DBVaiTroRepository vaiTroRepository;

  private final NhanVienRepository nhanVienRepository;

  private final PasswordEncoder passwordEncoder;

  @PostConstruct
  public void init() {
    if ("true".equals(isGenerated)) {

      generateData();
    }
  }

  private void generateData() {
    Optional<VaiTro> vaiTroAdminOptional = vaiTroRepository.findByMaVaiTro("ADMIN");
    VaiTro vaiTroAdmin;
    Optional<VaiTro> vaiTroStaffOptional = vaiTroRepository.findByMaVaiTro("STAFF");
    VaiTro vaiTroStaff;

    if (vaiTroAdminOptional.isEmpty()) {
      vaiTroAdmin = new VaiTro();
      vaiTroAdmin.setMaVaiTro(Role.ADMIN.name());
      vaiTroAdmin.setTenVaiTro("Quản lý");
      vaiTroAdmin.setTrangThai(EntityStatus.ACTIVE);
      vaiTroRepository.save(vaiTroAdmin);

    } else {
      vaiTroAdmin = vaiTroAdminOptional.get();
    }
    if (vaiTroStaffOptional.isEmpty()) {
      vaiTroStaff = new VaiTro();
      vaiTroStaff.setMaVaiTro(Role.STAFF.name());
      vaiTroStaff.setTenVaiTro("Nhân viên");
      vaiTroStaff.setTrangThai(EntityStatus.ACTIVE);
      vaiTroRepository.save(vaiTroStaff);
    } else {
      vaiTroStaff = vaiTroStaffOptional.get();
    }

    Optional<NhanVien> taiKhoanOptional = nhanVienRepository.findByEmail(userEmail);
    NhanVien nhanVien;

    if (taiKhoanOptional.isEmpty()) {
      nhanVien = new NhanVien();
      //            nhanVien.setTaiKhoan(userName);
      nhanVien.setEmail(userEmail);
      nhanVien.setMatKhau(passwordEncoder.encode(userPassword));
      nhanVien.setVaiTro(vaiTroAdmin);
      nhanVien.setTrangThai(EntityStatus.ACTIVE);
      nhanVien.setSoDienThoai(userPhone);
      nhanVien.setHoVaTen(userName);
      nhanVien.setDiaChi(
          "{\"detail\":\"Số 10 TDH\",\"province\":{\"code\":\"24\",\"name\":\"Tỉnh Bắc Ninh\"},\"ward\":{\"code\":\"07462\",\"name\":\"Xã Bảo Đài\"}}");
      nhanVien.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
      nhanVien.setGioiTinh(EntityGioiTinh.NAM);
      nhanVien.setNgaySinh(LocalDate.of(2000, 1, 15));
      nhanVien.setCccd("012345678900");
      nhanVien.setMaNhanVien("Hoangnv");
      nhanVienRepository.save(nhanVien);
    } else {
      nhanVien = taiKhoanOptional.get();
    }
  }
}
