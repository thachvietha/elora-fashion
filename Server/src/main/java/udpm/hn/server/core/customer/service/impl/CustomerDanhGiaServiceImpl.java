package udpm.hn.server.core.customer.service.impl;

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
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.GuiDanhGiaRequest;
import udpm.hn.server.core.customer.dto.request.SuaDanhGiaRequest;
import udpm.hn.server.core.customer.dto.response.DanhGiaResponse;
import udpm.hn.server.core.customer.dto.response.KiemTraDanhGiaResponse;
import udpm.hn.server.core.customer.dto.response.ThongKeDanhGiaResponse;
import udpm.hn.server.core.customer.repository.CustomerDanhGiaRepository;
import udpm.hn.server.core.customer.service.CustomerDanhGiaService;
import udpm.hn.server.entity.DanhGia;
import udpm.hn.server.entity.HinhAnh;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.SanPham;
import udpm.hn.server.infrastructure.ai.AiModerationService;
import udpm.hn.server.infrastructure.ai.ModerationResult;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.TrangThaiDanhGia;
import udpm.hn.server.repository.HinhAnhRepository;
import udpm.hn.server.repository.HoaDonRepository;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.SanPhamRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CustomerDanhGiaServiceImpl implements CustomerDanhGiaService {

  /** Số ngày khách còn được gửi hoặc sửa đánh giá, tính từ lúc đơn hoàn thành. */
  private static final int SO_NGAY_DUOC_DANH_GIA = 7;

  private static final long HAN_DANH_GIA_MS = SO_NGAY_DUOC_DANH_GIA * 24L * 60 * 60 * 1000;

  CustomerDanhGiaRepository danhGiaRepository;
  KhachHangRepository khachHangRepository;
  SanPhamRepository sanPhamRepository;
  HoaDonRepository hoaDonRepository;
  HinhAnhRepository hinhAnhRepository;
  AiModerationService aiModerationService;

  @Override
  @Transactional
  public ResponseObject<?> guiDanhGia(GuiDanhGiaRequest request, String khachHangId) {
    // 1. Load KhachHang
    KhachHang khachHang =
        khachHangRepository
            .findById(khachHangId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));

    // 2. Load HoaDon và kiểm tra
    HoaDon hoaDon =
        hoaDonRepository
            .findById(request.getHoaDonId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy hoá đơn"));

    // Kiểm tra owner
    if (!hoaDon.getKhachHang().getId().equals(khachHangId)) {
      return ResponseObject.errorForward("Đơn hàng không thuộc về bạn", HttpStatus.FORBIDDEN);
    }

    // Kiểm tra trạng thái DA_HOAN_THANH
    if (hoaDon.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.DA_HOAN_THANH) {
      return ResponseObject.errorForward(
          "Chỉ có thể đánh giá đơn hàng đã hoàn thành", HttpStatus.BAD_REQUEST);
    }

    // Kiểm tra thời hạn được đánh giá
    long now = System.currentTimeMillis();
    if (hoaDon.getThoiGianHoanThanh() != null) {
      long thoiGianHoanThanh = hoaDon.getThoiGianHoanThanh().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
      if (now - thoiGianHoanThanh > HAN_DANH_GIA_MS) {
        return ResponseObject.errorForward("Đã quá hạn " + SO_NGAY_DUOC_DANH_GIA + " ngày để đánh giá sản phẩm này", HttpStatus.BAD_REQUEST);
      }
    } else if (hoaDon.getNgayTao() != null) {
      if (now - hoaDon.getNgayTao() > HAN_DANH_GIA_MS) {
        return ResponseObject.errorForward("Đã quá hạn " + SO_NGAY_DUOC_DANH_GIA + " ngày để đánh giá sản phẩm này", HttpStatus.BAD_REQUEST);
      }
    }

    // 3. Kiểm tra đúng đơn này có chứa SanPham không
    String checkResult =
        danhGiaRepository.kiemTraDaMuaTrongDon(
            khachHangId, request.getSanPhamId(), request.getHoaDonId());
    if (checkResult == null) {
      return ResponseObject.errorForward(
          "Đơn hàng này không có sản phẩm bạn muốn đánh giá", HttpStatus.BAD_REQUEST);
    }

    // 4. Mỗi lần mua chỉ đánh giá một lần, mua lại ở đơn khác thì vẫn đánh giá được
    Boolean daDanhGia =
        danhGiaRepository.existsByKhachHangIdAndSanPhamIdAndHoaDonId(
            khachHangId, request.getSanPhamId(), request.getHoaDonId());
    if (Boolean.TRUE.equals(daDanhGia)) {
      return ResponseObject.errorForward(
          "Bạn đã đánh giá sản phẩm này trong đơn hàng này rồi", HttpStatus.BAD_REQUEST);
    }

    // 5. Load SanPham
    SanPham sanPham =
        sanPhamRepository
            .findById(request.getSanPhamId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

    // 6. Tạo DanhGia
    DanhGia danhGia = new DanhGia();
    danhGia.setSanPham(sanPham);
    danhGia.setKhachHang(khachHang);
    danhGia.setHoaDon(hoaDon);
    danhGia.setSoSao(request.getSoSao());
    danhGia.setNoiDung(request.getNoiDung());

    // 6.1. Gọi AI Moderation
    danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.CHO_DUYET); // Default

    try {
      ModerationResult aiResult = aiModerationService.moderate(request.getNoiDung());

      if (aiResult == null) {
        // AI lỗi/timeout → CHO_DUYET
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.CHO_DUYET);
        log.warn("AI Moderation timeout/error - set to CHO_DUYET");

      } else if (aiResult.isOk()) {
        // AI: OK → HIEN_THI
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.HIEN_THI);
        danhGia.setAiKetQua("OK");
        log.info("AI Moderation: OK - auto approve");

      } else if (aiResult.isBad()) {
        // AI: BAD → AN
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.AN);
        danhGia.setAiKetQua("BAD");
        danhGia.setAiLyDo(aiResult.getReason());
        log.warn("AI Moderation: BAD - hide review. Reason: {}", aiResult.getReason());

      } else if (aiResult.isSpam()) {
        // AI: SPAM → AN
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.AN);
        danhGia.setAiKetQua("SPAM");
        danhGia.setAiLyDo(aiResult.getReason());
        log.warn("AI Moderation: SPAM - hide review. Reason: {}", aiResult.getReason());
      }

    } catch (Exception e) {
      // AI lỗi → CHO_DUYET
      log.error("AI Moderation exception: {}", e.getMessage(), e);
      danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.CHO_DUYET);
    }

    // 7. Lưu DanhGia
    danhGia = danhGiaRepository.save(danhGia);

    // 8. Lưu ảnh
    if (request.getAnhUrls() != null && !request.getAnhUrls().isEmpty()) {
      // Giới hạn tối đa 5 ảnh
      List<String> urls = request.getAnhUrls().stream().limit(5).collect(Collectors.toList());
      for (String url : urls) {
        HinhAnh hinhAnh = new HinhAnh();
        hinhAnh.setDuongDanAnh(url);
        hinhAnh.setDanhGia(danhGia);
        hinhAnh.setSanPhamChiTiet(null);
        hinhAnh.setLaAnhChinh(false);
        hinhAnhRepository.save(hinhAnh);
      }
    }

    // 9. Cập nhật SanPham.diemTrungBinh + soLuongDanhGia
    capNhatDiemSanPham(sanPham.getId());

    return ResponseObject.successForward(
        mapToResponse(danhGia, khachHangId), "Gửi đánh giá thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> suaDanhGia(
      String danhGiaId, SuaDanhGiaRequest request, String khachHangId) {
    // 1. Load DanhGia và kiểm tra owner
    DanhGia danhGia =
        danhGiaRepository
            .findById(danhGiaId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

    if (!danhGia.getKhachHang().getId().equals(khachHangId)) {
      return ResponseObject.errorForward(
          "Bạn không có quyền sửa đánh giá này", HttpStatus.FORBIDDEN);
    }

    // Kiểm tra thời hạn được đánh giá
    HoaDon hoaDon = danhGia.getHoaDon();
    if (hoaDon != null) {
      long now = System.currentTimeMillis();
      if (hoaDon.getThoiGianHoanThanh() != null) {
        long thoiGianHoanThanh = hoaDon.getThoiGianHoanThanh().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        if (now - thoiGianHoanThanh > HAN_DANH_GIA_MS) {
          return ResponseObject.errorForward("Đã quá hạn " + SO_NGAY_DUOC_DANH_GIA + " ngày để sửa đánh giá sản phẩm này", HttpStatus.BAD_REQUEST);
        }
      } else if (hoaDon.getNgayTao() != null) {
        if (now - hoaDon.getNgayTao() > HAN_DANH_GIA_MS) {
          return ResponseObject.errorForward("Đã quá hạn " + SO_NGAY_DUOC_DANH_GIA + " ngày để sửa đánh giá sản phẩm này", HttpStatus.BAD_REQUEST);
        }
      }
    }

    // 2. Cập nhật nội dung
    danhGia.setSoSao(request.getSoSao());
    danhGia.setNoiDung(request.getNoiDung());

    // 2.1. Chạy lại AI Moderation
    danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.CHO_DUYET); // Reset
    danhGia.setAiKetQua(null);
    danhGia.setAiLyDo(null);

    try {
      ModerationResult aiResult = aiModerationService.moderate(request.getNoiDung());

      if (aiResult == null) {
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.CHO_DUYET);
        log.warn("AI Moderation timeout/error on edit - set to CHO_DUYET");

      } else if (aiResult.isOk()) {
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.HIEN_THI);
        danhGia.setAiKetQua("OK");
        log.info("AI Moderation on edit: OK");

      } else if (aiResult.isBad()) {
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.AN);
        danhGia.setAiKetQua("BAD");
        danhGia.setAiLyDo(aiResult.getReason());
        log.warn("AI Moderation on edit: BAD - {}", aiResult.getReason());

      } else if (aiResult.isSpam()) {
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.AN);
        danhGia.setAiKetQua("SPAM");
        danhGia.setAiLyDo(aiResult.getReason());
        log.warn("AI Moderation on edit: SPAM - {}", aiResult.getReason());
      }

    } catch (Exception e) {
      log.error("AI Moderation exception on edit: {}", e.getMessage(), e);
      danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.CHO_DUYET);
    }

    // 3. Xử lý ảnh: xoá ảnh cũ, thêm ảnh mới
    List<HinhAnh> anhCu = hinhAnhRepository.findByDanhGiaId(danhGiaId);
    hinhAnhRepository.deleteAll(anhCu);

    if (request.getAnhUrls() != null && !request.getAnhUrls().isEmpty()) {
      List<String> urls = request.getAnhUrls().stream().limit(5).collect(Collectors.toList());
      for (String url : urls) {
        HinhAnh hinhAnh = new HinhAnh();
        hinhAnh.setDuongDanAnh(url);
        hinhAnh.setDanhGia(danhGia);
        hinhAnh.setSanPhamChiTiet(null);
        hinhAnh.setLaAnhChinh(false);
        hinhAnhRepository.save(hinhAnh);
      }
    }

    // 4. Lưu
    danhGia = danhGiaRepository.save(danhGia);

    // 5. Cập nhật lại điểm SanPham
    capNhatDiemSanPham(danhGia.getSanPham().getId());

    return ResponseObject.successForward(
        mapToResponse(danhGia, khachHangId), "Cập nhật đánh giá thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> xoaDanhGia(String danhGiaId, String khachHangId) {
    // 1. Load DanhGia và kiểm tra owner
    DanhGia danhGia =
        danhGiaRepository
            .findById(danhGiaId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

    if (!danhGia.getKhachHang().getId().equals(khachHangId)) {
      return ResponseObject.errorForward(
          "Bạn không có quyền xoá đánh giá này", HttpStatus.FORBIDDEN);
    }

    String sanPhamId = danhGia.getSanPham().getId();

    // 2. Xoá (cascade sẽ xoá HinhAnh liên quan)
    danhGiaRepository.delete(danhGia);

    // 3. Cập nhật lại điểm SanPham
    capNhatDiemSanPham(sanPhamId);

    return ResponseObject.successForward(null, "Xoá đánh giá thành công");
  }

  @Override
  public ResponseObject<?> kiemTraDanhGia(
      String sanPhamId, String khachHangId, String hoaDonIdYeuCau) {
    // Không kèm mã đơn thì chỉ là xem đánh giá của người khác, không có quyền viết
    if (hoaDonIdYeuCau == null || hoaDonIdYeuCau.isBlank()) {
      KiemTraDanhGiaResponse chiXem = new KiemTraDanhGiaResponse();
      chiXem.setDaMua(false);
      chiXem.setDaDanhGia(false);
      return ResponseObject.successForward(chiXem, "Kiểm tra đánh giá thành công");
    }

    // Đã mua đúng sản phẩm này trong đúng đơn này chưa
    String hoaDonId =
        danhGiaRepository.kiemTraDaMuaTrongDon(khachHangId, sanPhamId, hoaDonIdYeuCau);
    boolean daMua = hoaDonId != null;

    // Đã đánh giá cho chính đơn này chưa
    DanhGia danhGia =
        daMua
            ? danhGiaRepository
                .findByKhachHangIdAndSanPhamIdAndHoaDonId(khachHangId, sanPhamId, hoaDonId)
                .orElse(null)
            : null;
    boolean daDanhGia = danhGia != null;

    KiemTraDanhGiaResponse response = new KiemTraDanhGiaResponse();
    response.setDaMua(daMua);
    response.setDaDanhGia(daDanhGia);
    response.setDanhGiaId(daDanhGia ? danhGia.getId() : null);
    response.setHoaDonId(hoaDonId);

    if (daMua && hoaDonId != null) {
      hoaDonRepository
          .findById(hoaDonId)
          .ifPresent(
              hd -> {
                if (hd.getThoiGianHoanThanh() != null) {
                  response.setNgayHoanThanh(
                      hd.getThoiGianHoanThanh()
                          .atZone(java.time.ZoneId.systemDefault())
                          .toInstant()
                          .toEpochMilli());
                } else if (hd.getNgayTao() != null) {
                  response.setNgayHoanThanh(hd.getNgayTao());
                }
              });
    }

    return ResponseObject.successForward(response, "Kiểm tra thành công");
  }

  @Override
  public ResponseObject<?> kiemTraDanhGiaAnonymous(String sanPhamId) {
    KiemTraDanhGiaResponse response = new KiemTraDanhGiaResponse();
    response.setDaMua(false);
    response.setDaDanhGia(false);
    response.setDanhGiaId(null);
    response.setHoaDonId(null);
    response.setNgayHoanThanh(null);

    return ResponseObject.successForward(response, "Kiểm tra thành công (anonymous)");
  }

  @Override
  public ResponseObject<?> getDanhSachDanhGia(
      String sanPhamId, Integer soSao, Pageable pageable, String khachHangId) {
    Page<DanhGia> page =
        danhGiaRepository.findBySanPhamIdAndTrangThaiHienThi(
            sanPhamId, soSao, khachHangId, pageable);

    Page<DanhGiaResponse> responsePage = page.map(dg -> mapToResponse(dg, khachHangId));

    return ResponseObject.successForward(responsePage, "Lấy danh sách đánh giá thành công");
  }

  @Override
  public ResponseObject<?> getThongKeDanhGia(String sanPhamId) {
    // Lấy điểm trung bình và số lượng
    Object[] stats = danhGiaRepository.getThongKeBySanPhamId(sanPhamId);

    // Handle null-safe
    Double avgDouble = null;
    Long count = 0L;

    if (stats != null && stats.length >= 2) {
      avgDouble = (Double) stats[0];
      count = (Long) stats[1];
    }

    BigDecimal diemTrungBinh =
        avgDouble != null
            ? BigDecimal.valueOf(avgDouble).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
    Integer soLuongDanhGia = count != null ? count.intValue() : 0;

    // Lấy phân bố sao
    List<Object[]> phanBoList = danhGiaRepository.getPhanBoSaoBySanPhamId(sanPhamId);
    Map<Integer, Long> phanBo = new HashMap<>();

    // Khởi tạo tất cả các sao từ 1-5 với giá trị 0
    for (int i = 1; i <= 5; i++) {
      phanBo.put(i, 0L);
    }

    // Cập nhật giá trị thực tế (null-safe)
    if (phanBoList != null) {
      for (Object[] row : phanBoList) {
        if (row != null && row.length >= 2) {
          Integer sao = (Integer) row[0];
          Long soLuong = (Long) row[1];
          if (sao != null && soLuong != null) {
            phanBo.put(sao, soLuong);
          }
        }
      }
    }

    ThongKeDanhGiaResponse response = new ThongKeDanhGiaResponse();
    response.setDiemTrungBinh(diemTrungBinh);
    response.setSoLuongDanhGia(soLuongDanhGia);
    response.setPhanBo(phanBo);

    return ResponseObject.successForward(response, "Lấy thống kê thành công");
  }

  // ========== HELPER METHODS ==========

  /** Cập nhật diemTrungBinh và soLuongDanhGia của SanPham */
  private void capNhatDiemSanPham(String sanPhamId) {
    Object[] stats = danhGiaRepository.getThongKeBySanPhamId(sanPhamId);

    // Handle null-safe
    Double avgDouble = null;
    Long count = 0L;

    if (stats != null && stats.length >= 2) {
      avgDouble = (Double) stats[0];
      count = (Long) stats[1];
    }

    BigDecimal diemTrungBinh =
        avgDouble != null
            ? BigDecimal.valueOf(avgDouble).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
    Integer soLuongDanhGia = count != null ? count.intValue() : 0;

    SanPham sanPham =
        sanPhamRepository
            .findById(sanPhamId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

    sanPham.setDiemTrungBinh(diemTrungBinh);
    sanPham.setSoLuongDanhGia(soLuongDanhGia);
    sanPhamRepository.save(sanPham);
  }

  /** Map DanhGia entity sang DanhGiaResponse Mask tên khách hàng: "Nguyễn Văn An" → "Ngu***An" */
  private DanhGiaResponse mapToResponse(DanhGia danhGia, String currentKhachHangId) {
    DanhGiaResponse response = new DanhGiaResponse();
    response.setId(danhGia.getId());

    // Mask tên khách hàng
    String tenDayDu = danhGia.getKhachHang().getHoVaTen();
    response.setTenKhachHang(maskTenKhachHang(tenDayDu));

    response.setSoSao(danhGia.getSoSao());
    response.setNoiDung(danhGia.getNoiDung());

    // Lấy danh sách ảnh
    List<String> anhUrls =
        hinhAnhRepository.findByDanhGiaId(danhGia.getId()).stream()
            .map(HinhAnh::getDuongDanAnh)
            .collect(Collectors.toList());
    response.setAnhUrls(anhUrls);

    response.setPhanHoiAdmin(danhGia.getPhanHoiAdmin());
    response.setNgayPhanHoi(danhGia.getNgayPhanHoi());
    response.setNgayTao(danhGia.getNgayTao());

    // Kiểm tra có phải chủ review không
    boolean isOwner =
        currentKhachHangId != null && currentKhachHangId.equals(danhGia.getKhachHang().getId());
    response.setLaOfMine(isOwner);

    return response;
  }

  /** Mask tên khách hàng: "Nguyễn Văn An" → "Ngu***An" */
  private String maskTenKhachHang(String tenDayDu) {
    if (tenDayDu == null || tenDayDu.trim().isEmpty()) {
      return "***";
    }

    tenDayDu = tenDayDu.trim();

    if (tenDayDu.length() <= 3) {
      return "***";
    }

    // Lấy 3 ký tự đầu và 2 ký tự cuối
    String dauTien = tenDayDu.substring(0, Math.min(3, tenDayDu.length()));
    String cuoiCung = tenDayDu.length() > 5 ? tenDayDu.substring(tenDayDu.length() - 2) : "";

    return dauTien + "***" + cuoiCung;
  }
}
