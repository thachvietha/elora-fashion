package udpm.hn.server.core.customer.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerSearchDonHangRequest;
import udpm.hn.server.core.customer.dto.request.CustomerSuaThongTinGiaoHangRequest;
import udpm.hn.server.core.customer.dto.request.TraCuuDonHangRequest;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutDataResponse;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangDetailResponse;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangResponse;
import udpm.hn.server.core.customer.dto.response.CustomerDonHangSanPhamResponse;
import udpm.hn.server.core.customer.dto.response.CustomerLichSuHoaDonResponse;
import udpm.hn.server.core.customer.repository.CustomerHoaDonRepository;
import udpm.hn.server.core.customer.service.CustomerHoaDonService;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.ThanhToan;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityDaDoiDiaChi;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;
import udpm.hn.server.infrastructure.email.EmailService;
import udpm.hn.server.infrastructure.vnpay.service.VNPayService;
import udpm.hn.server.infrastructure.vnpay.util.VNPayUtil;
import udpm.hn.server.repository.HinhThucThanhToanRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.KhachHangRepository;
import udpm.hn.server.repository.LichSuHoaDonRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.repository.PhieuGiamGiaRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerHoaDonServiceImpl implements CustomerHoaDonService {

  CustomerHoaDonRepository customerHoaDonRepository;
  LichSuHoaDonRepository lichSuHoaDonRepository;
  HinhThucThanhToanRepository hinhThucThanhToanRepository;
  HoaDonChiTietRepository hoaDonChiTietRepository;
  SanPhamChiTietRepository sanPhamChiTietRepository;
  KhachHangRepository khachHangRepository;
  PhieuGiamGiaRepository phieuGiamGiaRepository;
  VNPayService vnPayService;
  EmailService emailService;

  // ─── helpers ──────────────────────────────────────────────────────────────

  private HoaDon loadAndVerifyOwner(String id, String email, String khachHangId) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
    if (!isOwner(hd, email, khachHangId))
      throw new AppException(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này");
    return hd;
  }

  private boolean isOwner(HoaDon hd, String email, String khachHangId) {
    if (khachHangId != null
        && !khachHangId.isEmpty()
        && hd.getKhachHang() != null
        && khachHangId.equals(hd.getKhachHang().getId())) return true;
    return email != null && email.equals(hd.getEmailKhachHang());
  }

  private boolean isCOD(HoaDon hd) {
    return hinhThucThanhToanRepository.findAllByHoaDon(hd).orElse(List.of()).stream()
        .anyMatch(h -> h.getHinhThucThucTe() == EntityHinhThucThucTe.TIEN_MAT);
  }

  private static final java.util.regex.Pattern EMAIL_PATTERN =
      java.util.regex.Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

  /** Chuẩn hoá và kiểm tra định dạng email khách nhập khi sửa thông tin giao hàng. */
  private String chuanHoaEmail(String email) {
    String giaTri = email.trim();
    if (!EMAIL_PATTERN.matcher(giaTri).matches()) {
      throw new AppException(HttpStatus.BAD_REQUEST, "Email không đúng định dạng");
    }
    return giaTri;
  }

  /** Mô tả thông tin giao hàng, dùng để ghi lịch sử và gửi mail đối chiếu trước – sau. */
  private String moTaThongTinGiaoHang(HoaDon hd) {
    return String.format(
        "Tên: %s | SĐT: %s | Email: %s | Địa chỉ: %s",
        hd.getHoVaTenKhachHang(),
        hd.getSoDienThoaiKhachHang(),
        hd.getEmailKhachHang(),
        hd.getDiaChiKhachHang());
  }

  private boolean isVNPay(HoaDon hd) {
    return hinhThucThanhToanRepository.findAllByHoaDon(hd).orElse(List.of()).stream()
        .anyMatch(h -> h.getHinhThucThucTe() == EntityHinhThucThucTe.CHUYEN_KHOAN);
  }

  private void kiemTraQuyenSua(HoaDon hd) {
    if (!isCOD(hd) && !isVNPay(hd))
      throw new AppException(HttpStatus.BAD_REQUEST, "Đơn hàng này không thể chỉnh sửa thông tin");
    if (hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.CHO_XAC_NHAN)
      throw new AppException(
          HttpStatus.BAD_REQUEST, "Chỉ có thể chỉnh sửa đơn hàng đang chờ xác nhận");
  }

  private LichSuHoaDon buildLichSu(
      HoaDon hd, String tenNguoi, EntityLoaiNguoiThucHien loai, String hanhDong, String ghiChu) {
    LichSuHoaDon ls = new LichSuHoaDon();
    ls.setHoaDon(hd);
    ls.setThoiGianHanhDong(LocalDateTime.now());
    ls.setHanhDong(hanhDong);
    ls.setGhiChu(ghiChu != null ? ghiChu : "");
    ls.setTenNguoiThucHien(tenNguoi);
    ls.setLoaiNguoiThucHien(loai);
    return ls;
  }

  private String resolveKhachHangName(String khachHangId, String email) {
    return email;
  }

  private String getLoaiThanhToan(HoaDon hd) {
    return hinhThucThanhToanRepository.findAllByHoaDon(hd).orElse(List.of()).stream()
        .findFirst()
        .map(h -> h.getHinhThucThucTe() != null ? h.getHinhThucThucTe().name() : null)
        .orElse(null);
  }

  private String getTrangThaiThanhToan(HoaDon hd) {
    return hinhThucThanhToanRepository.findAllByHoaDon(hd).orElse(List.of()).stream()
        .filter(h -> h.getTrangThaiThanhToan() != null)
        .findFirst()
        .map(h -> h.getTrangThaiThanhToan().name())
        .orElse(null);
  }

  private void recalculateTongTien(HoaDon hd) {
    List<HoaDonChiTiet> items = hoaDonChiTietRepository.findByHoaDon(hd);
    BigDecimal tongTruocGiam =
        items.stream()
            .map(
                i ->
                    i.getGiaBanTruocGiam() != null
                        ? i.getGiaBanTruocGiam().multiply(BigDecimal.valueOf(i.getSoLuong()))
                        : i.getDonGia().multiply(BigDecimal.valueOf(i.getSoLuong())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal tongSauGiam =
        items.stream().map(HoaDonChiTiet::getThanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal giam = tongTruocGiam.subtract(tongSauGiam);

    hd.setTongTienTruocGiam(tongTruocGiam);
    hd.setTongTienGiamGia(giam.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : giam);
    hd.setTongTienSauGiam(tongSauGiam);
    customerHoaDonRepository.save(hd);
  }

  // ─── public methods ───────────────────────────────────────────────────────

  @Override
  public ResponseObject<?> getDonHangList(
      CustomerSearchDonHangRequest request, String email, String khachHangId) {
    int page = Math.max(1, request.getPage()) - 1;
    int size = request.getSize() > 0 ? request.getSize() : 10;
    PageRequest pageable = PageRequest.of(page, size);

    Page<CustomerDonHangResponse> result =
        customerHoaDonRepository.getDonHangByEmail(
            pageable, email, khachHangId, request.getMaHoaDon(), request.getTrangThaiHoaDon());

    return new ResponseObject<>(
        PageableObject.of(result), HttpStatus.OK, "Lấy danh sách đơn hàng thành công");
  }

  @Override
  public ResponseObject<?> getDonHangDetail(String id, String email, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);

    List<CustomerDonHangSanPhamResponse> sanPhamList =
        customerHoaDonRepository.getSanPhamByHoaDonId(id);

    CustomerDonHangDetailResponse detail = new CustomerDonHangDetailResponse();
    detail.setId(hd.getId());
    detail.setMaHoaDon(hd.getMaHoaDon());
    detail.setHoVaTenKhachHang(hd.getHoVaTenKhachHang());
    detail.setSoDienThoaiKhachHang(hd.getSoDienThoaiKhachHang());
    detail.setEmailKhachHang(hd.getEmailKhachHang());
    detail.setDiaChiKhachHang(hd.getDiaChiKhachHang());
    detail.setGhiChu(hd.getGhiChu());
    detail.setPhiVanChuyen(hd.getPhiVanChuyen());
    detail.setTongTienTruocGiam(hd.getTongTienTruocGiam());
    detail.setTongTienGiamGia(hd.getTongTienGiamGia());
    detail.setTongTienSauGiam(hd.getTongTienSauGiam());
    detail.setTrangThaiHoaDon(
        hd.getTrangThaiHoaDon() != null ? hd.getTrangThaiHoaDon().name() : null);
    detail.setMaPhieuGiamGia(
        hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getMaPhieuGiamGia() : null);
    detail.setLoaiGiamGia(
        hd.getPhieuGiamGia() != null && hd.getPhieuGiamGia().getLoaiGiamGia() != null
            ? hd.getPhieuGiamGia().getLoaiGiamGia().name()
            : null);
    detail.setGiaTriGiamGia(
        hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getGiaTriGiam() : null);
    detail.setNgayTao(hd.getNgayTao());
    detail.setLoaiThanhToan(getLoaiThanhToan(hd));
    detail.setTrangThaiThanhToan(getTrangThaiThanhToan(hd));
    detail.setDaDoiDiaChi(hd.getDaDoiDiaChi() != null ? hd.getDaDoiDiaChi().name() : "CHUA_DOI");
    detail.setSanPhamList(sanPhamList);

    List<CustomerLichSuHoaDonResponse> lichSuList =
        lichSuHoaDonRepository.findByHoaDon(hd).stream()
            .sorted(
                (a, b) -> {
                  if (a.getThoiGianHanhDong() == null) return 1;
                  if (b.getThoiGianHanhDong() == null) return -1;
                  return a.getThoiGianHanhDong().compareTo(b.getThoiGianHanhDong());
                })
            .map(
                ls ->
                    new CustomerLichSuHoaDonResponse(
                        ls.getHanhDong(),
                        ls.getGhiChu(),
                        ls.getThoiGianHanhDong() != null
                            ? ls.getThoiGianHanhDong()
                                .atZone(java.time.ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()
                            : null,
                        ls.getTenNguoiThucHien(),
                        ls.getLoaiNguoiThucHien() != null
                            ? ls.getLoaiNguoiThucHien().name()
                            : null))
            .collect(java.util.stream.Collectors.toList());
    detail.setLichSuList(lichSuList);

    return new ResponseObject<>(detail, HttpStatus.OK, "Lấy chi tiết đơn hàng thành công");
  }

  @Override
  public ResponseObject<?> getCheckoutData(String id, String email, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);

    if (hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.TAO_MOI)
      throw new AppException(HttpStatus.BAD_REQUEST, "Đơn hàng không ở trạng thái chờ thanh toán");

    String diaChi = hd.getDiaChiKhachHang();
    String phieuGiamGiaId = hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getId() : null;
    String maPhieuGiamGia =
        hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getMaPhieuGiamGia() : null;

    List<CustomerDonHangSanPhamResponse> items = customerHoaDonRepository.getSanPhamByHoaDonId(id);

    CustomerCheckoutDataResponse data = new CustomerCheckoutDataResponse();
    data.setId(hd.getId());
    data.setMaHoaDon(hd.getMaHoaDon());
    data.setHoVaTen(hd.getHoVaTenKhachHang());
    data.setSoDienThoai(hd.getSoDienThoaiKhachHang());
    data.setEmail(hd.getEmailKhachHang());
    data.setGhiChu(hd.getGhiChu());
    data.setDiaChi(diaChi);
    data.setPhiVanChuyen(hd.getPhiVanChuyen());
    data.setTongTienSauGiam(hd.getTongTienSauGiam());
    data.setPhieuGiamGiaId(phieuGiamGiaId);
    data.setMaPhieuGiamGia(maPhieuGiamGia);
    data.setItems(items);

    return new ResponseObject<>(data, HttpStatus.OK, "Lấy dữ liệu thanh toán thành công");
  }

  private String getTenTrangThai(EntityTrangThaiHoaDon tt) {
    if (tt == null) return "";
    switch (tt) {
      case TAO_MOI: return "Tạo mới";
      case CHO_NHAP_HANG: return "Chờ nhập hàng";
      case CHO_XAC_NHAN: return "Chờ xác nhận";
      case DA_XAC_NHAN: return "Đã xác nhận";
      case CHO_GIAO_HANG: return "Chờ giao hàng";
      case DANG_GIAO_HANG: return "Đang giao hàng";
      case DA_GIAO_HANG: return "Đã giao hàng";
      case DA_HOAN_THANH: return "Đã hoàn thành";
      case DA_HUY: return "Đã hủy";
      default: return "";
    }
  }

  @Override
  @Transactional
  public ResponseObject<?> huyDonHang(String id, String ghiChu, String email, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);

    if (hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.CHO_XAC_NHAN
        && hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.CHO_NHAP_HANG)
      throw new AppException(
          HttpStatus.BAD_REQUEST, "Đơn hàng đang ở trạng thái " + getTenTrangThai(hd.getTrangThaiHoaDon()) + ", không thể hủy");

    // Hoàn tồn kho nếu đã trừ (từ DA_XAC_NHAN trở đi)
    EntityTrangThaiHoaDon trangThai = hd.getTrangThaiHoaDon();
    if (trangThai == EntityTrangThaiHoaDon.DA_XAC_NHAN
        || trangThai == EntityTrangThaiHoaDon.CHO_GIAO_HANG
        || trangThai == EntityTrangThaiHoaDon.DANG_GIAO_HANG) {
      List<HoaDonChiTiet> dsCt = hoaDonChiTietRepository.findByHoaDon(hd);
      for (HoaDonChiTiet ct : dsCt) {
        SanPhamChiTiet spct = ct.getSanPhamChiTiet();
        spct.setSoLuong(spct.getSoLuong() + ct.getSoLuong());
        sanPhamChiTietRepository.save(spct);
      }
    }

    hd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
    customerHoaDonRepository.save(hd);

    String tenKH = resolveKhachHangName(khachHangId, email);
    lichSuHoaDonRepository.save(
        buildLichSu(hd, tenKH, EntityLoaiNguoiThucHien.KHACH_HANG, "Đã hủy", ghiChu));

    return new ResponseObject<>(null, HttpStatus.OK, "Hủy đơn hàng thành công");
  }

  @Override
  public ResponseObject<?> getSoLuongTheoTrangThai(String email, String khachHangId) {
    List<Object[]> rows = customerHoaDonRepository.countByTrangThai(email, khachHangId);
    Map<String, Long> result = new HashMap<>();
    for (Object[] row : rows) {
      String trangThai = row[0] != null ? row[0].toString() : "";
      Long soLuong = row[1] instanceof Number ? ((Number) row[1]).longValue() : 0L;
      result.put(trangThai, soLuong);
    }
    return new ResponseObject<>(result, HttpStatus.OK, "Lấy số lượng theo trạng thái thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> suaThongTinGiaoHang(
      String id, CustomerSuaThongTinGiaoHangRequest req, String email, String khachHangId) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);
    kiemTraQuyenSua(hd);

    if (hd.getDaDoiDiaChi() == EntityDaDoiDiaChi.DA_DOI)
      throw new AppException(HttpStatus.BAD_REQUEST, "Bạn chỉ được chỉnh sửa địa chỉ 1 lần");

    String emailCu = hd.getEmailKhachHang();
    String thongTinCu = moTaThongTinGiaoHang(hd);

    if (req.getHoVaTen() != null && !req.getHoVaTen().isBlank())
      hd.setHoVaTenKhachHang(req.getHoVaTen().trim());
    if (req.getSoDienThoai() != null && !req.getSoDienThoai().isBlank())
      hd.setSoDienThoaiKhachHang(req.getSoDienThoai().trim());
    if (req.getEmail() != null && !req.getEmail().isBlank())
      hd.setEmailKhachHang(chuanHoaEmail(req.getEmail()));
    String phuPhiLog = "";
    if (isCOD(hd)) {
      if (req.getDiaChiChiTiet() != null && !req.getDiaChiChiTiet().isBlank()) {
        String phuongXa =
            req.getPhuongXa() != null && !req.getPhuongXa().isBlank() ? req.getPhuongXa() : "";
        String fullAddress =
            req.getDiaChiChiTiet()
                + (phuongXa.isEmpty() ? "" : ", " + phuongXa)
                + ", "
                + req.getQuanHuyen()
                + ", "
                + req.getTinhThanh();
        hd.setDiaChiKhachHang(fullAddress);
      } else if (req.getDiaChi() != null && !req.getDiaChi().isBlank()) {
        hd.setDiaChiKhachHang(req.getDiaChi().trim());
      }
      phuPhiLog = capNhatPhiVanChuyenTheoAdmin(hd, req);
    }

    hd.setDaDoiDiaChi(EntityDaDoiDiaChi.DA_DOI);
    customerHoaDonRepository.save(hd);

    String thongTinMoi = moTaThongTinGiaoHang(hd);

    String tenKH = resolveKhachHangName(khachHangId, email);
    lichSuHoaDonRepository.save(
        buildLichSu(
            hd,
            tenKH,
            EntityLoaiNguoiThucHien.KHACH_HANG,
            "Cập nhật thông tin giao hàng",
            "Trước: " + thongTinCu + "\nSau: " + thongTinMoi + (phuPhiLog.isEmpty() ? "" : "\n" + phuPhiLog)));

    String tieuDeMail = "Thông báo thay đổi thông tin giao hàng – " + hd.getMaHoaDon();
    String noiDungMail =
        "<div style='font-family:sans-serif;max-width:600px;margin:0 auto;padding:32px;background:#fafaf8;'>"
            + "<h2 style='color:#A88148;'>Xác nhận thay đổi thông tin giao hàng</h2>"
            + "<p>Đơn hàng <strong>"
            + hd.getMaHoaDon()
            + "</strong> đã được cập nhật thông tin giao hàng:</p>"
            + "<div style='background:#fff;padding:20px;border-radius:8px;margin:16px 0;'>"
            + "<p><strong>Trước:</strong><br/>"
            + thongTinCu.replace(" | ", "<br/>")
            + "</p>"
            + "<hr style='border:none;border-top:1px solid #eee;margin:12px 0;'/>"
            + "<p><strong>Sau:</strong><br/>"
            + thongTinMoi.replace(" | ", "<br/>")
            + "</p>"
            + "</div>"
            + "<p style='color:#888;font-size:13px;'>Mọi thắc mắc xin liên hệ hotline của Elora Fashion.</p>"
            + "</div>";

    emailService.sendEmail(hd.getEmailKhachHang(), tieuDeMail, noiDungMail);
    // Nếu khách đổi email thì báo về cả hòm thư cũ để chủ hòm thư cũ biết đơn đã bị đổi liên hệ
    if (emailCu != null && !emailCu.isBlank() && !emailCu.equalsIgnoreCase(hd.getEmailKhachHang())) {
      emailService.sendEmail(emailCu, tieuDeMail, noiDungMail);
    }

    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật thông tin giao hàng thành công");
  }

  private void capNhatThongTinTruocKhiThanhToanLai(HoaDon hd, CustomerSuaThongTinGiaoHangRequest req) {
    if (req == null) return;
    if (req.getHoVaTen() != null && !req.getHoVaTen().isBlank()) hd.setHoVaTenKhachHang(req.getHoVaTen().trim());
    if (req.getSoDienThoai() != null && !req.getSoDienThoai().isBlank()) hd.setSoDienThoaiKhachHang(req.getSoDienThoai().trim());
    if (req.getEmail() != null && !req.getEmail().isBlank()) hd.setEmailKhachHang(chuanHoaEmail(req.getEmail()));
    if (req.getGhiChu() != null) hd.setGhiChu(req.getGhiChu().trim());
    if (req.getPhiVanChuyen() != null) hd.setPhiVanChuyen(req.getPhiVanChuyen());

    if (req.getDiaChiChiTiet() != null && !req.getDiaChiChiTiet().isBlank()) {
      String phuongXa = req.getPhuongXa() != null && !req.getPhuongXa().isBlank() ? req.getPhuongXa() : "";
      String fullAddress = req.getDiaChiChiTiet() + (phuongXa.isEmpty() ? "" : ", " + phuongXa) + ", " + req.getQuanHuyen() + ", " + req.getTinhThanh();
      hd.setDiaChiKhachHang(fullAddress);
    } else if (req.getDiaChi() != null && !req.getDiaChi().isBlank()) {
      hd.setDiaChiKhachHang(req.getDiaChi().trim());
    }

    if (req.getPhieuGiamGiaId() != null) {
      if (req.getPhieuGiamGiaId().isBlank()) {
        hd.setPhieuGiamGia(null);
        hd.setTongTienGiamGia(BigDecimal.ZERO);
        hd.setTongTienSauGiam(hd.getTongTienTruocGiam());
      } else {
        PhieuGiamGia pgg = phieuGiamGiaRepository.findById(req.getPhieuGiamGiaId()).orElse(null);
        if (pgg != null) {
          hd.setPhieuGiamGia(pgg);
          BigDecimal tienGiam = BigDecimal.ZERO;
          if (pgg.getLoaiGiamGia() == EntityLoaiGiamGia.PHAN_TRAM) {
            tienGiam = hd.getTongTienTruocGiam().multiply(pgg.getGiaTriGiam()).divide(new BigDecimal(100));
            if (pgg.getGiamToiDa() != null && pgg.getGiamToiDa().compareTo(BigDecimal.ZERO) > 0 && tienGiam.compareTo(pgg.getGiamToiDa()) > 0) {
              tienGiam = pgg.getGiamToiDa();
            }
          } else {
            tienGiam = pgg.getGiaTriGiam();
          }
          if (tienGiam.compareTo(hd.getTongTienTruocGiam()) > 0) tienGiam = hd.getTongTienTruocGiam();
          hd.setTongTienGiamGia(tienGiam);
          hd.setTongTienSauGiam(hd.getTongTienTruocGiam().subtract(tienGiam));
        }
      }
    }
    customerHoaDonRepository.save(hd);
  }

  @Override
  @Transactional
  public ResponseObject<?> taoLaiUrlThanhToan(
      String id, CustomerSuaThongTinGiaoHangRequest requestData, String email, String khachHangId, HttpServletRequest request) {
    HoaDon hd = loadAndVerifyOwner(id, email, khachHangId);
    capNhatThongTinTruocKhiThanhToanLai(hd, requestData);

    if (hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_HOAN_THANH
        || hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_GIAO_HANG
        || hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DANG_GIAO_HANG
        || hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_XAC_NHAN)
      throw new AppException(
          HttpStatus.BAD_REQUEST, "Đơn hàng đã được xử lý, không thể thanh toán lại");

    if (hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_HUY) {
      hd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.TAO_MOI);
      customerHoaDonRepository.save(hd);
    }

    List<ThanhToan> dsList = hinhThucThanhToanRepository.findAllByHoaDon(hd).orElse(List.of());

    ThanhToan gd =
        dsList.stream()
            .filter(h -> h.getHinhThucThucTe() == EntityHinhThucThucTe.CHUYEN_KHOAN)
            .filter(h -> h.getTrangThaiThanhToan() != EntityTrangThaiThanhToan.SUCCESS)
            .findFirst()
            .orElseThrow(
                () ->
                    new AppException(
                        HttpStatus.BAD_REQUEST,
                        "Không tìm thấy giao dịch cần thanh toán lại hoặc đơn đã được thanh toán"));

    gd.setTrangThaiThanhToan(EntityTrangThaiThanhToan.PENDING);
    gd.setMaGiaoDich(null);
    gd.setThoiGianThanhToan(null);
    // TxnRef mới mỗi lần thanh toán lại để tránh VNPay báo giao dịch cũ còn đang xử lý
    gd.setTxnRef(VNPayUtil.generateTxnRef());
    hinhThucThanhToanRepository.save(gd);

    BigDecimal soTienThanhToanLai =
        hd.getTongTienSauGiam()
            .add(hd.getPhiVanChuyen() != null ? hd.getPhiVanChuyen() : BigDecimal.ZERO);
    String paymentUrl =
        vnPayService.createPaymentUrl(
            soTienThanhToanLai.longValue(),
            "Thanh toan lai don hang " + hd.getMaHoaDon(),
            gd.getTxnRef(),
            "NCB",
            "vn",
            request);

    Map<String, String> data = new HashMap<>();
    data.put("paymentUrl", paymentUrl);
    return new ResponseObject<>(data, HttpStatus.OK, "Tạo URL thanh toán thành công");
  }

  @Override
  public ResponseObject<?> traCuuDonHang(TraCuuDonHangRequest request) {
    String searchTerm = request.getSearchTerm();
    if (searchTerm == null || searchTerm.isBlank()) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Vui lòng nhập số điện thoại hoặc mã đơn hàng");
    }
    int page = Math.max(1, request.getPage()) - 1;
    int size = request.getSize() > 0 ? request.getSize() : 10;
    PageRequest pageable = PageRequest.of(page, size);
    Page<CustomerDonHangResponse> result =
        customerHoaDonRepository.timKiemDonHangPublic(pageable, searchTerm.trim());
    return new ResponseObject<>(
        PageableObject.of(result), HttpStatus.OK, "Tra cứu đơn hàng thành công");
  }

  @Override
  public ResponseObject<?> getPendingCheckout(String email, String khachHangId) {
    HoaDon hd = customerHoaDonRepository.findPendingCheckout(email, khachHangId);
    if (hd == null) {
      return new ResponseObject<>(null, HttpStatus.OK, "Không có đơn chờ thanh toán");
    }
    Map<String, String> result = new HashMap<>();
    result.put("id", hd.getId());
    result.put("maHoaDon", hd.getMaHoaDon());
    result.put(
        "tongTien",
        hd.getTongTienSauGiam() != null
            ? hd.getTongTienSauGiam()
                .add(
                    hd.getPhiVanChuyen() != null ? hd.getPhiVanChuyen() : java.math.BigDecimal.ZERO)
                .toString()
            : "0");
    return new ResponseObject<>(result, HttpStatus.OK, "Có đơn chờ thanh toán");
  }

  @Override
  @Transactional
  public ResponseObject<?> taoLaiUrlThanhToanPublic(String id, CustomerSuaThongTinGiaoHangRequest requestData, HttpServletRequest request) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
    capNhatThongTinTruocKhiThanhToanLai(hd, requestData);

    if (hd.getKhachHang() != null)
      throw new AppException(HttpStatus.FORBIDDEN, "Vui lòng đăng nhập để thanh toán lại");

    if (hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_HOAN_THANH
        || hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_GIAO_HANG
        || hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DANG_GIAO_HANG
        || hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_XAC_NHAN)
      throw new AppException(
          HttpStatus.BAD_REQUEST, "Đơn hàng đã được xử lý, không thể thanh toán lại");

    if (hd.getTrangThaiHoaDon() == EntityTrangThaiHoaDon.DA_HUY) {
      hd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.TAO_MOI);
      customerHoaDonRepository.save(hd);
    }

    List<ThanhToan> dsList = hinhThucThanhToanRepository.findAllByHoaDon(hd).orElse(List.of());

    ThanhToan gd =
        dsList.stream()
            .filter(h -> h.getHinhThucThucTe() == EntityHinhThucThucTe.CHUYEN_KHOAN)
            .filter(h -> h.getTrangThaiThanhToan() != EntityTrangThaiThanhToan.SUCCESS)
            .findFirst()
            .orElseThrow(
                () ->
                    new AppException(
                        HttpStatus.BAD_REQUEST,
                        "Không tìm thấy giao dịch cần thanh toán lại hoặc đơn đã được thanh toán"));

    gd.setTrangThaiThanhToan(EntityTrangThaiThanhToan.PENDING);
    gd.setMaGiaoDich(null);
    gd.setThoiGianThanhToan(null);
    // TxnRef mới mỗi lần thanh toán lại để tránh VNPay báo giao dịch cũ còn đang xử lý
    gd.setTxnRef(VNPayUtil.generateTxnRef());
    hinhThucThanhToanRepository.save(gd);

    BigDecimal soTienThanhToanLai =
        hd.getTongTienSauGiam()
            .add(hd.getPhiVanChuyen() != null ? hd.getPhiVanChuyen() : BigDecimal.ZERO);
    String paymentUrl =
        vnPayService.createPaymentUrl(
            soTienThanhToanLai.longValue(),
            "Thanh toan lai don hang " + hd.getMaHoaDon(),
            gd.getTxnRef(),
            "NCB",
            "vn",
            request);

    Map<String, String> data = new HashMap<>();
    data.put("paymentUrl", paymentUrl);
    return new ResponseObject<>(data, HttpStatus.OK, "Tạo URL thanh toán thành công");
  }

  @Override
  public ResponseObject<?> getDonHangDetailPublic(String id) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

    List<CustomerDonHangSanPhamResponse> sanPhamList =
        customerHoaDonRepository.getSanPhamByHoaDonId(id);

    CustomerDonHangDetailResponse detail = new CustomerDonHangDetailResponse();
    detail.setId(hd.getId());
    detail.setMaHoaDon(hd.getMaHoaDon());
    detail.setHoVaTenKhachHang(hd.getHoVaTenKhachHang());
    detail.setSoDienThoaiKhachHang(hd.getSoDienThoaiKhachHang());
    detail.setEmailKhachHang(hd.getEmailKhachHang());
    detail.setDiaChiKhachHang(hd.getDiaChiKhachHang());
    detail.setGhiChu(hd.getGhiChu());
    detail.setPhiVanChuyen(hd.getPhiVanChuyen());
    detail.setTongTienTruocGiam(hd.getTongTienTruocGiam());
    detail.setTongTienGiamGia(hd.getTongTienGiamGia());
    detail.setTongTienSauGiam(hd.getTongTienSauGiam());
    detail.setTrangThaiHoaDon(
        hd.getTrangThaiHoaDon() != null ? hd.getTrangThaiHoaDon().name() : null);
    detail.setMaPhieuGiamGia(
        hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getMaPhieuGiamGia() : null);
    detail.setLoaiGiamGia(
        hd.getPhieuGiamGia() != null && hd.getPhieuGiamGia().getLoaiGiamGia() != null
            ? hd.getPhieuGiamGia().getLoaiGiamGia().name()
            : null);
    detail.setGiaTriGiamGia(
        hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getGiaTriGiam() : null);
    detail.setNgayTao(hd.getNgayTao());
    detail.setDaDoiDiaChi(hd.getDaDoiDiaChi() != null ? hd.getDaDoiDiaChi().name() : "CHUA_DOI");
    detail.setLoaiThanhToan(getLoaiThanhToan(hd));
    detail.setTrangThaiThanhToan(getTrangThaiThanhToan(hd));
    detail.setSanPhamList(sanPhamList);

    List<CustomerLichSuHoaDonResponse> lichSuList =
        lichSuHoaDonRepository.findByHoaDon(hd).stream()
            .sorted(
                (a, b) -> {
                  if (a.getThoiGianHanhDong() == null) return 1;
                  if (b.getThoiGianHanhDong() == null) return -1;
                  return a.getThoiGianHanhDong().compareTo(b.getThoiGianHanhDong());
                })
            .map(
                ls ->
                    new CustomerLichSuHoaDonResponse(
                        ls.getHanhDong(),
                        ls.getGhiChu(),
                        ls.getThoiGianHanhDong() != null
                            ? ls.getThoiGianHanhDong()
                                .atZone(java.time.ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()
                            : null,
                        ls.getTenNguoiThucHien(),
                        ls.getLoaiNguoiThucHien() != null
                            ? ls.getLoaiNguoiThucHien().name()
                            : null))
            .collect(java.util.stream.Collectors.toList());
    detail.setLichSuList(lichSuList);

    return new ResponseObject<>(detail, HttpStatus.OK, "Lấy chi tiết đơn hàng thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> huyDonHangPublic(String id, String ghiChu) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

    if (hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.CHO_XAC_NHAN
        && hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.CHO_NHAP_HANG)
      throw new AppException(
          HttpStatus.BAD_REQUEST, "Đơn hàng đang ở trạng thái " + getTenTrangThai(hd.getTrangThaiHoaDon()) + ", không thể hủy");

    // Hoàn tồn kho nếu đã trừ (từ DA_XAC_NHAN trở đi)
    EntityTrangThaiHoaDon trangThai = hd.getTrangThaiHoaDon();
    if (trangThai == EntityTrangThaiHoaDon.DA_XAC_NHAN
        || trangThai == EntityTrangThaiHoaDon.CHO_GIAO_HANG
        || trangThai == EntityTrangThaiHoaDon.DANG_GIAO_HANG) {
      List<HoaDonChiTiet> dsCt = hoaDonChiTietRepository.findByHoaDon(hd);
      for (HoaDonChiTiet ct : dsCt) {
        SanPhamChiTiet spct = ct.getSanPhamChiTiet();
        spct.setSoLuong(spct.getSoLuong() + ct.getSoLuong());
        sanPhamChiTietRepository.save(spct);
      }
    }

    hd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
    customerHoaDonRepository.save(hd);

    lichSuHoaDonRepository.save(
        buildLichSu(
            hd,
            "Khách hàng",
            EntityLoaiNguoiThucHien.KHACH_HANG,
            "Đã hủy",
            ghiChu));

    return new ResponseObject<>(null, HttpStatus.OK, "Hủy đơn hàng thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> suaThongTinGiaoHangPublic(
      String id, CustomerSuaThongTinGiaoHangRequest req) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

    kiemTraQuyenSua(hd);

    if (hd.getDaDoiDiaChi() == EntityDaDoiDiaChi.DA_DOI)
      throw new AppException(HttpStatus.BAD_REQUEST, "Bạn chỉ được chỉnh sửa địa chỉ 1 lần");

    String thongTinCu = moTaThongTinGiaoHang(hd);

    if (req.getHoVaTen() != null && !req.getHoVaTen().isBlank())
      hd.setHoVaTenKhachHang(req.getHoVaTen().trim());
    if (req.getSoDienThoai() != null && !req.getSoDienThoai().isBlank())
      hd.setSoDienThoaiKhachHang(req.getSoDienThoai().trim());
    if (req.getEmail() != null && !req.getEmail().isBlank())
      hd.setEmailKhachHang(chuanHoaEmail(req.getEmail()));
    String phuPhiLog = "";
    if (isCOD(hd)) {
      if (req.getDiaChiChiTiet() != null && !req.getDiaChiChiTiet().isBlank()) {
        String phuongXa =
            req.getPhuongXa() != null && !req.getPhuongXa().isBlank() ? req.getPhuongXa() : "";
        String fullAddress =
            req.getDiaChiChiTiet()
                + (phuongXa.isEmpty() ? "" : ", " + phuongXa)
                + ", "
                + req.getQuanHuyen()
                + ", "
                + req.getTinhThanh();
        hd.setDiaChiKhachHang(fullAddress);
      } else if (req.getDiaChi() != null && !req.getDiaChi().isBlank()) {
        hd.setDiaChiKhachHang(req.getDiaChi().trim());
      }
      phuPhiLog = capNhatPhiVanChuyenTheoAdmin(hd, req);
    }

    hd.setDaDoiDiaChi(EntityDaDoiDiaChi.DA_DOI);
    customerHoaDonRepository.save(hd);

    String thongTinMoi = moTaThongTinGiaoHang(hd);

    lichSuHoaDonRepository.save(
        buildLichSu(
            hd,
            "Khách hàng",
            EntityLoaiNguoiThucHien.KHACH_HANG,
            "Cập nhật thông tin giao hàng",
            "Trước: " + thongTinCu + "\nSau: " + thongTinMoi + (phuPhiLog.isEmpty() ? "" : "\n" + phuPhiLog)));

    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật thông tin giao hàng thành công");
  }

  @Override
  public ResponseObject<?> getPendingCheckoutPublic(String id) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

    if (hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.TAO_MOI)
      return new ResponseObject<>(null, HttpStatus.OK, "Đơn hàng không còn chờ thanh toán");

    Map<String, String> result = new HashMap<>();
    result.put("id", hd.getId());
    result.put("maHoaDon", hd.getMaHoaDon());
    result.put(
        "tongTien",
        hd.getTongTienSauGiam() != null
            ? hd.getTongTienSauGiam()
                .add(
                    hd.getPhiVanChuyen() != null ? hd.getPhiVanChuyen() : java.math.BigDecimal.ZERO)
                .toString()
            : "0");
    return new ResponseObject<>(result, HttpStatus.OK, "Có đơn chờ thanh toán");
  }

  @Override
  public ResponseObject<?> getCheckoutDataPublic(String id) {
    HoaDon hd =
        customerHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));

    if (hd.getTrangThaiHoaDon() != EntityTrangThaiHoaDon.TAO_MOI)
      throw new AppException(HttpStatus.BAD_REQUEST, "Đơn hàng không ở trạng thái chờ thanh toán");

    String diaChi = hd.getDiaChiKhachHang();
    String phieuGiamGiaId = hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getId() : null;
    String maPhieuGiamGia =
        hd.getPhieuGiamGia() != null ? hd.getPhieuGiamGia().getMaPhieuGiamGia() : null;

    List<CustomerDonHangSanPhamResponse> items = customerHoaDonRepository.getSanPhamByHoaDonId(id);

    CustomerCheckoutDataResponse data = new CustomerCheckoutDataResponse();
    data.setId(hd.getId());
    data.setMaHoaDon(hd.getMaHoaDon());
    data.setHoVaTen(hd.getHoVaTenKhachHang());
    data.setSoDienThoai(hd.getSoDienThoaiKhachHang());
    data.setEmail(hd.getEmailKhachHang());
    data.setGhiChu(hd.getGhiChu());
    data.setDiaChi(diaChi);
    data.setPhiVanChuyen(hd.getPhiVanChuyen());
    data.setTongTienSauGiam(hd.getTongTienSauGiam());
    data.setPhieuGiamGiaId(phieuGiamGiaId);
    data.setMaPhieuGiamGia(maPhieuGiamGia);
    data.setItems(items);

    return new ResponseObject<>(data, HttpStatus.OK, "Lấy dữ liệu thanh toán thành công");
  }

  private String capNhatPhiVanChuyenTheoAdmin(HoaDon hoaDon, CustomerSuaThongTinGiaoHangRequest request) {
    if (request.getPhiVanChuyen() == null) return "";
    java.math.BigDecimal oldPhiVanChuyen = hoaDon.getPhiVanChuyen() != null ? hoaDon.getPhiVanChuyen() : java.math.BigDecimal.ZERO;
    if (oldPhiVanChuyen.compareTo(request.getPhiVanChuyen()) == 0) return "";

    java.math.BigDecimal chenhLech = request.getPhiVanChuyen().subtract(oldPhiVanChuyen);
    hoaDon.setPhiVanChuyen(request.getPhiVanChuyen());

    java.util.Optional<ThanhToan> htttOpt = hinhThucThanhToanRepository.findByTrangThaiThanhToanAndHoaDon(EntityTrangThaiThanhToan.PENDING, hoaDon);
    if (htttOpt.isPresent()) {
      ThanhToan httt = htttOpt.get();
      httt.setSoTien(httt.getSoTien().add(chenhLech));
      hinhThucThanhToanRepository.save(httt);
    }

    java.math.BigDecimal totalAmount = (hoaDon.getTongTienSauGiam() != null ? hoaDon.getTongTienSauGiam() : java.math.BigDecimal.ZERO).add(request.getPhiVanChuyen());
    emailService.sendShippingFeeChangeEmail(
        hoaDon.getEmailKhachHang(),
        hoaDon.getMaHoaDon(),
        oldPhiVanChuyen,
        request.getPhiVanChuyen(),
        totalAmount);

    java.text.NumberFormat format = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("vi", "VN"));
    String oldShipStr = format.format(oldPhiVanChuyen);
    String newShipStr = format.format(request.getPhiVanChuyen());
    java.math.BigDecimal oldTotal = (hoaDon.getTongTienSauGiam() != null ? hoaDon.getTongTienSauGiam() : java.math.BigDecimal.ZERO).add(oldPhiVanChuyen);
    String oldTotalStr = format.format(oldTotal);
    String newTotalStr = format.format(totalAmount);

    if (chenhLech.compareTo(java.math.BigDecimal.ZERO) > 0) {
      return "Phí vận chuyển tăng từ " + oldShipStr + " lên " + newShipStr + ", tổng tiền tăng từ " + oldTotalStr + " lên " + newTotalStr;
    } else {
      return "Phí vận chuyển giảm từ " + oldShipStr + " xuống " + newShipStr + ", tổng tiền giảm từ " + oldTotalStr + " xuống " + newTotalStr;
    }
  }
}
