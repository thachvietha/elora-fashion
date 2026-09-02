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
      nhanVien.setDiaChi("{\"detail\":\"B10 Hàng Khay\",\"province\":{\"code\":\"1\",\"name\":\"Thành phố Hà Nội\"},\"ward\":{\"code\":\"8\",\"name\":\"Phường Ngọc Hà\"}}");
      nhanVien.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
      nhanVien.setGioiTinh(EntityGioiTinh.NAM);
      nhanVien.setNgaySinh(LocalDate.of(2000, 1, 15));
      nhanVien.setCheckLogin(false);
      nhanVien.setMaNhanVien("Thudtt6");
      nhanVienRepository.save(nhanVien);


        NhanVien    nhanVien1 = new NhanVien();
      //            nhanVien.setTaiKhoan(userName);
      nhanVien1.setEmail("leduchoa@gmail.com");
      nhanVien1.setMatKhau(passwordEncoder.encode("123"));
      nhanVien1.setVaiTro(vaiTroAdmin);
      nhanVien1.setTrangThai(EntityStatus.ACTIVE);
      nhanVien1.setSoDienThoai("0983993783");
      nhanVien1.setHoVaTen("Lê Đức Hòa");
      nhanVien1.setDiaChi(
          "{\"detail\":\"B10 Hàng Khay\",\"province\":{\"code\":\"1\",\"name\":\"Thành phố Hà Nội\"},\"ward\":{\"code\":\"8\",\"name\":\"Phường Ngọc Hà\"}}");
      nhanVien1.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
      nhanVien1.setGioiTinh(EntityGioiTinh.NAM);
      nhanVien1.setNgaySinh(LocalDate.of(2000, 1, 15));
      nhanVien1.setCheckLogin(false);
      nhanVien1.setMaNhanVien("Hoald");
      nhanVienRepository.save(nhanVien1);

        NhanVien    nhanVien2 = new NhanVien();
      //            nhanVien.setTaiKhoan(userName);
      nhanVien2.setEmail("ngoviethoang@gmail.com");
      nhanVien2.setMatKhau(passwordEncoder.encode("123"));
      nhanVien2.setVaiTro(vaiTroStaff);
      nhanVien2.setTrangThai(EntityStatus.ACTIVE);
      nhanVien2.setSoDienThoai("0983783783");
      nhanVien2.setHoVaTen("Ngô Việt Hoàng");
      nhanVien2.setDiaChi(
          "{\"detail\":\"B10 Hàng Khay\",\"province\":{\"code\":\"1\",\"name\":\"Thành phố Hà Nội\"},\"ward\":{\"code\":\"8\",\"name\":\"Phường Ngọc Hà\"}}");
      nhanVien2.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
      nhanVien2.setGioiTinh(EntityGioiTinh.NAM);
      nhanVien2.setNgaySinh(LocalDate.of(2000, 1, 15));
      nhanVien2.setCheckLogin(false);
      nhanVien2.setMaNhanVien("Hoangvh");
      nhanVienRepository.save(nhanVien2);
      
    } else {
      nhanVien = taiKhoanOptional.get();
    }
  }
}
