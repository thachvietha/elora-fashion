package udpm.hn.server.core.admin.dotgiamgia.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.banhang.service.DotGiamGiaGioHangService;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADAddChiTietDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADCreateDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADUpdateDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.response.ADChiTietDotGiamGiaResponse;
import udpm.hn.server.core.admin.dotgiamgia.dto.response.ADDotGiamGiaDetailResponse;
import udpm.hn.server.core.admin.dotgiamgia.dto.response.ADDotGiamGiaResponse;
import udpm.hn.server.core.admin.dotgiamgia.repository.ADChiTietDotGiamGiaRepository;
import udpm.hn.server.core.admin.dotgiamgia.repository.ADSanPhamDotGiamGiaRepository;
import udpm.hn.server.core.admin.dotgiamgia.repository.ADSanPhamChiTietDotGiamGiaRepository;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchSanPhamTrongDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchSanPhamChiTietTrongDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.response.ADSanPhamTrongDotGiamGiaResponse;
import udpm.hn.server.core.admin.dotgiamgia.dto.response.ADSanPhamChiTietTrongDotGiamGiaResponse;
import java.util.Collections;
import java.util.stream.Collectors;
import udpm.hn.server.core.admin.dotgiamgia.repository.ADDotGiamGiaRepository;
import udpm.hn.server.core.admin.dotgiamgia.service.ADDotGiamGiaService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import udpm.hn.server.repository.SanPhamChiTietRepository;
import udpm.hn.server.repository.MauSacRepository;
import udpm.hn.server.repository.KichThuocRepository;
import udpm.hn.server.repository.HinhAnhRepository;
import udpm.hn.server.entity.HinhAnh;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import udpm.hn.server.utils.Helper;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ADDotGiamGiaServiceImpl implements ADDotGiamGiaService {

    private final ADDotGiamGiaRepository dotGiamGiaRepository;
    private final ADChiTietDotGiamGiaRepository chiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final ADSanPhamDotGiamGiaRepository sanPhamRepository;
    private final ADSanPhamChiTietDotGiamGiaRepository sanPhamChiTietRepo;
    private final MauSacRepository mauSacRepository;
    private final KichThuocRepository kichThuocRepository;
    private final HinhAnhRepository hinhAnhRepository;
private  final DotGiamGiaGioHangService dotGiamGiaGioHangService;
    @Override
    public ResponseObject<?> layTatCa(ADSearchDotGiamGiaRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        if (request.getSortBy() == null || request.getSortBy().isEmpty() || "id".equals(request.getSortBy())) {
            request.setSortBy("ngayTao");
        }

        Pageable pageable = Helper.createPageable(request, "ngayTao");
        Page<DotGiamGia> dotGiamGiaPage = dotGiamGiaRepository.search(
                pageable,
                request.getKeyword(),
                request.getNgayBatDau(),
                request.getNgayKetThuc(),
                request.getTrangThai());

        List<ADDotGiamGiaResponse> responses = new ArrayList<>();
        List<DotGiamGia> dotGiamGias = dotGiamGiaPage.getContent();
        for (DotGiamGia dgg : dotGiamGias) {
            responses.add(chuyenSangResponse(dgg));
        }

        Page<ADDotGiamGiaResponse> responsePage = new PageImpl<>(
                responses,
                pageable,
                dotGiamGiaPage.getTotalElements());

        return new ResponseObject<>(
                PageableObject.of(responsePage),
                HttpStatus.OK,
                "Lấy danh sách đợt giảm giá thành công");
    }

    @Override
    public ResponseObject<?> timTheoId(String id) {
        DotGiamGia dgg = dotGiamGiaRepository.findDetailById(id);
        if (dgg == null) {
            return ResponseObject.errorForward("Không tìm thấy đợt giảm giá", HttpStatus.NOT_FOUND);
        }
        return ResponseObject.successForward(chuyenSangDetailResponse(dgg), "Tìm thấy đợt giảm giá");
    }

    @Override
    public ResponseObject<?> taoDotGiamGia(ADCreateDotGiamGiaRequest request) {
        LocalDateTime ngayBatDau = request.getNgayBatDau();
        LocalDateTime ngayKetThuc = request.getNgayKetThuc();

        String validationError = validateDuLieuTao(request, ngayBatDau, ngayKetThuc);
        if (validationError != null) {
            return ResponseObject.errorForward(validationError, HttpStatus.BAD_REQUEST);
        }

        DotGiamGia dgg = new DotGiamGia();
        dgg.setTenDotGiamGia(request.getTenDotGiamGia());
        if (request.getMaDotGiamGia() != null && !request.getMaDotGiamGia().trim().isEmpty()) {
            dgg.setMaDotGiamGia(request.getMaDotGiamGia().trim());
        }
        dgg.setGiaTriGiamGia(request.getGiaTriGiamGia());
        dgg.setNgayBatDau(ngayBatDau);
        dgg.setNgayKetThuc(ngayKetThuc);
        dgg.setMoTa(request.getMoTa());

        dgg.setTrangThai(EntityStatus.ACTIVE);
        dgg.setTrangThaiDotGiamGia(xacDinhTrangThaiNghiepVu(ngayBatDau, ngayKetThuc));

        DotGiamGia saved = dotGiamGiaRepository.save(dgg);

        if (request.getSanPhamChiTietIds() != null && !request.getSanPhamChiTietIds().isEmpty()) {
            for (String spctId : request.getSanPhamChiTietIds()) {
                SanPhamChiTiet spct = sanPhamChiTietRepository.findById(spctId).orElse(null);
                if (spct != null) {
                    ChiTietDotGiamGia ctdgg = new ChiTietDotGiamGia();
                    ctdgg.setDotGiamGia(saved);
                    ctdgg.setSanPhamChiTiet(spct);
                    ctdgg.setSoLuongApDung(spct.getSoLuong() != null ? Long.valueOf(spct.getSoLuong()) : 0L);
                    ganGiaTruocVaSauGiam(ctdgg, saved, spct, null);
                    ctdgg.setTrangThai(EntityStatus.ACTIVE);
                    chiTietRepository.save(ctdgg);
                    dotGiamGiaGioHangService.addDotUpdateGiaGioHang(spctId,ctdgg,true);
                }
            }
        }

        return ResponseObject.successForward(saved.getId(), "Tạo đợt giảm giá thành công");
    }

    @Override
    public ResponseObject<?> capNhatDotGiamGia(String id, ADUpdateDotGiamGiaRequest request) {
        DotGiamGia dgg = dotGiamGiaRepository.findById(id).orElse(null);
        if (dgg == null) {
            return ResponseObject.errorForward("Không tìm thấy đợt giảm giá", HttpStatus.NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime ngayBatDau = request.getNgayBatDau();
        LocalDateTime ngayKetThuc = request.getNgayKetThuc();

        String deletedOrFinishedError = validateChuaKetThucVaChuaBiXoa(dgg, now);
        if (deletedOrFinishedError != null) {
            return ResponseObject.errorForward(deletedOrFinishedError, HttpStatus.BAD_REQUEST);
        }

        String validationError = validateDuLieuCapNhat(request, dgg, now, ngayBatDau, ngayKetThuc);
        if (validationError != null) {
            return ResponseObject.errorForward(validationError, HttpStatus.BAD_REQUEST);
        }

        if (request.getMaDotGiamGia() != null && !request.getMaDotGiamGia().trim().isEmpty()) {
            dgg.setMaDotGiamGia(request.getMaDotGiamGia().trim());
        }

        if (dgg.getNgayBatDau().isAfter(now)) {
            dgg.setTenDotGiamGia(request.getTenDotGiamGia());
            dgg.setGiaTriGiamGia(request.getGiaTriGiamGia());
            dgg.setNgayBatDau(ngayBatDau);
            dgg.setNgayKetThuc(ngayKetThuc);
        } else {
            dgg.setTenDotGiamGia(request.getTenDotGiamGia());
            dgg.setGiaTriGiamGia(request.getGiaTriGiamGia());
            dgg.setNgayKetThuc(ngayKetThuc);
        }

        dgg.setMoTa(request.getMoTa());
        dgg.setTrangThai(EntityStatus.ACTIVE);
        dgg.setTrangThaiDotGiamGia(xacDinhTrangThaiNghiepVu(dgg.getNgayBatDau(), dgg.getNgayKetThuc()));

        dotGiamGiaRepository.save(dgg);

        if (request.getSanPhamChiTietIds() != null) {
            List<ChiTietDotGiamGia> existingChiTiets = chiTietRepository.findByDotGiamGiaId(id);
            List<String> existingSpctIds = existingChiTiets.stream()
                    .map(ct -> ct.getSanPhamChiTiet().getId())
                    .toList();

            List<String> newSpctIds = request.getSanPhamChiTietIds();

            for (ChiTietDotGiamGia ct : existingChiTiets) {
                if (!newSpctIds.contains(ct.getSanPhamChiTiet().getId())) {
                    dotGiamGiaGioHangService.addDotUpdateGiaGioHang(ct.getSanPhamChiTiet().getId(),ct,false);
                    chiTietRepository.delete(ct);
                }
            }

            for (String spctId : newSpctIds) {
                if (!existingSpctIds.contains(spctId)) {
                    SanPhamChiTiet spct = sanPhamChiTietRepository.findById(spctId).orElse(null);
                    if (spct != null) {
                        ChiTietDotGiamGia ctdgg = new ChiTietDotGiamGia();
                        ctdgg.setDotGiamGia(dgg);
                        ctdgg.setSanPhamChiTiet(spct);
                        ctdgg.setSoLuongApDung(spct.getSoLuong() != null ? Long.valueOf(spct.getSoLuong()) : 0L);
                        ganGiaTruocVaSauGiam(ctdgg, dgg, spct, null);
                        ctdgg.setTrangThai(EntityStatus.ACTIVE);
                        chiTietRepository.save(ctdgg);
                        dotGiamGiaGioHangService.addDotUpdateGiaGioHang(spctId,ctdgg,true);
                    }
                }
            }
        }

        return ResponseObject.successForward(null, "Cập nhật đợt giảm giá thành công");
    }

    @Override
    public ResponseObject<?> xoaMemDotGiamGia(String id) {
        DotGiamGia dgg = dotGiamGiaRepository.findById(id).orElse(null);
        if (dgg == null) {
            return ResponseObject.errorForward("Không tìm thấy đợt giảm giá", HttpStatus.NOT_FOUND);
        }

        // Soft delete
        dgg.setTrangThai(EntityStatus.INACTIVE);
        dgg.setTrangThaiDotGiamGia(EntityTrangThaiDotGiamGia.CANCELLED);
        dotGiamGiaRepository.save(dgg);

        List<ChiTietDotGiamGia> chiTiets = chiTietRepository.findByDotGiamGiaId(id);
        for (ChiTietDotGiamGia chiTiet : chiTiets) {
            chiTiet.setTrangThai(EntityStatus.INACTIVE);
        }
        chiTietRepository.saveAll(chiTiets);
        return ResponseObject.successForward(null, "Xóa đợt giảm giá thành công");
    }

    @Override
    public ResponseObject<?> thayDoiTrangThai(String id, EntityStatus status) {
        DotGiamGia dgg = dotGiamGiaRepository.findById(id).orElse(null);
        if (dgg == null) {
            return ResponseObject.errorForward("Không tìm thấy đợt giảm giá", org.springframework.http.HttpStatus.NOT_FOUND);
        }
        Boolean trangThaiDeCapNhatGiaGioHang;
        dgg.setTrangThai(status);
        if (status == EntityStatus.INACTIVE) {
            trangThaiDeCapNhatGiaGioHang=false;
            dgg.setTrangThaiDotGiamGia(EntityTrangThaiDotGiamGia.CANCELLED);
        } else {
            dgg.setTrangThaiDotGiamGia(xacDinhTrangThaiNghiepVu(dgg.getNgayBatDau(), dgg.getNgayKetThuc()));
            trangThaiDeCapNhatGiaGioHang=true;
        }
        dotGiamGiaRepository.save(dgg);

        List<ChiTietDotGiamGia> chiTiets = chiTietRepository.findByDotGiamGiaId(id);
        for (ChiTietDotGiamGia chiTiet : chiTiets) {
       dotGiamGiaGioHangService.addDotUpdateGiaGioHang(chiTiet.getSanPhamChiTiet().getId(),chiTiet,trangThaiDeCapNhatGiaGioHang);
            chiTiet.setTrangThai(status);

        }
        chiTietRepository.saveAll(chiTiets);
        return ResponseObject.successForward(null, "Thay đổi trạng thái đợt giảm giá thành công");
    }

    @Override
    public ResponseObject<?> themChiTietDotGiamGia(String dotGiamGiaId, ADAddChiTietDotGiamGiaRequest request) {
        DotGiamGia dgg = dotGiamGiaRepository.findById(dotGiamGiaId).orElse(null);
        if (dgg == null) {
            return ResponseObject.errorForward("Không tìm thấy đợt giảm giá", HttpStatus.NOT_FOUND);
        }

        LocalDateTime now = LocalDateTime.now();
        String deletedOrFinishedError = validateChuaKetThucVaChuaBiXoa(dgg, now);
        if (deletedOrFinishedError != null) {
            return ResponseObject.errorForward(deletedOrFinishedError, HttpStatus.BAD_REQUEST);
        }

        SanPhamChiTiet spct = sanPhamChiTietRepository.findById(request.getSanPhamChiTietId()).orElse(null);
        if (spct == null) {
            return ResponseObject.errorForward("Không tìm thấy sản phẩm chi tiết", HttpStatus.NOT_FOUND);
        }

        // Check if product is already in this discount
        ChiTietDotGiamGia existing = chiTietRepository.findByDotGiamGiaIdAndSanPhamChiTietId(
                dotGiamGiaId, request.getSanPhamChiTietId());
        if (existing != null) {
            return ResponseObject.errorForward("Sản phẩm này đã tồn tại trong đợt giảm giá", HttpStatus.BAD_REQUEST);
        }

        String validationError = validateDuLieuChiTiet(request, dgg, spct);
        if (validationError != null) {
            return ResponseObject.errorForward(validationError, HttpStatus.BAD_REQUEST);
        }

        ChiTietDotGiamGia ctdgg = new ChiTietDotGiamGia();
        ctdgg.setDotGiamGia(dgg);
        ctdgg.setSanPhamChiTiet(spct);
        ctdgg.setSoLuongApDung(request.getSoLuongApDung());
        ganGiaTruocVaSauGiam(ctdgg, dgg, spct, request.getGiaTriGiamRieng());
        ctdgg.setGhiChu(request.getGhiChu());
        ctdgg.setTrangThai(EntityStatus.ACTIVE);

        chiTietRepository.save(ctdgg);
        return ResponseObject.successForward(null, "Thêm chi tiết đợt giảm giá thành công");
    }

    @Override
    public ResponseObject<?> xoaMemChiTietDotGiamGia(String chiTietId) {
        ChiTietDotGiamGia ctdgg = chiTietRepository.findById(chiTietId).orElse(null);
        if (ctdgg == null) {
            return ResponseObject.errorForward("Không tìm thấy chi tiết đợt giảm giá", HttpStatus.NOT_FOUND);
        }

        String deletedOrFinishedError = validateChuaKetThucVaChuaBiXoa(ctdgg.getDotGiamGia(), LocalDateTime.now());
        if (deletedOrFinishedError != null) {
            return ResponseObject.errorForward(deletedOrFinishedError, HttpStatus.BAD_REQUEST);
        }

        chiTietRepository.delete(ctdgg);
        return ResponseObject.successForward(null, "Đã xóa sản phẩm khỏi đợt giảm giá");
    }

    @Override
    public ResponseObject<?> capNhatChiTietDotGiamGia(String chiTietId, ADAddChiTietDotGiamGiaRequest request) {
        ChiTietDotGiamGia ctdgg = chiTietRepository.findById(chiTietId).orElse(null);
        if (ctdgg == null) {
            return ResponseObject.errorForward("Không tìm thấy chi tiết đợt giảm giá", HttpStatus.NOT_FOUND);
        }

        SanPhamChiTiet spct = ctdgg.getSanPhamChiTiet();
        String deletedOrFinishedError = validateChuaKetThucVaChuaBiXoa(ctdgg.getDotGiamGia(), LocalDateTime.now());
        if (deletedOrFinishedError != null) {
            return ResponseObject.errorForward(deletedOrFinishedError, HttpStatus.BAD_REQUEST);
        }

        String validationError = validateDuLieuChiTiet(request, ctdgg.getDotGiamGia(), spct);
        if (validationError != null) {
            return ResponseObject.errorForward(validationError, HttpStatus.BAD_REQUEST);
        }

        ctdgg.setSoLuongApDung(request.getSoLuongApDung());
        ganGiaTruocVaSauGiam(ctdgg, ctdgg.getDotGiamGia(), spct, request.getGiaTriGiamRieng());
        ctdgg.setGhiChu(request.getGhiChu());

        chiTietRepository.save(ctdgg);
        return ResponseObject.successForward(null, "Cập nhật chi tiết đợt giảm giá thành công");
    }

    @Override
    public void xoaMemTatCaDotGiamGiaHetHan() {
        LocalDateTime now = LocalDateTime.now();
        List<DotGiamGia> expiredDiscounts = dotGiamGiaRepository.findDiscountsToExpire(now);

        for (DotGiamGia dgg : expiredDiscounts) {
            dgg.setTrangThai(EntityStatus.INACTIVE);
            dgg.setTrangThaiDotGiamGia(EntityTrangThaiDotGiamGia.EXPIRED);
            dotGiamGiaRepository.save(dgg);

            List<ChiTietDotGiamGia> chiTiets = chiTietRepository.findByDotGiamGiaId(dgg.getId());
            for (ChiTietDotGiamGia chiTiet : chiTiets) {
                chiTiet.setTrangThai(EntityStatus.INACTIVE);
            }
            chiTietRepository.saveAll(chiTiets);
        }
    }

    @Override
    public void tuDongCapNhatTrangThai() {
        LocalDateTime now = LocalDateTime.now();

        List<DotGiamGia> startingDiscounts = dotGiamGiaRepository.findDiscountsToStart(now);
        for (DotGiamGia dgg : startingDiscounts) {
            dgg.setTrangThai(EntityStatus.ACTIVE);
            dgg.setTrangThaiDotGiamGia(EntityTrangThaiDotGiamGia.ONGOING);
            dotGiamGiaRepository.save(dgg);

            List<ChiTietDotGiamGia> chiTiets = chiTietRepository.findByDotGiamGiaId(dgg.getId());
            for (ChiTietDotGiamGia chiTiet : chiTiets) {
                chiTiet.setTrangThai(EntityStatus.ACTIVE);
                dotGiamGiaGioHangService.addDotUpdateGiaGioHang(
                        chiTiet.getSanPhamChiTiet().getId(),
                        chiTiet,
                        true
                );
            }
            chiTietRepository.saveAll(chiTiets);
        }

        List<DotGiamGia> expiredDiscounts = dotGiamGiaRepository.findDiscountsToExpire(now);
        for (DotGiamGia dgg : expiredDiscounts) {
            dgg.setTrangThai(EntityStatus.INACTIVE);
            dgg.setTrangThaiDotGiamGia(EntityTrangThaiDotGiamGia.EXPIRED);
            dotGiamGiaRepository.save(dgg);

            List<ChiTietDotGiamGia> chiTiets = chiTietRepository.findByDotGiamGiaId(dgg.getId());
            for (ChiTietDotGiamGia chiTiet : chiTiets) {
                dotGiamGiaGioHangService.addDotUpdateGiaGioHang(
                        chiTiet.getSanPhamChiTiet().getId(),
                        chiTiet,
                        false
                );
                chiTiet.setTrangThai(EntityStatus.INACTIVE);
            }
            chiTietRepository.saveAll(chiTiets);
        }
    }

    private String validateDuLieuTao(ADCreateDotGiamGiaRequest request,
                                     LocalDateTime ngayBatDau,
                                     LocalDateTime ngayKetThuc) {
        if (ngayBatDau == null || ngayKetThuc == null) {
            return "Ngày bắt đầu và ngày kết thúc không được để trống";
        }
        if (!ngayBatDau.isBefore(ngayKetThuc)) {
            return "Ngày bắt đầu phải nhỏ hơn ngày kết thúc";
        }

        if (request.getGiaTriGiamGia() == null || request.getGiaTriGiamGia().compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá trị giảm phải > 0";
        }

        if (request.getGiaTriGiamGia().compareTo(BigDecimal.valueOf(100)) > 0) {
            return "Giá trị giảm không được lớn hơn 100%";
        }

        LocalDateTime now = LocalDateTime.now();
        if (ngayBatDau.isBefore(now.minusMinutes(1))) {
            return "Thời gian bắt đầu không được nhỏ hơn thời gian hiện tại";
        }
        if (ngayKetThuc.isBefore(now)) {
            return "Thời gian kết thúc không được nhỏ hơn thời gian hiện tại";
        }
        if (ngayBatDau.getHour() == 0) {
            return "Không được chọn giờ bắt đầu là 00h";
        }
        if (ngayKetThuc.getHour() == 23 && ngayKetThuc.getMinute() == 59) {
            return "Không được chọn giờ kết thúc là 23h59";
        }
        return null;
    }

    private String validateDuLieuCapNhat(ADUpdateDotGiamGiaRequest request,
                                         DotGiamGia dgg,
                                         LocalDateTime now,
                                         LocalDateTime ngayBatDau,
                                         LocalDateTime ngayKetThuc) {
        if (ngayBatDau == null || ngayKetThuc == null) {
            return "Ngày bắt đầu và ngày kết thúc không được để trống";
        }
        if (!ngayBatDau.isBefore(ngayKetThuc)) {
            return "Ngày bắt đầu phải nhỏ hơn ngày kết thúc";
        }

        if (request.getGiaTriGiamGia() == null || request.getGiaTriGiamGia().compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá trị giảm phải > 0";
        }

        if (request.getGiaTriGiamGia().compareTo(BigDecimal.valueOf(100)) > 0) {
            return "Giá trị giảm không được lớn hơn 100%";
        }

        if (!ngayKetThuc.isAfter(now)) {
            return "Ngày kết thúc mới phải lớn hơn hiện tại";
        }
        
        if (ngayKetThuc.isAfter(dgg.getNgayKetThuc())) {
            return "Không được gia hạn thêm ngày kết thúc so với ban đầu";
        }

        if (!dgg.getNgayBatDau().isAfter(now) && !ngayBatDau.isEqual(dgg.getNgayBatDau())) {
            return "Không được sửa ngày bắt đầu khi đợt giảm giá đang diễn ra";
        }


        if (dgg.getNgayBatDau().isAfter(now) || !ngayBatDau.isEqual(dgg.getNgayBatDau())) {
            if (ngayBatDau.isBefore(now.minusMinutes(1))) {
                return "Thời gian bắt đầu không được nhỏ hơn thời gian hiện tại";
            }
            if (ngayBatDau.getHour() == 0) {
                return "Không được chọn giờ bắt đầu là 00h";
            }
        }
        if (ngayKetThuc.getHour() == 23 && ngayKetThuc.getMinute() == 59) {
            return "Không được chọn giờ kết thúc là 23h59";
        }
        return null;
    }

    private String validateDuLieuChiTiet(ADAddChiTietDotGiamGiaRequest request, DotGiamGia dgg,
                                         SanPhamChiTiet spct) {
        if (request.getSoLuongApDung() == null || request.getSoLuongApDung() <= 0) {
            return "Số lượng áp dụng phải > 0";
        }

        if (spct.getSoLuong() == null || request.getSoLuongApDung() > spct.getSoLuong()) {
            return "Số lượng áp dụng không được vượt quá số lượng tồn";
        }

        BigDecimal giaTriGiam = request.getGiaTriGiamRieng() != null
                ? request.getGiaTriGiamRieng()
                : dgg.getGiaTriGiamGia();

        if (giaTriGiam == null || giaTriGiam.compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá trị giảm phải > 0";
        }

        if (giaTriGiam.compareTo(BigDecimal.valueOf(100)) > 0) {
            return "Giá trị giảm không được lớn hơn 100%";
        }
        return null;
    }

    private String validateChuaKetThucVaChuaBiXoa(DotGiamGia dgg, LocalDateTime now) {
        if (!dgg.getNgayKetThuc().isAfter(now)) {
            return "Không được cập nhật đợt giảm giá đã kết thúc (quá thời hạn)";
        }
        return null;
    }

    private EntityTrangThaiDotGiamGia xacDinhTrangThaiNghiepVu(LocalDateTime ngayBatDau, LocalDateTime ngayKetThuc) {
        LocalDateTime now = LocalDateTime.now();
        if (ngayBatDau.isAfter(now)) {
            return EntityTrangThaiDotGiamGia.COMING_SOON;
        }
        if (ngayKetThuc.isAfter(now)) {
            return EntityTrangThaiDotGiamGia.ONGOING;
        }
        return EntityTrangThaiDotGiamGia.EXPIRED;
    }

    private ADDotGiamGiaResponse chuyenSangResponse(DotGiamGia dgg) {
        ADDotGiamGiaResponse response = new ADDotGiamGiaResponse();
        response.setId(dgg.getId());
        response.setMaDotGiamGia(dgg.getMaDotGiamGia());
        response.setTenDotGiamGia(dgg.getTenDotGiamGia());
        response.setGiaTriGiamGia(dgg.getGiaTriGiamGia());
        response.setNgayBatDau(dgg.getNgayBatDau());
        response.setNgayKetThuc(dgg.getNgayKetThuc());
        response.setMoTa(dgg.getMoTa());
        response.setTrangThai(dgg.getTrangThai());
        response.setTrangThaiDotGiamGia(dgg.getTrangThaiDotGiamGia());
        return response;
    }

    private ADDotGiamGiaDetailResponse chuyenSangDetailResponse(DotGiamGia dgg) {
        ADDotGiamGiaDetailResponse response = new ADDotGiamGiaDetailResponse();
        response.setId(dgg.getId());
        response.setMaDotGiamGia(dgg.getMaDotGiamGia());
        response.setTenDotGiamGia(dgg.getTenDotGiamGia());
        response.setGiaTriGiamGia(dgg.getGiaTriGiamGia());
        response.setNgayBatDau(dgg.getNgayBatDau());
        response.setNgayKetThuc(dgg.getNgayKetThuc());
        response.setMoTa(dgg.getMoTa());
        response.setTrangThai(dgg.getTrangThai());
        response.setTrangThaiDotGiamGia(dgg.getTrangThaiDotGiamGia());

        List<ChiTietDotGiamGia> chiTietEntities = chiTietRepository.findByDotGiamGiaId(dgg.getId());
        List<ADChiTietDotGiamGiaResponse> chiTiets = new ArrayList<>();
        for (ChiTietDotGiamGia chiTiet : chiTietEntities) {
            chiTiets.add(chuyenChiTietSangResponse(chiTiet));
        }
        response.setChiTiets(chiTiets);

        return response;
    }

    private ADChiTietDotGiamGiaResponse chuyenChiTietSangResponse(ChiTietDotGiamGia ctdgg) {
        ADChiTietDotGiamGiaResponse response = new ADChiTietDotGiamGiaResponse();
        response.setId(ctdgg.getId());
        response.setSanPhamChiTietId(ctdgg.getSanPhamChiTiet().getId());
        response.setMaSanPhamChiTiet(ctdgg.getSanPhamChiTiet().getMaSanPhamChiTiet());
        response.setSoLuongApDung(ctdgg.getSoLuongApDung());
        response.setGiaTrcGiamGia(ctdgg.getGiaTrcGiamGia());
        response.setGiaSauGiam(ctdgg.getGiaSauGiam());
        response.setGhiChu(ctdgg.getGhiChu());
        return response;
    }

    private void ganGiaTruocVaSauGiam(
            ChiTietDotGiamGia ctdgg,
            DotGiamGia dgg,
            SanPhamChiTiet spct,
            BigDecimal giaTriGiamRieng) {
        BigDecimal giaTruocGiam = spct.getGiaBan() == null ? BigDecimal.ZERO : spct.getGiaBan();
        BigDecimal phanTramGiam = giaTriGiamRieng != null ? giaTriGiamRieng : dgg.getGiaTriGiamGia();
        if (phanTramGiam == null) {
            phanTramGiam = BigDecimal.ZERO;
        }

        BigDecimal giaSauGiam = giaTruocGiam
                .multiply(BigDecimal.valueOf(100).subtract(phanTramGiam))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

        if (giaSauGiam.compareTo(BigDecimal.ZERO) < 0) {
            giaSauGiam = BigDecimal.ZERO;
        }

        ctdgg.setGiaTrcGiamGia(giaTruocGiam);
        ctdgg.setGiaSauGiam(giaSauGiam);
    }

    @Override
    public List<SanPhamChiTiet> layDanhSachSanPhamChiTiet() {
        return sanPhamChiTietRepository.findAll().stream()
                .filter(spct -> spct.getTrangThai() == EntityStatus.ACTIVE)
                .toList();
    }

    @Override
    public ResponseObject<?> getDanhSachSanPham(ADSearchSanPhamTrongDotGiamGiaRequest request) {
        Pageable pageable = Helper.createPageable(request);
        Page<udpm.hn.server.entity.SanPham> page = sanPhamRepository.searchSanPham(request.getKeyword(), pageable);
        Page<ADSanPhamTrongDotGiamGiaResponse> responsePage = page.map(sp -> new ADSanPhamTrongDotGiamGiaResponse(
                sp.getId(),
                sp.getMaSanPham(),
                sp.getTenSanPham(),
                sp.getThuongHieu() != null ? sp.getThuongHieu().getTenThuongHieu() : null
        ));
        return new ResponseObject<>(PageableObject.of(responsePage), HttpStatus.OK, "Thành công");
    }

    @Override
    public ResponseObject<?> getDanhSachSanPhamChiTiet(ADSearchSanPhamChiTietTrongDotGiamGiaRequest request) {
        Pageable pageable = Helper.createPageable(request);
        List<String> idSanPhamList = (request.getIdSanPham() != null && !request.getIdSanPham().isEmpty())
                ? request.getIdSanPham() : null;
        Page<SanPhamChiTiet> page = sanPhamChiTietRepo.searchSanPhamChiTiet(
                idSanPhamList,
                request.getKeyword(),
                request.getIdMauSac(),
                request.getIdKichCo(),
                pageable
        );
        List<SanPhamChiTiet> content = page.getContent();
        Map<String, String> imageMap = Collections.emptyMap();
        if (!content.isEmpty()) {
            List<HinhAnh> mainImages = hinhAnhRepository.findBySanPhamChiTietInAndLaAnhChinhTrue(content);
            imageMap = mainImages.stream()
                .filter(img -> img.getSanPhamChiTiet() != null)
                .collect(Collectors.toMap(
                    img -> img.getSanPhamChiTiet().getId(),
                    HinhAnh::getDuongDanAnh,
                    (existing, replacement) -> existing
                ));
        }
        final Map<String, String> finalImageMap = imageMap;
        Page<ADSanPhamChiTietTrongDotGiamGiaResponse> responsePage = page.map(spct -> {
            String image = finalImageMap.get(spct.getId());
            String brandName = (spct.getSanPham() != null && spct.getSanPham().getThuongHieu() != null)
                    ? spct.getSanPham().getThuongHieu().getTenThuongHieu() : null;
            return new ADSanPhamChiTietTrongDotGiamGiaResponse(
                spct.getId(),
                spct.getSanPham() != null ? spct.getSanPham().getId() : null,
                image,
                spct.getMaSanPhamChiTiet(),
                spct.getSanPham() != null ? spct.getSanPham().getTenSanPham() : null,
                spct.getMauSac() != null ? spct.getMauSac().getTenMauSac() : null,
                spct.getKichCo() != null ? spct.getKichCo().getTenKichCo() : null,
                spct.getGiaBan(),
                brandName,
                spct.getMauSac() != null ? spct.getMauSac().getId() : null,
                spct.getKichCo() != null ? spct.getKichCo().getId() : null
            );
        });
        return new ResponseObject<>(PageableObject.of(responsePage), HttpStatus.OK, "Thành công");
    }

    @Override
    public ResponseObject<?> layDanhSachMauSac() {
        return new ResponseObject<>(mauSacRepository.findAll(), HttpStatus.OK, "Thành công");
    }

    @Override
    public ResponseObject<?> layDanhSachKichCo() {
        return new ResponseObject<>(kichThuocRepository.findAll(), HttpStatus.OK, "Thành công");
    }
}
