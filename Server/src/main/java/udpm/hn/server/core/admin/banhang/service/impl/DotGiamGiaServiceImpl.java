package udpm.hn.server.core.admin.banhang.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;


import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.mapper.BanHangMapper;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.DotGiamGiaGioHangService;
import udpm.hn.server.core.admin.banhang.service.LichSuHoaDonService;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DotGiamGiaServiceImpl implements DotGiamGiaGioHangService {
    ADBanHangRepository aDBanHangRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;

    SanPhamChiTietRepository sanPhamChiTietRepository;
    LichSuHoaDonService lichSuHoaDonService;
    ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;

    @Override
    public void addDotUpdateGiaGioHang(String spctId, ChiTietDotGiamGia chiTietDotGiamGia, Boolean trangThai) {
        Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(spctId);
        if (sanPhamChiTietOptional.isPresent()) {
            SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
            List<HoaDonChiTiet> hoaDonChiTietOptional = hoaDonChiTietRepository
                    .findAllByHoaDon_TrangThaiHoaDonAndHoaDon_TrangThaiAndSanPhamChiTiet(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE, sanPhamChiTiet);
            if (hoaDonChiTietOptional.size() > 0) {

                if (chiTietDotGiamGia.getDotGiamGia().getTrangThaiDotGiamGia().equals(EntityTrangThaiDotGiamGia.ONGOING)) {
                    for (HoaDonChiTiet hoaDonChiTiet : hoaDonChiTietOptional) {
//                        Boolean ktr=sanPhamChiTiet.getGiaBan() == hoaDonChiTiet.getGiaBanTruocGiam();
                        BigDecimal gia = trangThai
                                ? chiTietDotGiamGia.getGiaSauGiam()
                                : hoaDonChiTiet.getGiaBanTruocGiam();
log.info("gia {}",gia);
                        hoaDonChiTiet.setDonGia(gia);
                        hoaDonChiTiet.setThanhTien(gia.multiply(BigDecimal.valueOf(hoaDonChiTiet.getSoLuong())));
                        hoaDonChiTietRepository.saveAndFlush(hoaDonChiTiet);
                        HoaDon hd = hoaDonChiTiet.getHoaDon();
                        hd.setTongTienTruocGiam(aDBanHangRepository.sumAllTotalAmount(hd));
                        aDBanHangRepository.save(hd);
                    }
                }

            }
        }
    }

    @Override
    public void addDotUpdateGiaOSanPham(String spctId) {
        Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(spctId);

        if (sanPhamChiTietOptional.isPresent()) {
            SanPhamChiTiet spct = sanPhamChiTietOptional.get();
            BigDecimal giaMoiNhat = spct.getGiaBan(); // Khởi tạo bằng giá bán gốc

            // 1. Tìm giá sau giảm rẻ nhất (nếu sản phẩm đang có đợt giảm giá)
            List<ChiTietDotGiamGia> danhSachGiamGia = chiTietDotGiamGiaRepository
                    .findAllByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(EntityTrangThaiDotGiamGia.ONGOING, spct);

            if (danhSachGiamGia != null && !danhSachGiamGia.isEmpty()) {
                for (ChiTietDotGiamGia ctdgg : danhSachGiamGia) {
                    // Lấy giá trị sau giảm rẻ nhất để áp dụng cho khách hàng
                    if (ctdgg.getGiaSauGiam() != null && ctdgg.getGiaSauGiam().compareTo(giaMoiNhat) < 0) {
                        giaMoiNhat = ctdgg.getGiaSauGiam();
                    }
                }
            }

            // 2. Lấy TẤT CẢ các giỏ hàng (Hóa đơn TAO_MOI) đang chứa sản phẩm này
            List<HoaDonChiTiet> danhSachHoaDonChiTiet = hoaDonChiTietRepository
                    .findAllByHoaDon_TrangThaiHoaDonAndHoaDon_TrangThaiAndSanPhamChiTiet(
                            EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE, spct);

            // 3. Cập nhật lại giá cho các giỏ hàng đó
            if (danhSachHoaDonChiTiet != null && !danhSachHoaDonChiTiet.isEmpty()) {
                Set<HoaDon> hoaDonCanUpdateTotal = new HashSet<>(); // Dùng Set để tránh update trùng 1 hóa đơn nhiều lần

                for (HoaDonChiTiet hdct : danhSachHoaDonChiTiet) {
                    hdct.setDonGia(giaMoiNhat); // Cập nhật giá bán thực tế (đã giảm hoặc chưa giảm)
                    hdct.setGiaBanTruocGiam(spct.getGiaBan()); // Cập nhật lại giá gốc
                    hdct.setThanhTien(giaMoiNhat.multiply(BigDecimal.valueOf(hdct.getSoLuong())));

                    hoaDonCanUpdateTotal.add(hdct.getHoaDon());
                }

                hoaDonChiTietRepository.saveAll(danhSachHoaDonChiTiet);

                // 4. Tính lại tổng tiền của các hóa đơn bị ảnh hưởng
                hoaDonChiTietRepository.flush();
                for (HoaDon hd : hoaDonCanUpdateTotal) {
                    hd.setTongTienTruocGiam(aDBanHangRepository.sumAllTotalAmount(hd));
                    aDBanHangRepository.save(hd);
                }
            }
        }
    }
}
