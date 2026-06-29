package udpm.hn.server.core.admin.banhang.scheduler;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;
import udpm.hn.server.repository.DotGiamGiaRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class BanHangScheduler {
    ADBanHangRepository adBanHangRepository;
    HoaDonChiTietRepository hoaDonChiTietRepository;
    SanPhamChiTietRepository sanPhamChiTietRepository;
    DotGiamGiaRepository dotGiamGiaRepository;
    ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;


    @Scheduled(cron = "0 50 23 * * ?")
    @Transactional
    public void expireOverdueGiuCho() {
        List<HoaDon> listHoaDonCho = adBanHangRepository.findByTrangThaiHoaDonAndTrangThai(
                EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE
        );
        if (listHoaDonCho.isEmpty())
            return;

        log.info("[Hết hạn  ] Tìm thấy {} hóa đơn chờ", listHoaDonCho.size());
        Map<String, Long> slspHoaDonCho = new HashMap<>();
        for (HoaDon hd : listHoaDonCho) {

            List<HoaDonChiTiet> hoaDonChiTiets = hoaDonChiTietRepository.findByHoaDon(hd);
            if (hoaDonChiTiets.isEmpty()) {
                hd.setTrangThai(EntityStatus.INACTIVE);
                adBanHangRepository.save(hd);
            } else {
                for (HoaDonChiTiet hdct : hoaDonChiTiets) {
                    slspHoaDonCho.put(hdct.getSanPhamChiTiet().getId(), hdct.getSoLuong());
                }
                for (Map.Entry<String, Long> entry : slspHoaDonCho.entrySet()) {
                    Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository.findById(entry.getKey());
                    if (!sanPhamChiTietOptional.isPresent()) {
                        throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm chi tiết");
                    }
                    SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
                    sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + entry.getValue());
                    sanPhamChiTietRepository.save(sanPhamChiTiet);
                }
                hd.setTrangThai(EntityStatus.INACTIVE);
                adBanHangRepository.save(hd);
            }
        }
    }

//    @Scheduled(fixedRate = 7000)
//    @Transactional
//    public void dongBoGiaGioHangThoiGianThuc() {
//        LocalDateTime now = LocalDateTime.now();
//
//        // Lấy tất cả Hóa Đơn đang ở trạng thái TẠO_MỚI (Giỏ hàng)
//        List<HoaDon> listHoaDonCho = adBanHangRepository
//                .findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE);
//
//        if (listHoaDonCho.isEmpty()) return;
//
//        for (HoaDon hoaDon : listHoaDonCho) {
//            List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
//            if (chiTietList.isEmpty()) continue;
//
//            boolean isUpdated = false;
//
//            for (HoaDonChiTiet hdct : chiTietList) {
//                SanPhamChiTiet spct = hdct.getSanPhamChiTiet();
//
//                // Lấy giá gốc đã lưu sẵn trong HoaDonChiTiet như bạn nói (phòng hờ null thì lấy của spct)
//                BigDecimal giaGoc = hdct.getGiaBanTruocGiam() != null ? hdct.getGiaBanTruocGiam() : spct.getGiaBan();
//
//                // Lấy các đợt giảm giá đang diễn ra cho sản phẩm này
//                List<ChiTietDotGiamGia> dsActive = chiTietDotGiamGiaRepository
//                        .findActiveBySpct(spct.getId(), now);
//
//                BigDecimal donGiaMoi;
//
//                if (dsActive.isEmpty()) {
//                    // 1. Nếu KHÔNG CÓ đợt giảm giá nào (hoặc đợt giảm giá vừa kết thúc) -> Khôi phục về giá gốc
//                    donGiaMoi = giaGoc;
//                } else if (dsActive.size() == 1) {
//                    // 2. Nếu CÓ 1 đợt giảm giá -> Lấy thẳng giá sau giảm đã tính sẵn
//                    donGiaMoi = dsActive.get(0).getGiaSauGiam();
//                } else {
//                    // 3. Nếu TRÙNG nhiều đợt giảm giá -> Tính trung bình % giảm
//                    BigDecimal tongPhanTramGiam = dsActive.stream()
//                            .map(ct -> ct.getDotGiamGia().getGiaTriGiamGia())
//                            .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//                    BigDecimal phanTramGiamTB = tongPhanTramGiam.divide(BigDecimal.valueOf(dsActive.size()), 2, RoundingMode.HALF_UP);
//
//                    // donGiaMoi = giaGoc * (100 - phanTramGiamTB) / 100
//                    donGiaMoi = giaGoc.multiply(
//                            BigDecimal.valueOf(100).subtract(phanTramGiamTB)
//                    ).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
//                }
//
//                // Chỉ lưu xuống Database và ghi Log nếu giá thực sự có sự thay đổi
//                if (donGiaMoi.compareTo(hdct.getDonGia()) != 0) {
//                    log.info("[Đồng bộ Giỏ Hàng] SP {} | Giá cũ: {} → Giá mới: {}",
//                            spct.getMaSanPhamChiTiet(), hdct.getDonGia(), donGiaMoi);
//
//                    hdct.setDonGia(donGiaMoi);
//                    hdct.setThanhTien(donGiaMoi.multiply(BigDecimal.valueOf(hdct.getSoLuong())));
//                    hoaDonChiTietRepository.save(hdct);
//                    isUpdated = true;
//                }
//            }
//
//            // Nếu trong hóa đơn có ít nhất 1 sản phẩm bị đổi giá, ta mới tính lại tổng tiền hóa đơn
//            if (isUpdated) {
//                BigDecimal tongTienMoi = adBanHangRepository.sumAllTotalAmount(hoaDon);
//                hoaDon.setTongTienTruocGiam(tongTienMoi); // Bạn đang lưu tổng tiền vào trường này
//                adBanHangRepository.save(hoaDon);
//
//                log.info("[Cập nhật Tổng Hóa Đơn] HĐ {} → Tổng tiền mới: {}", hoaDon.getMaHoaDon(), tongTienMoi);
//            }
//        }
//    }

    @Scheduled(fixedRate = 2000)
    @Transactional
    public void dongBoGiaGioHangThoiGianThuc() {

        log.info("=== [SCHEDULER] Đang quét đồng bộ giá giỏ hàng... ===");

        LocalDateTime now = LocalDateTime.now();


        List<HoaDon> listHoaDonCho = adBanHangRepository
                .findByTrangThaiHoaDonAndTrangThai(EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE);

        if (listHoaDonCho.isEmpty()) {
            log.info("[SCHEDULER] Không tìm thấy Hóa Đơn TẠO_MỚI nào, bỏ qua.");
            return;
        }

        log.info("[SCHEDULER] Tìm thấy {} giỏ hàng cần kiểm tra.", listHoaDonCho.size());

        for (HoaDon hoaDon : listHoaDonCho) {
            List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
            if (chiTietList.isEmpty()) continue;

            boolean isUpdated = false;

            for (HoaDonChiTiet hdct : chiTietList) {
                SanPhamChiTiet spct = hdct.getSanPhamChiTiet();

                BigDecimal giaGoc = hdct.getGiaBanTruocGiam() != null ? hdct.getGiaBanTruocGiam() : spct.getGiaBan();


                List<ChiTietDotGiamGia> dsActive = chiTietDotGiamGiaRepository
                        .findActiveBySpct(spct.getId(), now);

                BigDecimal donGiaMoi;

                if (dsActive.isEmpty()) {

                    donGiaMoi = giaGoc;
                } else {

                    BigDecimal tongPhanTramGiam = dsActive.stream()
                            .map(ct -> ct.getDotGiamGia().getGiaTriGiamGia())
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal phanTramGiamTB = tongPhanTramGiam.divide(BigDecimal.valueOf(dsActive.size()), 2, RoundingMode.HALF_UP);


                    donGiaMoi = giaGoc.multiply(
                            BigDecimal.valueOf(100).subtract(phanTramGiamTB)
                    ).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
                }


                if (donGiaMoi.compareTo(hdct.getDonGia()) != 0) {
                    log.info("[Đồng bộ Giỏ Hàng] ĐÃ UPDATE SP {} | Giá cũ: {} → Giá mới: {}",
                            spct.getMaSanPhamChiTiet(), hdct.getDonGia(), donGiaMoi);

                    hdct.setDonGia(donGiaMoi);
                    hdct.setThanhTien(donGiaMoi.multiply(BigDecimal.valueOf(hdct.getSoLuong())));
                    hoaDonChiTietRepository.save(hdct);
                    isUpdated = true;
                }
            }

            if (isUpdated) {
                hoaDonChiTietRepository.flush();
                BigDecimal tongTienMoi = adBanHangRepository.sumAllTotalAmount(hoaDon);
                hoaDon.setTongTienTruocGiam(tongTienMoi);
                adBanHangRepository.save(hoaDon);

                log.info("[Cập nhật Tổng Hóa Đơn] HĐ {} → Tổng tiền mới: {}", hoaDon.getMaHoaDon(), tongTienMoi);
            }
        }
    }
}
