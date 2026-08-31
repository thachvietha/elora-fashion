package udpm.hn.server.core.admin.banhang.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.service.LichSuHoaDonService;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.repository.LichSuHoaDonRepository;

import static udpm.hn.server.infrastructure.constant.Role.CUSTOMER;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LichSuHoaDonServiceImpl implements LichSuHoaDonService {
  LichSuHoaDonRepository lichSuHoaDonRepository;

  @Override
  public void luuLichSuHoaDon(HoaDon hoaDon, String hanhDong, String ghiChu) {
    LichSuHoaDon lichSu = new LichSuHoaDon();
    lichSu.setHoaDon(hoaDon);
    lichSu.setHanhDong(hanhDong);
    lichSu.setGhiChu(ghiChu);
    lichSu.setThoiGianHanhDong(java.time.LocalDateTime.now());
    try {
      UserPrincipal up =
          (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
      lichSu.setTenNguoiThucHien(up.getHoVaTen());
      boolean isCustomer =
          up.getAuthorities().stream()
              .anyMatch(
                  a ->
                      a.getAuthority()
                          .equals(CUSTOMER.name()));
      lichSu.setLoaiNguoiThucHien(
          isCustomer ? EntityLoaiNguoiThucHien.KHACH_HANG : EntityLoaiNguoiThucHien.NHAN_VIEN);
    } catch (Exception e) {
      lichSu.setLoaiNguoiThucHien(EntityLoaiNguoiThucHien.HE_THONG);
    }
    lichSuHoaDonRepository.save(lichSu);
  }
}

