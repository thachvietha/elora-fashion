//package udpm.hn.server.core.admin.banhang.scheduler;
//
//import jakarta.transaction.Transactional;
//import lombok.AccessLevel;
//import lombok.RequiredArgsConstructor;
//import lombok.experimental.FieldDefaults;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpStatus;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
//import udpm.hn.server.entity.ChiTietDotGiamGia;
//import udpm.hn.server.entity.DotGiamGia;
//import udpm.hn.server.entity.HoaDon;
//import udpm.hn.server.entity.HoaDonChiTiet;
//import udpm.hn.server.entity.SanPhamChiTiet;
//import udpm.hn.server.exception.AppException;
//import udpm.hn.server.infrastructure.constant.EntityStatus;
//import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
//import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;
//import udpm.hn.server.repository.DotGiamGiaRepository;
//import udpm.hn.server.repository.HoaDonChiTietRepository;
//import udpm.hn.server.repository.SanPhamChiTietRepository;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.Instant;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//@Service
//@RequiredArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
//@Slf4j
//public class BanHangScheduler {
//    ADBanHangRepository adBanHangRepository;
//    HoaDonChiTietRepository hoaDonChiTietRepository;
//    SanPhamChiTietRepository sanPhamChiTietRepository;
//    DotGiamGiaRepository dotGiamGiaRepository;
//    ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;
//
//
//    @Scheduled(cron = "0 50 23 * * ?")
//    @Transactional
//    public void expireOverdueGiuCho() {
//        List<HoaDon> listHoaDonCho = adBanHangRepository.findByTrangThaiHoaDonAndTrangThai(
//                EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE
//        );
//        if (listHoaDonCho.isEmpty())
//            return;
//
//        log.info("[Hết hạn  ] Tìm thấy {} hóa đơn chờ", listHoaDonCho.size());
//        Map<String, Long> slspHoaDonCho = new HashMap<>();
//        for (HoaDon hd : listHoaDonCho) {
//
//            List<HoaDonChiTiet> hoaDonChiTiets = hoaDonChiTietRepository.findByHoaDon(hd);
//            if (hoaDonChiTiets.isEmpty()) {
//                hd.setTrangThai(EntityStatus.INACTIVE);
//                adBanHangRepository.save(hd);
//            } else {
//                for (HoaDonChiTiet hdct : hoaDonChiTiets) {
//                    slspHoaDonCho.put(hdct.getSanPhamChiTiet().getId(), hdct.getSoLuong());
//                }
//                for (Map.Entry<String, Long> entry : slspHoaDonCho.entrySet()) {
//                    Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(entry.getKey());
//                    if (!sanPhamChiTietOptional.isPresent()) {
//                        throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm chi tiết");
//                    }
//                    SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
//                    sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + entry.getValue());
//                    sanPhamChiTietRepository.save(sanPhamChiTiet);
//                }
//                hd.setTrangThai(EntityStatus.INACTIVE);
//                adBanHangRepository.save(hd);
//            }
//        }
//    }
//
//    @Scheduled(fixedRate = 5000)
//    @Transactional
//    public void capNhatGiaGioHang() {
//        LocalDateTime now = LocalDateTime.now();
//
//        List<HoaDon> listHoaDonCho = adBanHangRepository
//                .findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE);
//
//        if (listHoaDonCho.isEmpty()) {
//            log.info("[CapNhatGia] Không có hóa đơn nào cần cập nhật");
//            return;
//        }
//
//        for (HoaDon hoaDon : listHoaDonCho) {
//            List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
//            if (chiTietList.isEmpty()) continue;
//
//            for (HoaDonChiTiet hdct : chiTietList) {
//                SanPhamChiTiet spct = hdct.getSanPhamChiTiet();
//
//                List<ChiTietDotGiamGia> dsActive = chiTietDotGiamGiaRepository
//                        .findActiveBySpct(spct.getId(), now);
//
//               for (ChiTietDotGiamGia chiTietDotGiamGia : dsActive) {
//                    log.info("ctdgg: {} " ,chiTietDotGiamGia.toString() );
//                }
//                BigDecimal donGiaMoi;
//
//                if (dsActive.isEmpty()) {
//                    // Hết đợt → lấy giaTruocGiam của đợt vừa hết hạn gần nhất
//                    List<ChiTietDotGiamGia> dsHetHan = chiTietDotGiamGiaRepository
//                            .findExpiredBySpct(spct.getId());
//
//                    if (dsHetHan.isEmpty()) continue; // sp này không thuộc dgg nào → bỏ qua
//                    donGiaMoi = dsHetHan.get(0).getGiaTrcGiamGia();
//                    log.info("don gia moi 1 : {} " , donGiaMoi);
//                } else if (dsActive.size() == 1) {
//                    // 1 đợt → lấy thẳng giá sau giảm
//                    donGiaMoi = dsActive.get(0).getGiaSauGiam();
//                    log.info("don gia moi 2 : {} " , donGiaMoi);
//                } else {
//                    BigDecimal bgSize = BigDecimal.valueOf(dsActive.size());
//
//                    // 1. Tính Giá gốc trung bình
//                    BigDecimal tongGiaTrcGiam = dsActive.stream()
//                            .map(ChiTietDotGiamGia::getGiaTrcGiamGia)
//                            .reduce(BigDecimal.ZERO, BigDecimal::add);
//                    BigDecimal giaGocTrungBinh = tongGiaTrcGiam.divide(bgSize, 2, RoundingMode.HALF_UP);
//
//                    // 2. Tính % giảm trung bình
//                    BigDecimal tongPhanTramGiam = dsActive.stream()
//                            .map(ct -> {
//                                BigDecimal giaTrc = ct.getGiaTrcGiamGia();
//                                BigDecimal giaSau = ct.getGiaSauGiam();
//                                if (giaTrc.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
//                                // Công thức: (Giá trước - Giá sau) / Giá trước
//                                return giaTrc.subtract(giaSau).divide(giaTrc, 4, RoundingMode.HALF_UP);
//                            })
//                            .reduce(BigDecimal.ZERO, BigDecimal::add);
//                    BigDecimal phanTramGiamTrungBinh = tongPhanTramGiam.divide(bgSize, 4, RoundingMode.HALF_UP);
//
//                    // 3. Tính số tiền được giảm (Giá gốc TB * % Giảm TB)
//                    BigDecimal tienGiam = giaGocTrungBinh.multiply(phanTramGiamTrungBinh);
//
//                    // 4. Trừ đi tiền giảm để ra đơn giá mới
//                    donGiaMoi = giaGocTrungBinh.subtract(tienGiam).setScale(0, RoundingMode.HALF_UP);
//
//                    log.info("don gia moi 3 : {} ", donGiaMoi);
//                }
//
//                hdct.setDonGia(donGiaMoi);
//                hdct.setThanhTien(donGiaMoi.multiply(BigDecimal.valueOf(hdct.getSoLuong())));
//                hoaDonChiTietRepository.save(hdct);
//            }
//
//            // Tính lại tổng tiền sau khi đã cập nhật hết chi tiết
//            BigDecimal tongTienTruocGiam = adBanHangRepository.sumAllTotalAmount(hoaDon);
//
//            hoaDon.setTongTienTruocGiam(tongTienTruocGiam);
//            adBanHangRepository.save(hoaDon);
//
//            log.info("[CapNhatGia] HĐ {} → tổng tiền: {}", hoaDon.getMaHoaDon(), tongTienTruocGiam);
//        }
//    }
//    @Scheduled(fixedRate = 20000)
//    @Transactional
//    public void capNhatGiaKhiBatDauDotGiamGia() {
//        LocalDateTime now = LocalDateTime.now();
//
//        List<HoaDon> listHoaDonCho = adBanHangRepository
//                .findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE);
//
//        if (listHoaDonCho.isEmpty()) return;
//
//        for (HoaDon hoaDon : listHoaDonCho) {
//            List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
//            if (chiTietList.isEmpty()) continue;
//
//            for (HoaDonChiTiet hdct : chiTietList) {
//                SanPhamChiTiet spct = hdct.getSanPhamChiTiet();
//
//                List<ChiTietDotGiamGia> dsActive = chiTietDotGiamGiaRepository
//                        .findActiveBySpct(spct.getId(), now);
//
//                if (dsActive.isEmpty()) continue; // chưa có đợt nào active → bỏ qua
//
//                BigDecimal donGiaMoi;
//
//                if (dsActive.size() == 1) {
//                    donGiaMoi = dsActive.get(0).getGiaSauGiam();
//                } else {
////                    // Nhiều đợt trùng → trung bình cộng
////                    BigDecimal tongGiaSauGiam = dsActive.stream()
////                            .map(ChiTietDotGiamGia::getGiaSauGiam)
////                            .reduce(BigDecimal.ZERO, BigDecimal::add);
////                    donGiaMoi = tongGiaSauGiam.divide(
////                            BigDecimal.valueOf(dsActive.size()), 0, RoundingMode.HALF_UP);
//                    BigDecimal bgSize = BigDecimal.valueOf(dsActive.size());
//
//                    // 1. Tính Giá gốc trung bình
//                    BigDecimal tongGiaTrcGiam = dsActive.stream()
//                            .map(ChiTietDotGiamGia::getGiaTrcGiamGia)
//                            .reduce(BigDecimal.ZERO, BigDecimal::add);
//                    BigDecimal giaGocTrungBinh = tongGiaTrcGiam.divide(bgSize, 2, RoundingMode.HALF_UP);
//
//                    // 2. Tính % giảm trung bình
//                    BigDecimal tongPhanTramGiam = dsActive.stream()
//                            .map(ct -> {
//                                BigDecimal giaTrc = ct.getGiaTrcGiamGia();
//                                BigDecimal giaSau = ct.getGiaSauGiam();
//                                if (giaTrc.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
//                                // Công thức: (Giá trước - Giá sau) / Giá trước
//                                return giaTrc.subtract(giaSau).divide(giaTrc, 4, RoundingMode.HALF_UP);
//                            })
//                            .reduce(BigDecimal.ZERO, BigDecimal::add);
//                    BigDecimal phanTramGiamTrungBinh = tongPhanTramGiam.divide(bgSize, 4, RoundingMode.HALF_UP);
//
//                    // 3. Tính số tiền được giảm (Giá gốc TB * % Giảm TB)
//                    BigDecimal tienGiam = giaGocTrungBinh.multiply(phanTramGiamTrungBinh);
//
//                    // 4. Trừ đi tiền giảm để ra đơn giá mới
//                    donGiaMoi = giaGocTrungBinh.subtract(tienGiam).setScale(0, RoundingMode.HALF_UP);
//                }
//
//                // Chỉ cập nhật nếu giá mới khác giá hiện tại → tránh save thừa
//                if (donGiaMoi.compareTo(hdct.getDonGia()) == 0) continue;
//
//                log.info("[BatDauDGG] SP {} | giá cũ: {} → giá mới: {}",
//                        spct.getMaSanPhamChiTiet(), hdct.getDonGia(), donGiaMoi);
//
//                hdct.setDonGia(donGiaMoi);
//                hdct.setThanhTien(donGiaMoi.multiply(BigDecimal.valueOf(hdct.getSoLuong())));
//                hoaDonChiTietRepository.save(hdct);
//            }
//
//            BigDecimal tongTienTruocGiam = adBanHangRepository.sumAllTotalAmount(hoaDon);
//            hoaDon.setTongTienTruocGiam(tongTienTruocGiam);
//            adBanHangRepository.save(hoaDon);
//
//            log.info("[BatDauDGG] HĐ {} → tổng tiền mới: {}", hoaDon.getMaHoaDon(), tongTienTruocGiam);
//        }
//    }
//}
