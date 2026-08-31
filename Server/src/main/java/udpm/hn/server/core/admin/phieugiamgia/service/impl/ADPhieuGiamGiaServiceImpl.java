package udpm.hn.server.core.admin.phieugiamgia.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.phieugiamgia.dto.request.ADAddAndUpdatePhieuGiamGiaRequest;
import udpm.hn.server.core.admin.phieugiamgia.dto.request.ADSearchPhieuGiamGiaRequest;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADKhachHangPhieuResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADPhieuGiamGiaResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.PhieuGiamGiaDetailDTO;
import udpm.hn.server.core.admin.phieugiamgia.repository.ADPhieuGiamGiaRepository;
import udpm.hn.server.core.admin.phieugiamgia.service.ADPhieuGiamGiaService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.entity.PhieuGiamGiaKhachHang;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityDoiTuongApDung;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;
import udpm.hn.server.infrastructure.email.AccountEmailService;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.PhieuGiamGiaKhachHangRepository;

import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.utils.Helper;

@Slf4j
@Service
@RequiredArgsConstructor
public class ADPhieuGiamGiaServiceImpl implements ADPhieuGiamGiaService {

  private final ADPhieuGiamGiaRepository repository;
  private final KhachHangRepository khachHangRepository;
  private final AccountEmailService accountEmailService;
  private final PhieuGiamGiaKhachHangRepository phieuKhachHangRepository;

  @Override
  public ResponseObject<?> search(ADSearchPhieuGiamGiaRequest request) {
    Pageable pageable = Helper.createPageable(request, "ngayTao");
    Page<PhieuGiamGia> list =
        repository.search(
            pageable,
            request.getKeyword(),
            request.getLoaiGiamGia(),
            request.getDoiTuongApDung(),
            request.getTrangThaiPhieuGiamGia(),
            request.getThoiGianBatDau(),
            request.getThoiGianKetThuc());

    List<ADPhieuGiamGiaResponse> responses =
        list.stream()
            .map(
                p -> {
                  p.setTrangThaiPhieuGiamGia(tinhTrangThai(p));
                  return mapToResponse(p);
                })
            .collect(Collectors.toList());

    org.springframework.data.domain.Page<ADPhieuGiamGiaResponse> responsePage =
        new org.springframework.data.domain.PageImpl<>(
            responses, pageable, list.getTotalElements());

    return new ResponseObject<>(
        PageableObject.of(responsePage),
        org.springframework.http.HttpStatus.OK,
        "Thành công");
  }

  @Override
  public List<ADPhieuGiamGiaResponse> getAll() {
    return repository.findAll().stream()
        .map(
            p -> {
              p.setTrangThaiPhieuGiamGia(tinhTrangThai(p));
              return mapToResponse(p);
            })
        .collect(Collectors.toList());
  }

  @Override
  public PhieuGiamGiaDetailDTO findById(String id) {
    PhieuGiamGia p =
        repository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu giảm giá"));

    p.setTrangThaiPhieuGiamGia(tinhTrangThai(p));

    PhieuGiamGiaDetailDTO dto = new PhieuGiamGiaDetailDTO();
    dto.setId(p.getId());
    dto.setMaPhieuGiamGia(p.getMaPhieuGiamGia());
    dto.setTenPhieuGiamGia(p.getTenPhieuGiamGia());
    dto.setLoaiGiamGia(p.getLoaiGiamGia() != null ? p.getLoaiGiamGia().name() : null);
    dto.setDoiTuongApDung(p.getDoiTuongApDung() != null ? p.getDoiTuongApDung().name() : null);
    dto.setTrangThaiPhieuGiamGia(p.getTrangThaiPhieuGiamGia().name());
    dto.setGiaTriGiam(p.getGiaTriGiam());
    dto.setGiamToiDa(p.getGiamToiDa());
    dto.setGiaTriGiamToiThieu(p.getGiaTriGiamToiThieu());
    dto.setSoLuong(p.getSoLuong());
    dto.setThoiGianBatDau(p.getThoiGianBatDau());
    dto.setThoiGianKetThuc(p.getThoiGianKetThuc());
    dto.setMoTa(p.getMoTa());

    if (p.getDoiTuongApDung() == EntityDoiTuongApDung.CA_NHAN) {
      List<String> dsKhId =
          phieuKhachHangRepository
              .findByPhieuGiamGiaIdAndTrangThai(id, EntityStatus.ACTIVE)
              .stream()
              .map(lk -> lk.getKhachHang().getId())
              .toList();
      dto.setDanhSachKhachHangId(dsKhId);

      List<String> dsKhIdDaSuDung = repository.findKhachHangIdsUsedPhieu(id);
      dto.setDanhSachKhachHangIdDaSuDung(dsKhIdDaSuDung);
    }
    return dto;
  }

  @Override
  public void create(ADAddAndUpdatePhieuGiamGiaRequest request) {
    PhieuGiamGia p = new PhieuGiamGia();
    mapRequestToEntity(request, p);
    p.setSoLuongSuDung(0);
    p.setTrangThai(EntityStatus.ACTIVE);

    // ===== THÊM: Set trạng thái trước khi save =====
    LocalDateTime now = LocalDateTime.now();
    if (request.getThoiGianBatDau() != null && request.getThoiGianBatDau().isAfter(now)) {
      p.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.CHUA_KICH_HOAT);
    } else {
      p.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG);
    }

    PhieuGiamGia saved = repository.save(p);
    List<KhachHang> khCanGuiMail = new ArrayList<>();

    if (request.getDanhSachKhachHangId() != null && !request.getDanhSachKhachHangId().isEmpty()) {
      request
          .getDanhSachKhachHangId()
          .forEach(
              khId ->
                  khachHangRepository
                      .findById(khId)
                      .ifPresent(
                          kh -> {
                            PhieuGiamGiaKhachHang lk = new PhieuGiamGiaKhachHang();
                            lk.setPhieuGiamGia(saved);
                            lk.setKhachHang(kh);
                            phieuKhachHangRepository.save(lk);
                            khCanGuiMail.add(kh);
                          }));
    }

    boolean chuaBatDau =
        saved.getThoiGianBatDau() != null && saved.getThoiGianBatDau().isAfter(now);
    khCanGuiMail.forEach(
        kh -> {
          if (chuaBatDau) {
            accountEmailService.sendPhieuGiamGiaSapBatDauEmail(kh, saved); //  Sắp có voucher
          } else {
            accountEmailService.sendPhieuGiamGiaBatDauEmail(kh, saved); // Dùng ngay đi
          }
        });
  } // thu

  @Override
  public void update(String id, ADAddAndUpdatePhieuGiamGiaRequest request) {
    PhieuGiamGia p =
        repository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu giảm giá"));

    EntityTrangThaiPhieuGiamGia trangThaiHienTai = tinhTrangThai(p);

    // ===== CHẶN: Phiếu HET_HAN — chỉ cho gia hạn bằng thoiGianKetThuc mới =====
    if (trangThaiHienTai == EntityTrangThaiPhieuGiamGia.HET_HAN) {
      LocalDateTime ketThucMoi = request.getThoiGianKetThuc();
      if (ketThucMoi == null || !ketThucMoi.isAfter(LocalDateTime.now())) {
        throw AppException.badRequest(
            "Phiếu đã hết hạn. Ngày kết thúc mới phải sau thời điểm hiện tại để gia hạn phiếu.");
      }

      // Chỉ cập nhật thoiGianKetThuc, giữ nguyên toàn bộ field khác
      p.setThoiGianKetThuc(ketThucMoi);
      p.setTrangThaiPhieuGiamGia(EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG);
      p.setTrangThai(EntityStatus.ACTIVE);
      repository.save(p);
      return;
    }
    // ==========================================================================

    // ==========================================================================

    boolean phieuCoThayDoi = isPhieuThayDoi(p, request);

    mapRequestToEntity(request, p);

    // Tính lại trạng thái sau khi cập nhật (ví dụ tăng soLuong → không còn HET_LUOT)
    p.setTrangThaiPhieuGiamGia(tinhTrangThai(p));

    PhieuGiamGia saved = repository.save(p);

    if (request.getDoiTuongApDung() != EntityDoiTuongApDung.CA_NHAN
        || request.getDanhSachKhachHangId() == null) {
      return;
    }

    List<PhieuGiamGiaKhachHang> khCuRelations = phieuKhachHangRepository.findByPhieuGiamGiaId(id);

    List<String> khCuList = khCuRelations.stream().map(lk -> lk.getKhachHang().getId()).toList();

    List<String> khMoiList = request.getDanhSachKhachHangId();
    List<KhachHang> khCanGuiMoi = new ArrayList<>();

    // 1. Thêm mới hoặc kích hoạt lại các khách hàng có trong danh sách mới
    for (String khId : khMoiList) {
      Optional<PhieuGiamGiaKhachHang> optRel =
          khCuRelations.stream().filter(r -> r.getKhachHang().getId().equals(khId)).findFirst();
      if (optRel.isPresent()) {
        PhieuGiamGiaKhachHang rel = optRel.get();
        if (rel.getTrangThai() == EntityStatus.INACTIVE) {
          rel.setTrangThai(EntityStatus.ACTIVE);
          phieuKhachHangRepository.save(rel);
          khCanGuiMoi.add(rel.getKhachHang());
        }
      } else {
        khachHangRepository
            .findById(khId)
            .ifPresent(
                kh -> {
                  PhieuGiamGiaKhachHang lk = new PhieuGiamGiaKhachHang();
                  lk.setPhieuGiamGia(saved);
                  lk.setKhachHang(kh);
                  lk.setTrangThai(EntityStatus.ACTIVE);
                  phieuKhachHangRepository.save(lk);
                  khCanGuiMoi.add(kh);
                });
      }
    }

    // 2. Hủy các khách hàng không có trong danh sách mới (xóa liên kết)
    List<KhachHang> khCanGuiHuy = new ArrayList<>();
    for (PhieuGiamGiaKhachHang rel : khCuRelations) {
      String khId = rel.getKhachHang().getId();
      if (!khMoiList.contains(khId)) {
        if (rel.getTrangThai() == EntityStatus.ACTIVE) {
          phieuKhachHangRepository.deleteByPhieuGiamGiaIdAndKhachHangId(id, khId);
          khCanGuiHuy.add(rel.getKhachHang());
        }
      }
    }

    List<KhachHang> khCanGuiCapNhat = new ArrayList<>();
    if (phieuCoThayDoi) {
      khMoiList.stream()
          .filter(khCuList::contains)
          .forEach(khId -> khachHangRepository.findById(khId).ifPresent(khCanGuiCapNhat::add));
    }

    PhieuGiamGia finalSaved = saved;
    if (saved.getDoiTuongApDung() == EntityDoiTuongApDung.CA_NHAN) {
      int activeCount =
          phieuKhachHangRepository
              .findByPhieuGiamGiaIdAndTrangThai(saved.getId(), EntityStatus.ACTIVE)
              .size();
      int inactiveCount =
          phieuKhachHangRepository
              .findByPhieuGiamGiaIdAndTrangThai(saved.getId(), EntityStatus.INACTIVE)
              .size();
      saved.setSoLuong(activeCount);
      saved.setSoLuongSuDung(inactiveCount);
      finalSaved = repository.save(saved);
    }

    final PhieuGiamGia targetSaved = finalSaved;
    khCanGuiMoi.forEach(kh -> accountEmailService.sendPhieuGiamGiaEmail(kh, targetSaved));
    khCanGuiHuy.forEach(kh -> accountEmailService.sendHuyPhieuGiamGiaEmail(kh, targetSaved));
    khCanGuiCapNhat.forEach(
        kh -> accountEmailService.sendCapNhatPhieuGiamGiaEmail(kh, targetSaved));
  }

  @Override
  public void delete(String id) {
    repository.deleteById(id);
  }

  @Override
  public void updateEntityStatus(String id, EntityStatus status) {
    PhieuGiamGia p =
        repository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu giảm giá"));

    EntityTrangThaiPhieuGiamGia trangThaiHienTai = tinhTrangThai(p);
    if (trangThaiHienTai == EntityTrangThaiPhieuGiamGia.HET_HAN
        || trangThaiHienTai == EntityTrangThaiPhieuGiamGia.HET_LUOT) {
      throw AppException.badRequest(
          "Không thể thay đổi trạng thái phiếu đã hết hạn hoặc hết lượt.");
    }

    p.setTrangThai(status);
    PhieuGiamGia saved = repository.save(p);
    if (saved.getDoiTuongApDung() != EntityDoiTuongApDung.CA_NHAN) return;

    List<PhieuGiamGiaKhachHang> danhSachKH =
        phieuKhachHangRepository.findByPhieuGiamGiaId(saved.getId());

    if (danhSachKH.isEmpty()) return;

    for (PhieuGiamGiaKhachHang pggkh : danhSachKH) {
      if (pggkh.getTrangThai() != EntityStatus.ACTIVE) {
        continue;
      }
      KhachHang kh = pggkh.getKhachHang();
      if (kh == null) continue;

      if (status == EntityStatus.ACTIVE) {
        switch (saved.getTrangThaiPhieuGiamGia()) {
          case CHUA_KICH_HOAT, DANG_AP_DUNG ->
              accountEmailService.sendPhieuGiamGiaBatDauEmail(kh, saved);
          default -> {} // HET_HAN / HET_LUOT: không gửi (frontend đã chặn toggle)
        }
      } else {
        accountEmailService.sendHuyPhieuGiamGiaEmail(kh, saved);
      }
    }
  }

  private ADPhieuGiamGiaResponse mapToResponse(PhieuGiamGia p) {
    ADPhieuGiamGiaResponse res = new ADPhieuGiamGiaResponse();

    res.setId(p.getId());
    res.setMaPhieuGiamGia(p.getMaPhieuGiamGia());
    res.setTenPhieuGiamGia(p.getTenPhieuGiamGia());

    res.setLoaiGiamGia(p.getLoaiGiamGia() != null ? p.getLoaiGiamGia().name() : null);
    res.setDoiTuongApDung(p.getDoiTuongApDung() != null ? p.getDoiTuongApDung().name() : null);
    res.setTrangThaiPhieuGiamGia(
        p.getTrangThaiPhieuGiamGia() != null ? p.getTrangThaiPhieuGiamGia().name() : null);

    res.setGiaTriGiam(p.getGiaTriGiam());
    res.setGiamToiDa(p.getGiamToiDa());
    res.setGiaTriGiamToiThieu(p.getGiaTriGiamToiThieu());

    res.setSoLuong(p.getSoLuong());
    res.setSoLuongSuDung(p.getSoLuongSuDung());

    res.setThoiGianBatDau(p.getThoiGianBatDau());
    res.setThoiGianKetThuc(p.getThoiGianKetThuc());

    res.setMoTa(p.getMoTa());
    res.setEntityStatus(p.getTrangThai() != null ? p.getTrangThai().name() : null);

    return res;
  }

  private void mapRequestToEntity(ADAddAndUpdatePhieuGiamGiaRequest request, PhieuGiamGia p) {
    p.setMaPhieuGiamGia(request.getMaPhieuGiamGia());
    p.setTenPhieuGiamGia(request.getTenPhieuGiamGia());
    p.setLoaiGiamGia(request.getLoaiGiamGia());
    p.setDoiTuongApDung(request.getDoiTuongApDung());
    p.setGiaTriGiam(request.getGiaTriGiam());
    p.setGiamToiDa(request.getGiamToiDa());
    p.setGiaTriGiamToiThieu(request.getGiaTriGiamToiThieu());
    p.setSoLuong(request.getSoLuong());
    p.setThoiGianBatDau(request.getThoiGianBatDau());
    p.setThoiGianKetThuc(request.getThoiGianKetThuc());
    p.setMoTa(request.getMoTa());
  }

  private EntityTrangThaiPhieuGiamGia tinhTrangThai(PhieuGiamGia p) {
    // Nếu DB đã đánh dấu hết hạn (do scheduler), tin vào DB
    if (p.getTrangThaiPhieuGiamGia() == EntityTrangThaiPhieuGiamGia.HET_HAN) {
      return p.getTrangThaiPhieuGiamGia();
    }

    LocalDateTime now = LocalDateTime.now();
    LocalDateTime batDau = p.getThoiGianBatDau();
    LocalDateTime ketThuc = p.getThoiGianKetThuc();

    // Kiểm tra hết lượt: soLuong != null và soLuong <= 0
    if (p.getSoLuong() != null && p.getSoLuong() <= 0) {
      return EntityTrangThaiPhieuGiamGia.HET_LUOT;
    }

    if (batDau != null && now.isBefore(batDau)) {
      return EntityTrangThaiPhieuGiamGia.CHUA_KICH_HOAT;
    }

    if (ketThuc != null && now.isAfter(ketThuc)) {
      return EntityTrangThaiPhieuGiamGia.HET_HAN;
    }

    return EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG;
  }

  private boolean isPhieuThayDoi(PhieuGiamGia cu, ADAddAndUpdatePhieuGiamGiaRequest moi) {
    log.info(
        "giaTriGiam     CU={} MOI={} eq={}",
        cu.getGiaTriGiam(),
        moi.getGiaTriGiam(),
        Objects.equals(cu.getGiaTriGiam(), moi.getGiaTriGiam()));
    log.info(
        "giamToiDa      CU={} MOI={} eq={}",
        cu.getGiamToiDa(),
        moi.getGiamToiDa(),
        Objects.equals(cu.getGiamToiDa(), moi.getGiamToiDa()));
    log.info(
        "giamToiThieu   CU={} MOI={} eq={}",
        cu.getGiaTriGiamToiThieu(),
        moi.getGiaTriGiamToiThieu(),
        Objects.equals(cu.getGiaTriGiamToiThieu(), moi.getGiaTriGiamToiThieu()));
    log.info(
        "tenPhieu       CU={} MOI={} eq={}",
        cu.getTenPhieuGiamGia(),
        moi.getTenPhieuGiamGia(),
        Objects.equals(cu.getTenPhieuGiamGia(), moi.getTenPhieuGiamGia()));
    log.info("thoiGianBatDau CU={} MOI={}", cu.getThoiGianBatDau(), moi.getThoiGianBatDau());
    log.info("thoiGianKetThuc CU={} MOI={}", cu.getThoiGianKetThuc(), moi.getThoiGianKetThuc());

    if (!Objects.equals(cu.getGiaTriGiam(), moi.getGiaTriGiam())) return true;
    if (!Objects.equals(cu.getGiamToiDa(), moi.getGiamToiDa())) return true;
    if (!Objects.equals(cu.getGiaTriGiamToiThieu(), moi.getGiaTriGiamToiThieu())) return true;
    if (!Objects.equals(cu.getTenPhieuGiamGia(), moi.getTenPhieuGiamGia())) return true;
    LocalDateTime batDauCu =
        cu.getThoiGianBatDau() != null
            ? cu.getThoiGianBatDau().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
            : null;
    LocalDateTime batDauMoi =
        moi.getThoiGianBatDau() != null
            ? moi.getThoiGianBatDau().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
            : null;
    if (!Objects.equals(batDauCu, batDauMoi)) return true;

    LocalDateTime ketThucCu =
        cu.getThoiGianKetThuc() != null
            ? cu.getThoiGianKetThuc().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
            : null;
    LocalDateTime ketThucMoi =
        moi.getThoiGianKetThuc() != null
            ? moi.getThoiGianKetThuc().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
            : null;
    if (!Objects.equals(ketThucCu, ketThucMoi)) return true;

    return false;
  }

  private boolean bigDecimalEquals(BigDecimal a, BigDecimal b) {
    if (a == null && b == null) return true;
    if (a == null || b == null) return false;
    return a.compareTo(b) == 0;
  }

  @Override
  public List<String> getDanhSachKhachHangId(String phieuId) {
    return phieuKhachHangRepository
        .findByPhieuGiamGiaIdAndTrangThai(phieuId, EntityStatus.ACTIVE)
        .stream()
        .map(lk -> lk.getKhachHang().getId())
        .toList();
  }

  @Override
  public Page<ADKhachHangPhieuResponse> searchKhachHangForPhieu(
      String keyword, int page, int size) {
    Pageable pageable = PageRequest.of(page, size);
    return khachHangRepository.searchKhachHangForPhieu(keyword, pageable);
  }

  @Override
  public void updateTrangThai(String id, EntityTrangThaiPhieuGiamGia trangThaiMoi) {
    PhieuGiamGia p =
        repository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu giảm giá"));

    p.setTrangThaiPhieuGiamGia(trangThaiMoi);
    PhieuGiamGia saved = repository.save(p);
    List<PhieuGiamGiaKhachHang> danhSachKH =
        phieuKhachHangRepository.findByPhieuGiamGiaId(saved.getId());
    for (PhieuGiamGiaKhachHang pggkh : danhSachKH) {
      if (pggkh.getTrangThai() != EntityStatus.ACTIVE) {
        continue;
      }
      if (pggkh.getKhachHang() == null) continue;
      switch (trangThaiMoi) {
        case DANG_AP_DUNG ->
            accountEmailService.sendPhieuGiamGiaBatDauEmail(pggkh.getKhachHang(), saved);
        case HET_HAN -> accountEmailService.sendHuyPhieuGiamGiaEmail(pggkh.getKhachHang(), saved);
        case HET_LUOT -> accountEmailService.sendHuyPhieuGiamGiaEmail(pggkh.getKhachHang(), saved);
        default -> accountEmailService.sendCapNhatPhieuGiamGiaEmail(pggkh.getKhachHang(), saved);
      }
    }
  }
}
