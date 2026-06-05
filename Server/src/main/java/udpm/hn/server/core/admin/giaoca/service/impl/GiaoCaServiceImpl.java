package udpm.hn.server.core.admin.giaoca.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.giaoca.model.request.KetCaRequest;
import udpm.hn.server.core.admin.giaoca.model.request.NhanCaRequest;
import udpm.hn.server.core.admin.giaoca.model.response.GiaoCaResponse;
import udpm.hn.server.core.admin.giaoca.service.GiaoCaService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.GiaoCa;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.repository.LichLamViecRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.HoaDonRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GiaoCaServiceImpl implements GiaoCaService {

    private final GiaoCaRepository giaoCaRepository;
    private final NhanVienRepository nhanVienRepository;
    private final HoaDonRepository hoaDonRepository;
    private final LichLamViecRepository lichLamViecRepository;

    @Override
    public ResponseObject<GiaoCaResponse> getCurrentGiaoCa(String nhanVienId) {
        Optional<GiaoCa> optionalGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);
        
        GiaoCaResponse response = new GiaoCaResponse();
        
        // Find expected tienMatBanGiao from previous shift
        Optional<GiaoCa> previousGiaoCa = giaoCaRepository.findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(EntityTrangThaiGiaoCa.DA_KET_CA);
        if (previousGiaoCa.isPresent()) {
            response.setTienMatBanGiaoCaTruoc(previousGiaoCa.get().getTienMatBanGiao() != null ? previousGiaoCa.get().getTienMatBanGiao() : BigDecimal.ZERO);
        } else {
            response.setTienMatBanGiaoCaTruoc(BigDecimal.ZERO);
        }

        if (optionalGiaoCa.isPresent()) {
            // Đang có ca DANG_LAM
            GiaoCa giaoCa = optionalGiaoCa.get();
            mapToResponse(giaoCa, response);
            calculateTemporaryRevenue(giaoCa, response);
        } else {
            // Chưa nhận ca - tìm lịch làm việc hôm nay của nhân viên này
            response.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.CHUA_NHAN);
            
            // Tìm LichLamViec của nhân viên này cho ngày hôm nay
            Optional<LichLamViec> todaySchedule = lichLamViecRepository
                    .findTodayScheduleByNhanVienId(nhanVienId, LocalDate.now());
            
            if (todaySchedule.isPresent()) {
                LichLamViec llv = todaySchedule.get();
                if (llv.getCaLam() != null) {
                    // Tính thời gian bắt đầu và kết thúc ca theo lịch phân công hôm nay
                    LocalDate today = LocalDate.now();
                    response.setThoiGianBatDauCaLichPhan(
                            LocalDateTime.of(today, llv.getCaLam().getThoiGianBatDau()));
                    response.setThoiGianKetThucCaLichPhan(
                            LocalDateTime.of(today, llv.getCaLam().getThoiGianKetThuc()));
                    response.setTenCaLam(llv.getCaLam().getTenCaLam());
                }
            }
        }
        
        return ResponseObject.successForward(response, "Lấy thông tin giao ca thành công");
    }

    @Override
    public ResponseObject<GiaoCaResponse> nhanCa(String nhanVienId, NhanCaRequest request) {
        NhanVien nhanVien = nhanVienRepository.findById(nhanVienId)
                .orElseThrow(() -> AppException.notFound("Không tìm thấy nhân viên"));

        Optional<GiaoCa> currentGiaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM);
        if (currentGiaoCa.isPresent()) {
            throw AppException.badRequest("Bạn đang có một ca làm việc chưa kết thúc!");
        }

        BigDecimal expectedTienDauCa = BigDecimal.ZERO;
        Optional<GiaoCa> previousGiaoCa = giaoCaRepository.findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(EntityTrangThaiGiaoCa.DA_KET_CA);
        if (previousGiaoCa.isPresent()) {
            expectedTienDauCa = previousGiaoCa.get().getTienMatBanGiao() != null ? previousGiaoCa.get().getTienMatBanGiao() : BigDecimal.ZERO;
        }

        if (request.getTienDauCa() == null || request.getTienDauCa().compareTo(expectedTienDauCa) != 0) {
            throw AppException.badRequest("Số tiền đầu ca không khớp với ca trước. Vui lòng kiểm tra lại két hoặc báo Quản lý.");
        }

        GiaoCa newGiaoCa = new GiaoCa();
        newGiaoCa.setNhanVien(nhanVien);
        newGiaoCa.setThoiGianNhanCa(LocalDateTime.now());
        newGiaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DANG_LAM);
        newGiaoCa.setTienDauCa(request.getTienDauCa());
        if (previousGiaoCa.isPresent()) {
            newGiaoCa.setGiaoCaTruocId(previousGiaoCa.get().getId());
        }

        giaoCaRepository.save(newGiaoCa);

        GiaoCaResponse response = new GiaoCaResponse();
        mapToResponse(newGiaoCa, response);
        response.setTienMatBanGiaoCaTruoc(expectedTienDauCa);

        return ResponseObject.successForward(response, "Nhận ca thành công");
    }

    @Override
    public ResponseObject<GiaoCaResponse> ketCa(String nhanVienId, KetCaRequest request) {
        GiaoCa giaoCa = giaoCaRepository.findByNhanVien_IdAndTrangThaiGiaoCa(nhanVienId, EntityTrangThaiGiaoCa.DANG_LAM)
                .orElseThrow(() -> AppException.badRequest("Không tìm thấy ca làm việc đang mở."));

        long pendingBills = hoaDonRepository.countPendingBillsByGiaoCaId(giaoCa.getId(), EntityTrangThaiHoaDon.TAO_MOI);
        if (pendingBills > 0) {
            throw AppException.badRequest("Không thể kết ca. Còn " + pendingBills + " hóa đơn đang chờ thanh toán.");
        }

        GiaoCaResponse tempRes = new GiaoCaResponse();
        calculateTemporaryRevenue(giaoCa, tempRes);

        BigDecimal tienMatPhatSinh = tempRes.getTongTienMat();
        BigDecimal tienHoan = tempRes.getTongTienHoan();
        
        BigDecimal tienDauCa = giaoCa.getTienDauCa() != null ? giaoCa.getTienDauCa() : BigDecimal.ZERO;
        BigDecimal tienMatHeThong = tienDauCa.add(tienMatPhatSinh).subtract(tienHoan);

        BigDecimal tienMatThucTe = request.getTienMatThucTe() != null ? request.getTienMatThucTe() : BigDecimal.ZERO;
        BigDecimal tienChenhLech = tienMatThucTe.subtract(tienMatHeThong);

        if (tienChenhLech.compareTo(BigDecimal.ZERO) != 0) {
            if (request.getGhiChuChenhLech() == null || request.getGhiChuChenhLech().trim().isEmpty()) {
                throw AppException.badRequest("Vui lòng nhập lý do chênh lệch tiền.");
            }
        }

        giaoCa.setThoiGianKetThucCa(LocalDateTime.now());
        giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
        giaoCa.setTienMatHeThong(tienMatHeThong);
        giaoCa.setTienChenhLech(tienChenhLech);
        giaoCa.setTienMatBanGiao(tienMatThucTe); // Handed over to next shift
        giaoCa.setGhiChuChenhLech(request.getGhiChuChenhLech());
        giaoCa.setGhiChu(request.getGhiChu());
        giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
        giaoCa.setTienChuyenKhoanBanGiao(tempRes.getTongTienChuyenKhoan());
        giaoCa.setSoTienHoan(tienHoan);

        giaoCaRepository.save(giaoCa);

        GiaoCaResponse response = new GiaoCaResponse();
        mapToResponse(giaoCa, response);

        return ResponseObject.successForward(response, "Kết ca thành công");
    }

    @Override
    public ResponseObject<?> forceClose(String giaoCaId) {
        GiaoCa giaoCa = giaoCaRepository.findById(giaoCaId)
                .orElseThrow(() -> AppException.notFound("Không tìm thấy ca làm việc."));
        
        if (giaoCa.getTrangThaiGiaoCa() == EntityTrangThaiGiaoCa.DA_KET_CA) {
            throw AppException.badRequest("Ca làm việc đã kết thúc.");
        }

        GiaoCaResponse tempRes = new GiaoCaResponse();
        calculateTemporaryRevenue(giaoCa, tempRes);

        BigDecimal tienMatPhatSinh = tempRes.getTongTienMat();
        BigDecimal tienHoan = tempRes.getTongTienHoan();
        
        BigDecimal tienDauCa = giaoCa.getTienDauCa() != null ? giaoCa.getTienDauCa() : BigDecimal.ZERO;
        BigDecimal tienMatHeThong = tienDauCa.add(tienMatPhatSinh).subtract(tienHoan);

        giaoCa.setThoiGianKetThucCa(LocalDateTime.now());
        giaoCa.setTrangThaiGiaoCa(EntityTrangThaiGiaoCa.DA_KET_CA);
        giaoCa.setTienMatHeThong(tienMatHeThong);
        giaoCa.setTienChenhLech(BigDecimal.ZERO);
        giaoCa.setTienMatBanGiao(tienMatHeThong); // Assume no difference for force close
        giaoCa.setGhiChu("Kết ca ép buộc bởi Admin.");
        giaoCa.setTongTien(tempRes.getDoanhThuTamTinh());
        giaoCa.setTienChuyenKhoanBanGiao(tempRes.getTongTienChuyenKhoan());
        giaoCa.setSoTienHoan(tienHoan);

        giaoCaRepository.save(giaoCa);

        return ResponseObject.successForward(null, "Kết ca ép buộc thành công.");
    }

    private void mapToResponse(GiaoCa giaoCa, GiaoCaResponse response) {
        response.setId(giaoCa.getId());
        response.setThoiGianNhanCa(giaoCa.getThoiGianNhanCa());
        response.setThoiGianKetThucCa(giaoCa.getThoiGianKetThucCa());
        response.setTienDauCa(giaoCa.getTienDauCa());
        response.setTienMatHeThong(giaoCa.getTienMatHeThong());
        response.setTienChenhLech(giaoCa.getTienChenhLech());
        response.setGhiChuChenhLech(giaoCa.getGhiChuChenhLech());
        response.setGhiChu(giaoCa.getGhiChu());
        response.setTrangThaiGiaoCa(giaoCa.getTrangThaiGiaoCa());
        if (giaoCa.getNhanVien() != null) {
            response.setNhanVienId(giaoCa.getNhanVien().getId());
            response.setHoVaTenNhanVien(giaoCa.getNhanVien().getHoVaTen());
            response.setMaNhanVien(giaoCa.getNhanVien().getMaNhanVien());
        }
    }

    private void calculateTemporaryRevenue(GiaoCa giaoCa, GiaoCaResponse response) {
        if (giaoCa.getId() == null) {
            response.setDoanhThuTamTinh(BigDecimal.ZERO);
            response.setTongTienMat(BigDecimal.ZERO);
            response.setTongTienChuyenKhoan(BigDecimal.ZERO);
            response.setTongTienHoan(BigDecimal.ZERO);
            return;
        }

        BigDecimal tongTienMat = hoaDonRepository.sumTienThanhToanByGiaoCaIdAndPhuongThuc(giaoCa.getId(), udpm.hn.server.infrastructure.constant.EntityPhuongThucThanhToan.TIEN_MAT.name());
        BigDecimal tongTienChuyenKhoan = hoaDonRepository.sumTienThanhToanByGiaoCaIdAndPhuongThuc(giaoCa.getId(), udpm.hn.server.infrastructure.constant.EntityPhuongThucThanhToan.CHUYEN_KHOAN.name());
        BigDecimal tongTienHoan = BigDecimal.ZERO; // Refund logic can be added later

        response.setTongTienMat(tongTienMat != null ? tongTienMat : BigDecimal.ZERO);
        response.setTongTienChuyenKhoan(tongTienChuyenKhoan != null ? tongTienChuyenKhoan : BigDecimal.ZERO);
        response.setTongTienHoan(tongTienHoan);
        
        BigDecimal doanhThuTamTinh = response.getTongTienMat().add(response.getTongTienChuyenKhoan()).subtract(response.getTongTienHoan());
        response.setDoanhThuTamTinh(doanhThuTamTinh);
    }

    @Override
    public udpm.hn.server.core.common.base.PageableObject<udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse> getLichSuHoatDong(udpm.hn.server.core.admin.giaoca.model.request.LichSuHoatDongRequest request) {
        org.springframework.data.domain.Pageable pageable = udpm.hn.server.utils.Helper.createPageable(request);
        
        LocalDateTime tuNgay = request.getTuNgay() != null ? LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(request.getTuNgay()), java.time.ZoneId.systemDefault()) : null;
        LocalDateTime denNgay = request.getDenNgay() != null ? LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(request.getDenNgay()), java.time.ZoneId.systemDefault()) : null;

        org.springframework.data.domain.Page<GiaoCa> page = giaoCaRepository.findLichSuHoatDong(request.getKeyword(), tuNgay, denNgay, pageable);
        
        org.springframework.data.domain.Page<udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse> responsePage = page.map(giaoCa -> {
            udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse res = new udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse();
            res.setGiaoCaId(giaoCa.getId());
            if (giaoCa.getNhanVien() != null) {
                res.setTenNhanVien(giaoCa.getNhanVien().getHoVaTen());
                res.setMaNhanVien(giaoCa.getNhanVien().getMaNhanVien());
            }
            if (giaoCa.getLichLamViec() != null && giaoCa.getLichLamViec().getCaLam() != null) {
                udpm.hn.server.entity.CaLam cl = giaoCa.getLichLamViec().getCaLam();
                res.setTenCaLam(cl.getTenCaLam());
                String timeString = String.format("%s (%s - %s)", cl.getTenCaLam(), cl.getThoiGianBatDau().toString(), cl.getThoiGianKetThuc().toString());
                res.setThoiGianCaLam(timeString);
                
                // Calculate lateness and early departure
                if (giaoCa.getThoiGianNhanCa() != null && cl.getThoiGianBatDau() != null) {
                    LocalDateTime scheduledStart = LocalDateTime.of(giaoCa.getThoiGianNhanCa().toLocalDate(), cl.getThoiGianBatDau());
                    long lateMinutes = java.time.Duration.between(scheduledStart, giaoCa.getThoiGianNhanCa()).toMinutes();
                    res.setSoPhutDiMuon(lateMinutes > 0 ? (int) lateMinutes : 0);
                }
                if (giaoCa.getThoiGianKetThucCa() != null && cl.getThoiGianKetThuc() != null) {
                    LocalDateTime scheduledEnd = LocalDateTime.of(giaoCa.getThoiGianKetThucCa().toLocalDate(), cl.getThoiGianKetThuc());
                    long earlyMinutes = java.time.Duration.between(giaoCa.getThoiGianKetThucCa(), scheduledEnd).toMinutes();
                    res.setSoPhutRaSom(earlyMinutes > 0 ? (int) earlyMinutes : 0);
                }
            } else {
                res.setTenCaLam("Ca Tự Do");
                res.setThoiGianCaLam("Ca Tự Do");
            }
            
            res.setThoiGianVaoCa(giaoCa.getThoiGianNhanCa());
            res.setThoiGianRaCa(giaoCa.getThoiGianKetThucCa());
            
            // Re-calculate or use stored revenue
            // Since tongTien is doanhThuTamTinh
            GiaoCaResponse tempRes = new GiaoCaResponse();
            calculateTemporaryRevenue(giaoCa, tempRes);
            
            res.setTongDoanhThu(tempRes.getDoanhThuTamTinh());
            res.setTienMat(tempRes.getTongTienMat());
            res.setTienChuyenKhoan(tempRes.getTongTienChuyenKhoan());
            
            res.setTrangThai(giaoCa.getTrangThaiGiaoCa());
            res.setGhiChu(giaoCa.getGhiChu());
            
            return res;
        });

        return new udpm.hn.server.core.common.base.PageableObject<>(responsePage);
    }
}
