package udpm.hn.server.core.admin.banhang.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.mapper.BanHangMapper;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.DotGiamGiaGioHangService;
import udpm.hn.server.core.admin.banhang.service.LichSuHoaDonService;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class DotGiamGiaServiceImpl implements DotGiamGiaGioHangService {
    ADBanHangRepository aDBanHangRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;

    SanPhamChiTietRepository sanPhamChiTietRepository;
    LichSuHoaDonService lichSuHoaDonService;
    ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;

    @Override
    public void addDotUpdateGiaGioHang(String spctId, ChiTietDotGiamGia chiTietDotGiamGia,Boolean trangThai) {
        Optional<SanPhamChiTiet>sanPhamChiTietOptional=sanPhamChiTietRepository.findById(spctId);
        if(sanPhamChiTietOptional.isPresent()){
            SanPhamChiTiet sanPhamChiTiet=sanPhamChiTietOptional.get();
            Optional<HoaDonChiTiet>hoaDonChiTietOptional=hoaDonChiTietRepository
                    .findByHoaDon_TrangThaiHoaDonAndHoaDon_TrangThaiAndSanPhamChiTiet(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE,sanPhamChiTiet);
            if(hoaDonChiTietOptional.isPresent()){
                LocalDateTime now=LocalDateTime.now();
                LocalDateTime bd=chiTietDotGiamGia.getDotGiamGia().getNgayBatDau();
                LocalDateTime kt = chiTietDotGiamGia.getDotGiamGia().getNgayKetThuc();
                if (now.compareTo(bd) >= 0 && now.compareTo(kt) <= 0) {
                    HoaDonChiTiet hoaDonChiTiet=hoaDonChiTietOptional.get();
                    hoaDonChiTiet.setDonGia(trangThai
                            ?chiTietDotGiamGia.getGiaSauGiam()
                            :chiTietDotGiamGia.getGiaTrcGiamGia());
                    hoaDonChiTiet.setThanhTien(trangThai
                            ?chiTietDotGiamGia.getGiaSauGiam()
                            :chiTietDotGiamGia.getGiaTrcGiamGia()
                            .multiply(BigDecimal.valueOf(hoaDonChiTiet.getSoLuong())));
                    hoaDonChiTietRepository.save(hoaDonChiTiet);
                    aDBanHangRepository.sumAllTotalAmount(hoaDonChiTiet.getHoaDon());
                }

            }
        }
    }
}
