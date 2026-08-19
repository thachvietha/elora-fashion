package udpm.hn.server.core.admin.danhgia.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminPhanHoiRequest;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminSearchDanhGiaRequest;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminSuaTrangThaiRequest;
import udpm.hn.server.core.admin.danhgia.dto.response.AdminDanhGiaResponse;
import udpm.hn.server.core.admin.danhgia.dto.response.AdminDanhGiaAiResponse;
import udpm.hn.server.core.admin.danhgia.repository.AdminDanhGiaRepository;
import udpm.hn.server.core.admin.danhgia.service.AdminDanhGiaService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.DanhGia;
import udpm.hn.server.entity.DanhGiaPhienChat;
import udpm.hn.server.entity.HinhAnh;
import udpm.hn.server.entity.SanPham;
import udpm.hn.server.infrastructure.constant.TrangThaiDanhGia;
import udpm.hn.server.repository.HinhAnhRepository;
import udpm.hn.server.repository.DanhGiaPhienChatRepository;
import udpm.hn.server.repository.SanPhamRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AdminDanhGiaServiceImpl implements AdminDanhGiaService {

  AdminDanhGiaRepository danhGiaRepository;
  HinhAnhRepository hinhAnhRepository;
  SanPhamRepository sanPhamRepository;
  DanhGiaPhienChatRepository danhGiaPhienChatRepository;

  @Override
  public ResponseObject<?> getAllDanhGia(AdminSearchDanhGiaRequest request) {
    Pageable pageable = PageRequest.of(request.getPage(), request.getSize());

    Page<DanhGia> page =
        danhGiaRepository.searchDanhGia(
            request.getKeyword(),
            request.getTrangThai(),
            request.getAiKetQua(),
            request.getSanPhamId(),
            request.getSoSao(),
            pageable);

    Page<AdminDanhGiaResponse> responsePage = page.map(this::mapToAdminResponse);

    return ResponseObject.successForward(responsePage, "Lấy danh sách đánh giá thành công");
  }

  @Override
  public ResponseObject<?> getDanhGiaDetail(String id) {
    DanhGia danhGia =
        danhGiaRepository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

    return ResponseObject.successForward(
        mapToAdminResponse(danhGia), "Lấy chi tiết đánh giá thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> getDanhGiaAi(
      String keyword, Integer soSao, int page, int size) {
    try {
      danhGiaPhienChatRepository.deleteSkippedRatings();
    } catch (Exception ignored) {}
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), 100);
    Page<AdminDanhGiaAiResponse> responsePage =
        danhGiaPhienChatRepository
            .searchDanhGiaAi(keyword, soSao, PageRequest.of(safePage, safeSize))
            .map(this::mapToAdminDanhGiaAiResponse);
    return ResponseObject.successForward(
        responsePage, "Lấy danh sách đánh giá AI thành công");
  }

  private AdminDanhGiaAiResponse mapToAdminDanhGiaAiResponse(DanhGiaPhienChat danhGia) {
    var phienChat = danhGia.getPhienChat();
    var khachHang = danhGia.getKhachHang();
    String tenKh = null;
    if (khachHang != null && khachHang.getHoVaTen() != null && !khachHang.getHoVaTen().isBlank()) {
      tenKh = khachHang.getHoVaTen();
    } else if (phienChat != null && phienChat.getTenKhachHang() != null) {
      tenKh = phienChat.getTenKhachHang();
    } else {
      tenKh = "Khách hàng";
    }

    String emailKh = null;
    if (khachHang != null && khachHang.getEmail() != null) {
      emailKh = khachHang.getEmail();
    }

    return AdminDanhGiaAiResponse.builder()
        .id(danhGia.getId())
        .phienChatId(phienChat != null ? phienChat.getId() : null)
        .khachHangId(khachHang != null ? khachHang.getId() : null)
        .tenKhachHang(tenKh)
        .emailKhachHang(emailKh)
        .soSao(danhGia.getDiemDanhGia())
        .nhanXet(danhGia.getNhanXet())
        .ngayDanhGia(danhGia.getNgayDanhGia())
        .thoiGianBatDau(
            phienChat.getThoiGianBatDau() == null
                ? null
                : phienChat
                    .getThoiGianBatDau()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli())
        .thoiGianKetThuc(
            phienChat.getThoiGianKetThuc() == null
                ? null
                : phienChat
                    .getThoiGianKetThuc()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli())
        .build();
  }

  @Override
  @Transactional
  public ResponseObject<?> suaTrangThai(String id, AdminSuaTrangThaiRequest request) {
    DanhGia danhGia =
        danhGiaRepository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

    // Validate trạng thái
    TrangThaiDanhGia trangThaiMoi;
    try {
      trangThaiMoi = TrangThaiDanhGia.valueOf(request.getTrangThai());
    } catch (IllegalArgumentException e) {
      return ResponseObject.errorForward(
          "Trạng thái không hợp lệ: " + request.getTrangThai(), HttpStatus.BAD_REQUEST);
    }

    TrangThaiDanhGia trangThaiCu = danhGia.getTrangThaiDanhGia();
    danhGia.setTrangThaiDanhGia(trangThaiMoi);
    danhGiaRepository.save(danhGia);

    // Nếu thay đổi giữa HIEN_THI <-> AN/CHO_DUYET, cập nhật lại điểm sản phẩm
    if ((trangThaiCu == TrangThaiDanhGia.HIEN_THI && trangThaiMoi != TrangThaiDanhGia.HIEN_THI)
        || (trangThaiCu != TrangThaiDanhGia.HIEN_THI
            && trangThaiMoi == TrangThaiDanhGia.HIEN_THI)) {
      capNhatDiemSanPham(danhGia.getSanPham().getId());
    }

    log.info("Admin changed review {} status from {} to {}", id, trangThaiCu, trangThaiMoi);

    return ResponseObject.successForward(
        mapToAdminResponse(danhGia), "Cập nhật trạng thái thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> phanHoi(String id, AdminPhanHoiRequest request) {
    DanhGia danhGia =
        danhGiaRepository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

    danhGia.setPhanHoiAdmin(request.getPhanHoiAdmin());
    danhGia.setNgayPhanHoi(System.currentTimeMillis());
    danhGiaRepository.save(danhGia);

    log.info("Admin replied to review {}", id);

    return ResponseObject.successForward(mapToAdminResponse(danhGia), "Phản hồi thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> xoaDanhGia(String id) {
    DanhGia danhGia =
        danhGiaRepository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

    String sanPhamId = danhGia.getSanPham().getId();

    // Xoá (cascade sẽ xoá HinhAnh)
    danhGiaRepository.delete(danhGia);

    // Cập nhật lại điểm SanPham
    capNhatDiemSanPham(sanPhamId);

    log.info("Admin deleted review {}", id);

    return ResponseObject.successForward(null, "Xoá đánh giá thành công");
  }

  @Override
  public ResponseObject<?> getThongKeTheoTrangThai() {
    Object[][] stats = danhGiaRepository.countByTrangThai();

    Map<String, Long> thongKe = new HashMap<>();
    thongKe.put("HIEN_THI", 0L);
    thongKe.put("AN", 0L);
    thongKe.put("CHO_DUYET", 0L);

    for (Object[] row : stats) {
      String trangThai = (String) row[0];
      Long count = (Long) row[1];
      thongKe.put(trangThai, count);
    }

    return ResponseObject.successForward(thongKe, "Lấy thống kê thành công");
  }

  // ========== HELPER METHODS ==========

  /** Cập nhật diemTrungBinh và soLuongDanhGia của SanPham Chỉ tính các HIEN_THI */
  private void capNhatDiemSanPham(String sanPhamId) {
    Object[] stats = danhGiaRepository.getThongKeBySanPhamId(sanPhamId);

    // Xử lý trường hợp query trả về null hoặc empty
    if (stats == null || stats.length < 2) {
      // Không có đánh giá nào, set về 0
      SanPham sanPham =
          sanPhamRepository
              .findById(sanPhamId)
              .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
      sanPham.setDiemTrungBinh(BigDecimal.ZERO);
      sanPham.setSoLuongDanhGia(0);
      sanPhamRepository.save(sanPham);
      log.info("No reviews for product {}, set rating to 0", sanPhamId);
      return;
    }

    // stats[0] = AVG(soSao) -> Double, BigDecimal, hoặc null
    // stats[1] = COUNT(id) -> Long hoặc Integer
    Double avgDouble = null;
    Long count = 0L;

    try {
      if (stats[0] != null) {
        if (stats[0] instanceof Number) {
          avgDouble = ((Number) stats[0]).doubleValue();
        } else {
          log.warn("stats[0] is not a Number, it's: {}", stats[0].getClass().getName());
        }
      }

      if (stats[1] != null) {
        if (stats[1] instanceof Number) {
          count = ((Number) stats[1]).longValue();
        } else {
          log.warn("stats[1] is not a Number, it's: {}", stats[1].getClass().getName());
        }
      }
    } catch (Exception e) {
      log.error("Error parsing stats for product {}: {}", sanPhamId, e.getMessage());
      avgDouble = null;
      count = 0L;
    }

    BigDecimal diemTrungBinh =
        avgDouble != null && avgDouble > 0
            ? BigDecimal.valueOf(avgDouble).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
    Integer soLuongDanhGia = count.intValue();

    SanPham sanPham =
        sanPhamRepository
            .findById(sanPhamId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

    sanPham.setDiemTrungBinh(diemTrungBinh);
    sanPham.setSoLuongDanhGia(soLuongDanhGia);
    sanPhamRepository.save(sanPham);

    log.info(
        "Updated product {} rating: avg={}, count={}", sanPhamId, diemTrungBinh, soLuongDanhGia);
  }

  /** Map DanhGia entity sang AdminDanhGiaResponse Admin xem đầy đủ thông tin (không mask tên) */
  private AdminDanhGiaResponse mapToAdminResponse(DanhGia danhGia) {
    AdminDanhGiaResponse response = new AdminDanhGiaResponse();
    response.setId(danhGia.getId());

    // Sản phẩm
    response.setSanPhamId(danhGia.getSanPham().getId());
    response.setTenSanPham(danhGia.getSanPham().getTenSanPham());

    // Khách hàng (không mask)
    response.setKhachHangId(danhGia.getKhachHang().getId());
    response.setTenKhachHang(danhGia.getKhachHang().getHoVaTen());
    response.setEmailKhachHang(danhGia.getKhachHang().getEmail());

    // Đánh giá
    response.setSoSao(danhGia.getSoSao());
    response.setNoiDung(danhGia.getNoiDung());

    // Ảnh
    List<String> anhUrls =
        hinhAnhRepository.findByDanhGiaId(danhGia.getId()).stream()
            .map(HinhAnh::getDuongDanAnh)
            .collect(Collectors.toList());
    response.setAnhUrls(anhUrls);

    // Trạng thái & AI
    response.setTrangThaiDanhGia(
        danhGia.getTrangThaiDanhGia() != null ? danhGia.getTrangThaiDanhGia().name() : null);
    response.setAiKetQua(danhGia.getAiKetQua());
    response.setAiLyDo(danhGia.getAiLyDo());

    // Admin reply
    response.setPhanHoiAdmin(danhGia.getPhanHoiAdmin());
    response.setNgayPhanHoi(danhGia.getNgayPhanHoi());

    // Timestamps
    response.setNgayTao(danhGia.getNgayTao());
    response.setNgayCapNhat(danhGia.getNgayCapNhat());

    return response;
  }
}
