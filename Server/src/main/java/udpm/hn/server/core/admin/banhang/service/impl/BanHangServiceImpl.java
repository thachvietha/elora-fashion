package udpm.hn.server.core.admin.banhang.service.impl;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.dto.request.AddSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.CheckPggAndDggRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ChonKhachHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.GoiYPggRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchChinhSuaThongTinRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.TangGiamSoLuongSanPhamRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThanhToanHoaDonRequest;
import udpm.hn.server.core.admin.banhang.dto.request.UpdateThongTinNguoiNhanRequest;
import udpm.hn.server.core.admin.banhang.dto.response.DanhSachHoaDonChoResponse;
import udpm.hn.server.core.admin.banhang.dto.response.KhachHangInfoDTO;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaBanHangResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaGoiYResponse;
import udpm.hn.server.core.admin.banhang.dto.response.PhieuGiamGiaThichHopResponse;
import udpm.hn.server.core.admin.banhang.mapper.BanHangMapper;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangKhachHangRepository;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.BanHangService;
import udpm.hn.server.core.admin.banhang.service.LichSuHoaDonService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.entity.PhieuGiamGiaKhachHang;
import udpm.hn.server.entity.PhuongThucThanhToan;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.ThanhToan;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityDoiTuongApDung;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityLoaiGiamGia;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;
import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;
import udpm.hn.server.repository.DiaChiRepository;
import udpm.hn.server.repository.DotGiamGiaRepository;
import udpm.hn.server.repository.GiaoCaRepository;
import udpm.hn.server.repository.HinhThucThanhToanRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.LichSuHoaDonRepository;
import udpm.hn.server.repository.NhanVienRepository;
import udpm.hn.server.repository.PhieuGiamGiaKhachHangRepository;
import udpm.hn.server.repository.PhieuGiamGiaRepository;
import udpm.hn.server.repository.PhuongThucThanhToanRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;
import udpm.hn.server.utils.Helper;

import static udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon.GIAO_HANG;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BanHangServiceImpl implements BanHangService {
  ADBanHangRepository aDBanHangRepository;
  HoaDonChiTietRepository hoaDonChiTietRepository;
  BanHangMapper banHangMapper;
  SanPhamChiTietRepository sanPhamChiTietRepository;
  ADBanHangKhachHangRepository khachHangRepository;
  DiaChiRepository diaChiRepository;
  PhieuGiamGiaRepository phieuGiamGiaRepository;
  PhuongThucThanhToanRepository phuongThucThanhToanRepository;
  HinhThucThanhToanRepository hinhThucThanhToanRepository;
  LichSuHoaDonRepository lichSuHoaDonRepository;
  NhanVienRepository nhanVienRepository;
  LichSuHoaDonService lichSuHoaDonService;
  ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;
  DotGiamGiaRepository dotGiamGiaRepository;
  PhieuGiamGiaKhachHangRepository phieuGiamGiaKhachHangRepository;
  GiaoCaRepository giaoCaRepository;

  @Override
  public ResponseObject<?> taoHoaDonCho() {
    if (aDBanHangRepository.countHoaDonChoBanHang(
        EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE) >= 5) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Chỉ được tạo tối đa 5 hóa đơn chờ");
    }

    HoaDon hoaDon = new HoaDon();
    hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.TAO_MOI);
    aDBanHangRepository.save(hoaDon);
    lichSuHoaDonService.luuLichSuHoaDon(hoaDon, "Tạo hóa đơn chờ", null);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo hóa đơn chờ thành công");
  }

  @Override
  public ResponseObject<?> dahhSachHoaDonCho() {
    List<HoaDon> hoaDons = aDBanHangRepository.findHoaDonChoBanHang(
        EntityTrangThaiHoaDon.TAO_MOI, EntityStatus.ACTIVE);

    List<DanhSachHoaDonChoResponse> listResponse = hoaDons.stream()
        .sorted(Comparator.comparing(HoaDon::getNgayTao))
        .map(
            hoaDon -> {
              Long countChiTiet = hoaDonChiTietRepository.countByHoaDonId(hoaDon.getId());
              return banHangMapper.hoaDonToDanhSachHoaDonChoResponse(hoaDon, countChiTiet);
            })
        .toList();

    return new ResponseObject<>(
        listResponse, HttpStatus.OK, "Lấy danh sách hóa đơn chờ thành công");
  }

  @Override
  public ResponseObject<?> xoaHoaDonCho(String id) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    List<HoaDonChiTiet> list = hoaDonChiTietRepository.findByHoaDon(hoaDon);
    Map<SanPhamChiTiet, Long> mapSoLuong = new HashMap<>();
    if (!list.isEmpty()) {
      for (HoaDonChiTiet x : list) {
        SanPhamChiTiet sanPhamChiTiet = x.getSanPhamChiTiet();
        hoaDon = x.getHoaDon();
        mapSoLuong.put(
            sanPhamChiTiet, mapSoLuong.getOrDefault(sanPhamChiTiet, 0L) + x.getSoLuong());
      }
      for (Map.Entry<SanPhamChiTiet, Long> entry : mapSoLuong.entrySet()) {
        SanPhamChiTiet spct = entry.getKey();
        spct.setSoLuong(spct.getSoLuong() + entry.getValue());
      }
      sanPhamChiTietRepository.saveAll(mapSoLuong.keySet());
    }
    if (hoaDon.getTrangThai().equals(EntityStatus.ACTIVE)) {
      hoaDon.setTrangThai(EntityStatus.INACTIVE);
      aDBanHangRepository.save(hoaDon);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái để xóa hóa đơn ");
    }
    return new ResponseObject<>(null, HttpStatus.OK, "Xóa hóa đơn chờ thành công");
  }

  @Override
  public ResponseObject<?> chonSanPhamAddGioHang(SearchSanPhamBanHangRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(aDBanHangRepository.getAllChonSanPhamChoGioHang(pageable, request)),
        HttpStatus.OK,
        "Lấy thành công danh sách  sanr pham thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> themSanPhamVaoGioHang(String id, AddSanPhamGioHangRequest request) {
    HoaDon hoaDon = aDBanHangRepository
        .findById(id)
        .orElseThrow(
            () -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ"));

    Optional<SanPhamChiTiet> optionalSanPhamChiTiet;
    log.info("ma {}", request.getSanPhamChiTietId());
    if (request.getThemOrQuet()) {
      optionalSanPhamChiTiet = sanPhamChiTietRepository.findById(request.getSanPhamChiTietId());
    } else {
      optionalSanPhamChiTiet = sanPhamChiTietRepository.findByMaSanPhamChiTiet(request.getSanPhamChiTietId());
    }
    if (!optionalSanPhamChiTiet.isPresent()) {
      String errorMessage = request.getThemOrQuet() ? "Không tìm thấy sản phẩm" : "Mã sản phẩm không tồn tại";
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, errorMessage);
    }
    log.info("op {}", optionalSanPhamChiTiet.get());
    SanPhamChiTiet sanPhamChiTiet = optionalSanPhamChiTiet.get();
    if (sanPhamChiTiet.getSanPham().getTrangThai().equals(EntityStatus.INACTIVE)) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Sản phẩm đã ngưng hoạt động");
    }
    if (sanPhamChiTiet.getSoLuong() <= 0) {
      throw new AppException(HttpStatus.BAD_REQUEST, "Sản phẩm trong kho đã hết");
    }
    if (sanPhamChiTiet.getSoLuong() < request.getSoLuong()) {
      throw new AppException(
          HttpStatus.BAD_REQUEST,
          "Sản phẩm " + sanPhamChiTiet.getSanPham().getTenSanPham() + " (Mã: " + sanPhamChiTiet.getMaSanPhamChiTiet() + ") trong kho không đủ, hiện tại chỉ còn " + sanPhamChiTiet.getSoLuong() + " sản phẩm!");
    }

    lichSuHoaDonService.luuLichSuHoaDon(
        hoaDon,
        "Thêm sản phẩm",
        "Thêm sản phẩm "
            + sanPhamChiTiet.getSanPham().getTenSanPham()
            + " "
            + sanPhamChiTiet.getMaSanPhamChiTiet()
            + " vào giỏ hàng");

    List<ChiTietDotGiamGia> dsGiamGia = chiTietDotGiamGiaRepository
        .findAllByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(
            EntityTrangThaiDotGiamGia.ONGOING, sanPhamChiTiet);

    BigDecimal donGia = (dsGiamGia.isEmpty()
        ? sanPhamChiTiet.getGiaBan()
        : dsGiamGia.stream()
            .map(ChiTietDotGiamGia::getGiaSauGiam)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(dsGiamGia.size()), 0, RoundingMode.HALF_UP))
        .setScale(2, RoundingMode.HALF_UP);

    Optional<HoaDonChiTiet> hoaDonChiTietOptional = hoaDonChiTietRepository.findByHoaDonAndSanPhamChiTietAndDonGia(
        hoaDon, sanPhamChiTiet, donGia);

    if (hoaDonChiTietOptional.isEmpty()) {
      HoaDonChiTiet hoaDonChiTiet = new HoaDonChiTiet();
      hoaDonChiTiet.setHoaDon(hoaDon);
      hoaDonChiTiet.setSanPhamChiTiet(sanPhamChiTiet);
      hoaDonChiTiet.setSoLuong(request.getSoLuong());
      hoaDonChiTiet.setDonGia(donGia);
      hoaDonChiTiet.setGiaBanTruocGiam(sanPhamChiTiet.getGiaBan());
      hoaDonChiTiet.setThanhTien(donGia.multiply(BigDecimal.valueOf(request.getSoLuong())));
      hoaDonChiTietRepository.save(hoaDonChiTiet);
    } else {
      HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietOptional.get();
      Long soLuongTong = hoaDonChiTiet.getSoLuong() + request.getSoLuong();

      if (donGia.compareTo(hoaDonChiTiet.getDonGia()) != 0) {
        hoaDonChiTiet.setDonGia(donGia);
      }

      hoaDonChiTiet.setSoLuong(soLuongTong);
      hoaDonChiTiet.setGiaBanTruocGiam(sanPhamChiTiet.getGiaBan());
      hoaDonChiTiet.setThanhTien(
          hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(soLuongTong)));
      hoaDonChiTietRepository.save(hoaDonChiTiet);
    }

    sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - request.getSoLuong());
    sanPhamChiTietRepository.save(sanPhamChiTiet);

    hoaDon.setTongTienTruocGiam(aDBanHangRepository.sumAllTotalAmount(hoaDon));
    aDBanHangRepository.save(hoaDon);

    return new ResponseObject<>(null, HttpStatus.OK, "Thêm sản phẩm vào giỏ hàng thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamGioHang(String id, SearchSanPhamGioHangRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");

    return new ResponseObject<>(
        PageableObject.of(
            aDBanHangRepository.getDanhSachSanPhamGioHang(pageable, hoaDon.getId(), request)),
        HttpStatus.OK,
        "lay danh sach gio hang thanh cong");
  }

  @Override
  public ResponseObject<?> tangGiamSoLuongSanPham(
      String hoaDonChiTietId, TangGiamSoLuongSanPhamRequest request) {
    Optional<HoaDonChiTiet> hoaDonChiTietOptional = hoaDonChiTietRepository.findById(hoaDonChiTietId);
    if (!hoaDonChiTietOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn chờ ");
    }
    HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietOptional.get();
    Optional<SanPhamChiTiet> sanPhamChiTietOptional = sanPhamChiTietRepository
        .findById(hoaDonChiTiet.getSanPhamChiTiet().getId());
    if (!sanPhamChiTietOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy san pham chi tiet ");
    }
    SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
    if (sanPhamChiTiet.getSanPham().getTrangThai().equals(EntityStatus.INACTIVE)) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Sản phẩm đã ngưng hoạt động");
    }
    if (hoaDonChiTiet.getGiaBanTruocGiam().compareTo(sanPhamChiTiet.getGiaBan()) != 0) {
      if (request.getIsManualEdit() || request.getAddOrSub()) {
        return new ResponseObject<>(
            null, HttpStatus.CONFLICT, "Giá đã thay đổi không thể sửa hoặc tăng số lượng");
      }
    }
    // 98
    if (request.getIsManualEdit()) {
      Long oldSoLuong = hoaDonChiTiet.getSoLuong(); // 1
      Long newSoLuong = request.getSoLuong(); // 99
      Long diff = newSoLuong - oldSoLuong; // 98

      if (sanPhamChiTiet.getSoLuong() - diff < 0) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
            "Sản phẩm " + sanPhamChiTiet.getSanPham().getTenSanPham() + " (Mã: " + sanPhamChiTiet.getMaSanPhamChiTiet() + ") trong kho không đủ, hiện tại chỉ còn " + sanPhamChiTiet.getSoLuong() + " sản phẩm!");
      }
      hoaDonChiTiet.setSoLuong(request.getSoLuong());
      sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - diff);
      hoaDonChiTiet.setThanhTien(
          hoaDonChiTiet
              .getThanhTien()
              .add(hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(diff))));
      lichSuHoaDonService.luuLichSuHoaDon(
          hoaDonChiTiet.getHoaDon(),
          "Sửa số lượng sản phẩm ",
          sanPhamChiTiet.getSanPham().getTenSanPham() + " " + sanPhamChiTiet.getMaSanPhamChiTiet());

    } else {
      if (request.getAddOrSub()) {
        if (sanPhamChiTiet.getSoLuong() < 1) {
          return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
              "Sản phẩm " + sanPhamChiTiet.getSanPham().getTenSanPham() + " (Mã: " + sanPhamChiTiet.getMaSanPhamChiTiet() + ") trong kho không đủ, hiện tại chỉ còn " + sanPhamChiTiet.getSoLuong() + " sản phẩm!");
        }
        hoaDonChiTiet.setSoLuong(hoaDonChiTiet.getSoLuong() + 1);
        hoaDonChiTiet.setThanhTien(
            hoaDonChiTiet
                .getThanhTien()
                .add(hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(1))));
        sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - 1);
        lichSuHoaDonService.luuLichSuHoaDon(
            hoaDonChiTiet.getHoaDon(),
            "Tăng 1 số lượng sản phẩm ",
            sanPhamChiTiet.getSanPham().getTenSanPham()
                + " "
                + sanPhamChiTiet.getMaSanPhamChiTiet());

      } else {
        hoaDonChiTiet.setSoLuong(hoaDonChiTiet.getSoLuong() - 1);
        hoaDonChiTiet.setThanhTien(
            hoaDonChiTiet
                .getThanhTien()
                .subtract(hoaDonChiTiet.getDonGia().multiply(BigDecimal.valueOf(1))));
        sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + 1);
        lichSuHoaDonService.luuLichSuHoaDon(
            hoaDonChiTiet.getHoaDon(),
            "Trừ 1 số lượng sản phẩm ",
            sanPhamChiTiet.getSanPham().getTenSanPham()
                + " "
                + sanPhamChiTiet.getMaSanPhamChiTiet());
      }
    }
    sanPhamChiTietRepository.save(sanPhamChiTiet);
    hoaDonChiTietRepository.save(hoaDonChiTiet);
    BigDecimal tongTienTruocGiam = aDBanHangRepository.sumAllTotalAmount(hoaDonChiTiet.getHoaDon());
    HoaDon hoaDon = hoaDonChiTiet.getHoaDon();
    hoaDon.setTongTienTruocGiam(tongTienTruocGiam);
    aDBanHangRepository.save(hoaDon);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> xoaSanPhamGioHang(List<String> ids) {
    if (ids == null || ids.isEmpty()) {
      throw new AppException(HttpStatus.BAD_REQUEST, "Danh sách id trống");
    }

    List<HoaDonChiTiet> hoaDonChiTietList = hoaDonChiTietRepository.findAllById(ids);

    if (hoaDonChiTietList.isEmpty()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ trong hóa đơn");
    }

    Map<SanPhamChiTiet, Long> mapSoLuong = new HashMap<>();
    HoaDon hoaDon = null;
    for (HoaDonChiTiet x : hoaDonChiTietList) {
      SanPhamChiTiet sanPhamChiTiet = x.getSanPhamChiTiet();
      hoaDon = x.getHoaDon();
      lichSuHoaDonService.luuLichSuHoaDon(
          hoaDon,
          "Xóa sản phẩm ",
          sanPhamChiTiet.getSanPham().getTenSanPham() + " " + sanPhamChiTiet.getMaSanPhamChiTiet());
      mapSoLuong.put(sanPhamChiTiet, mapSoLuong.getOrDefault(sanPhamChiTiet, 0L) + x.getSoLuong());
    }

    for (Map.Entry<SanPhamChiTiet, Long> entry : mapSoLuong.entrySet()) {
      SanPhamChiTiet spct = entry.getKey();
      spct.setSoLuong(spct.getSoLuong() + entry.getValue());
    }
    sanPhamChiTietRepository.saveAll(mapSoLuong.keySet());
    hoaDonChiTietRepository.deleteAll(hoaDonChiTietList);
    BigDecimal tongTien = aDBanHangRepository.sumAllTotalAmount(hoaDon);
    hoaDon.setTongTienTruocGiam(tongTien);
    aDBanHangRepository.save(hoaDon);

    return new ResponseObject<>(null, HttpStatus.OK, "Xóa gior hangf thành công");
  }

  @Override
  public ResponseObject<?> defaultKhachVangLai(String hoaDonId) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn  ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    hoaDon.setKhachHang(null);
    hoaDon.setHoVaTenKhachHang(null);
    hoaDon.setSoDienThoaiKhachHang(null);
    hoaDon.setDiaChiKhachHang(null);
    hoaDon.setEmailKhachHang(null);

    if (hoaDon.getLoaiHoaDon() != null && hoaDon.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
      hoaDon.setPhiVanChuyen(BigDecimal.ZERO);
    } else {
      hoaDon.setLoaiHoaDon(EntityLoaiHoaDon.TAI_QUAY);
      hoaDon.setPhiVanChuyen(BigDecimal.ZERO);
    }
    aDBanHangRepository.save(hoaDon);
    return new ResponseObject<>(null, HttpStatus.OK, "Default khách hàng vãng lai thành công");
  }

  @Override
  public ResponseObject<?> chonKhachHang(String hoaDonId, ChonKhachHangRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    Optional<KhachHang> khachHangOptional = khachHangRepository.findById(request.getKhachHangId());
    if (!hoaDonOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng ");
    }
    KhachHang khachHang = khachHangOptional.get();
    if (khachHang.getTrangThai().equals(EntityStatus.INACTIVE)) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Khách hàng đã ngưng hoạt động");
    }
    hoaDon.setKhachHang(khachHang);
    hoaDon.setLoaiHoaDon(request.getLoaiHoaDon()); // Save loaiHoaDon
    if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.TAI_QUAY)) {
      hoaDon.setHoVaTenKhachHang(khachHang.getHoVaTen());
      hoaDon.setSoDienThoaiKhachHang(khachHang.getSoDienThoai());
      hoaDon.setDiaChiKhachHang(null);
      hoaDon.setEmailKhachHang(null);
      aDBanHangRepository.save(hoaDon);
    } else if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
      Optional<DiaChi> diaChiOptional = diaChiRepository.findByKhachHangAndDiaChiMacDinh(khachHang, true);
      if (diaChiOptional.isPresent()) {
        DiaChi diaChi = diaChiOptional.get();
        hoaDon.setDiaChiKhachHang(
            diaChi.getDiaChiChiTiet() + ", " + diaChi.getPhuongXa() + ", " + diaChi.getTinhThanh());
      } else {
        hoaDon.setDiaChiKhachHang(null);
      }
      hoaDon.setHoVaTenKhachHang(khachHang.getHoVaTen());
      hoaDon.setSoDienThoaiKhachHang(khachHang.getSoDienThoai());
      hoaDon.setEmailKhachHang(khachHang.getEmail());
      aDBanHangRepository.save(hoaDon);
    }

    return new ResponseObject<>(
        banHangMapper.hoaDonToChonKhachHangResponse(hoaDon),
        HttpStatus.OK,
        "Chọn khách hàng thành công");
  }

  @Override
  public ResponseObject<?> goiYPhieuGiamGia(String hoaDonId, GoiYPggRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    BigDecimal tongTien = hoaDon.getTongTienTruocGiam();
    LocalDateTime thoiGian = LocalDateTime.now();

    PhieuGiamGiaThichHopResponse totNhat = aDBanHangRepository.findPhieuHopLe(tongTien, thoiGian, request).stream()
        .max(
            Comparator.comparing(
                pgg -> {
                  if (pgg.getLoaiGiamGia() == EntityLoaiGiamGia.TIEM) {
                    return pgg.getGiaTriGiam();
                  }
                  if (pgg.getLoaiGiamGia() == EntityLoaiGiamGia.PHAN_TRAM) {
                    BigDecimal tienGiam = tongTien
                        .multiply(pgg.getGiaTriGiam())
                        .divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN);
                    return pgg.getGiamToiDa() != null
                        ? tienGiam.min(pgg.getGiamToiDa())
                        : tienGiam;
                  }
                  return BigDecimal.ZERO;
                }))
        .orElse(null);
    List<PhieuGiamGiaGoiYResponse> goiY = aDBanHangRepository.findPhieuGoiY(tongTien, thoiGian, request).stream()
        .map(
            pgg -> {
              PhieuGiamGiaGoiYResponse res = new PhieuGiamGiaGoiYResponse();
              res.setId(pgg.getId());
              res.setMaPhieuGiamGia(pgg.getMaPhieuGiamGia());
              res.setTenPhieuGiamGia(pgg.getTenPhieuGiamGia());
              res.setLoaiGiamGia(pgg.getLoaiGiamGia());
              res.setDoiTuongApDung(pgg.getDoiTuongApDung());
              res.setGiaTriGiam(pgg.getGiaTriGiam());
              res.setGiamToiDa(pgg.getGiamToiDa());
              res.setGiaTriGiamToiThieu(pgg.getGiaTriGiamToiThieu());
              res.setSoLuong(pgg.getSoLuong());
              res.setThoiGianKetThuc(pgg.getThoiGianKetThuc());
              res.setTrangThaiPhieuGiamGia(pgg.getTrangThaiPhieuGiamGia());
              res.setGoiYMuaThem(pgg.getGiaTriGiamToiThieu().subtract(tongTien));
              return res;
            })
        .collect(Collectors.toList());

    return new ResponseObject<>(
        new PhieuGiamGiaBanHangResponse(totNhat, goiY),
        HttpStatus.OK,
        "Lấy phiếu giảm giá thành công");
  }

  @Override
  public ResponseObject<?> getAllPTTT() {
    return new ResponseObject<>(
        aDBanHangRepository.getAllPTTT(), HttpStatus.OK, "Lấy PTTT thành công");
  }

  @Override
  public ResponseObject<?> getAllTTChinhSuaNguoiNhan(
      String honDonId, SearchChinhSuaThongTinRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(honDonId);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hóa đơn- không tồn tại");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    KhachHangInfoDTO dto = banHangMapper.hoaDonToKhachHangInfo(hoaDon);
    if (hoaDon.getKhachHang() != null) {
      Optional<KhachHang> khachHangOptional = khachHangRepository.findById(hoaDon.getKhachHang().getId());
      if (!khachHangOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.OK, "Khách hàng không tồn tại");
      }
      KhachHang khachHang = khachHangOptional.get();
      if (request.getPage() <= 0) {
        request.setPage(1);
      }

      Pageable pageable = Helper.createPageable(request, "ngay_tao");
      dto.setDiaChiList(
          PageableObject.of(
              khachHangRepository.getAllDiaChiKhachHangBanHang(
                  pageable, request, khachHang.getId())));
    }

    return new ResponseObject<>(dto, HttpStatus.OK, "Lấy thành công tt chỉnh sửa");
  }

  @Override
  @Transactional
  public ResponseObject<?> updateThongTinNguoiNhan(
      String honDonId, UpdateThongTinNguoiNhanRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(honDonId);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hóa đơn- không tồn tại");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (request.getDiaChiId() != null) {
      Optional<DiaChi> diaChiOptional = diaChiRepository.findById(request.getDiaChiId());
      if (!diaChiOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.OK, "Địa ch k tồn tại");
      }
      DiaChi diaChi = diaChiOptional.get();
      if (!diaChi.getDiaChiMacDinh().equals(Boolean.TRUE)) {

        khachHangRepository.resetDiaChiMacDinhBanHang(hoaDon.getKhachHang().getId());
        diaChi.setDiaChiMacDinh(true);
        diaChiRepository.save(diaChi);
      }
      hoaDon.setDiaChiKhachHang(
          diaChi.getDiaChiChiTiet() + ", " + diaChi.getPhuongXa() + ", " + diaChi.getTinhThanh());
    } else {
      hoaDon.setDiaChiKhachHang(request.getDiaChiKhachHang());
    }
    hoaDon.setHoVaTenKhachHang(Helper.normalizeSpace(request.getHoVaTenKhachHang()));
    hoaDon.setSoDienThoaiKhachHang(Helper.normalizeSpace(request.getSoDienThoaiKhachHang()));
    hoaDon.setEmailKhachHang(Helper.normalizeSpace(request.getEmailKhachHang()));
    hoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));
    aDBanHangRepository.save(hoaDon);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật thông tin người  nhận thành công ");
  }

  private String validatePhieuGiamGiaThayDoi(
      ThanhToanHoaDonRequest request, PhieuGiamGia phieuGiamGia, HoaDon hoaDon) {
    // 1. Kiểm tra điều kiện tối thiểu
    if (phieuGiamGia.getGiaTriGiamToiThieu() != null
        && hoaDon.getTongTienTruocGiam().compareTo(phieuGiamGia.getGiaTriGiamToiThieu()) < 0) {
      return "Tổng tiền hóa đơn không đủ điều kiện (chưa đạt mức tối thiểu) để áp dụng phiếu giảm giá này!";
    }
    // 2. Các check thay đổi khác
    if (request.getGiaTriGiamToiThieu() != null
        && phieuGiamGia.getGiaTriGiamToiThieu() != null
        && request.getGiaTriGiamToiThieu().compareTo(phieuGiamGia.getGiaTriGiamToiThieu()) != 0) {
      return phieuGiamGia.getMaPhieuGiamGia() + " đã thay đổi giá trị hóa đơn tối thiểu";
    }
    if (request.getLoaiGiamGia() != null
        && !request.getLoaiGiamGia().equals(phieuGiamGia.getLoaiGiamGia())) {
      return "Hình thức giảm giá của phiếu đã bị thay đổi, vui lòng tải lại trang!";
    }
    if (request.getGiaTriGiam() != null
        && phieuGiamGia.getGiaTriGiam() != null
        && request.getGiaTriGiam().compareTo(phieuGiamGia.getGiaTriGiam()) != 0) {
      return "Mức giá trị giảm của phiếu giảm giá đã bị thay đổi";
    }
    if (request.getGiamToiDa() != null
        && phieuGiamGia.getGiamToiDa() != null
        && request.getGiamToiDa().compareTo(phieuGiamGia.getGiamToiDa()) != 0) {
      return "Mức giảm tối đa của phiếu giảm giá đã bị thay đổi";
    }
    if (request.getDoiTuongApDung() != null
        && !request.getDoiTuongApDung().equals(phieuGiamGia.getDoiTuongApDung())) {
      return "Đối tượng áp dụng của phiếu giảm giá đã bị thay đổi!";
    }

    // 3. Kiểm tra số tiền giảm giá request gửi lên có khớp với tính toán thực tế
    // không
    if (request.getSoTienGiamGia() != null) {
      BigDecimal expectedTienGiam = BigDecimal.ZERO;
      if (EntityLoaiGiamGia.PHAN_TRAM.equals(phieuGiamGia.getLoaiGiamGia())) {
        BigDecimal giam = hoaDon
            .getTongTienTruocGiam()
            .multiply(phieuGiamGia.getGiaTriGiam())
            .divide(new BigDecimal(100));
        if (phieuGiamGia.getGiamToiDa() != null
            && giam.compareTo(phieuGiamGia.getGiamToiDa()) > 0) {
          expectedTienGiam = phieuGiamGia.getGiamToiDa();
        } else {
          expectedTienGiam = giam;
        }
      } else {
        expectedTienGiam = phieuGiamGia.getGiaTriGiam();
      }
      if (expectedTienGiam.compareTo(hoaDon.getTongTienTruocGiam()) > 0) {
        expectedTienGiam = hoaDon.getTongTienTruocGiam();
      }
      if (expectedTienGiam.compareTo(request.getSoTienGiamGia()) != 0) {
        BigDecimal clientSent = request.getSoTienGiamGia();
        java.text.NumberFormat format = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("vi", "VN"));
        String expectedStr = format.format(expectedTienGiam);
        String clientStr = format.format(clientSent);
        String direction = expectedTienGiam.compareTo(clientSent) > 0 ? "tăng" : "giảm";
        BigDecimal diff = expectedTienGiam.subtract(clientSent).abs();
        String diffStr = format.format(diff);

        return "Số tiền giảm giá đã thay đổi từ " + clientStr + " thành " + expectedStr + " (" + direction + " " + diffStr + "), vui lòng tải lại trang!";
      }
    }

    return null;
  }

  @Override
  @Transactional
  public ResponseObject<?> thanhToan(String hoaDonId, ThanhToanHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hóa đơn không tồn tại");
    }
    HoaDon hoaDon = hoaDonOptional.get();

    List<HoaDonChiTiet> listHdct = hoaDonChiTietRepository.findByHoaDon(hoaDon);
    if (listHdct.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Giỏ hàng trống, không thể thanh toán");
    }
    for (HoaDonChiTiet hdct : listHdct) {
      if (hdct.getSanPhamChiTiet().getSanPham().getTrangThai().equals(EntityStatus.INACTIVE) ||
          hdct.getSanPhamChiTiet().getTrangThai().equals(EntityStatus.INACTIVE)) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
            "Sản phẩm " + hdct.getSanPhamChiTiet().getSanPham().getTenSanPham()
                + " đã ngưng hoạt động. Vui lòng xóa khỏi giỏ hàng.");
      }
    }

    NhanVien nhanVien = null;
    String idUser = Helper.getIdUser();
    log.info("idUser: " + idUser);
    if (idUser != null) {
      Optional<NhanVien> nhanVienOptional = nhanVienRepository.findById(idUser);
      if (!nhanVienOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Nhân viên không tồn tại");
      }
      nhanVien = nhanVienOptional.get();
    }
    Optional<PhuongThucThanhToan> phuongThucThanhToanOptional = phuongThucThanhToanRepository
        .findById(request.getPhuongThucThanhToanId());
    if (!phuongThucThanhToanOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "PTTT không tồn tại");
    }
    PhuongThucThanhToan phuongThucThanhToan = phuongThucThanhToanOptional.get();
    if (hoaDon.getKhachHang() != null) {
      Optional<KhachHang> khachHangOptional = khachHangRepository.findById(hoaDon.getKhachHang().getId());
      if (!khachHangOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khách hàng không tồn tại");
      }
      KhachHang khachHang = khachHangOptional.get();
      if (khachHang.getTrangThai().equals(EntityStatus.INACTIVE)) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khách hàng đã ngưng hoạt động");
      }
      if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
        Optional<DiaChi> diaChiOptional = diaChiRepository.findByKhachHangAndDiaChiMacDinh(khachHang, true);
        if (!diaChiOptional.isPresent()) {
          return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Khách hàng chưa có địa chỉ mặc định ");
        }
        DiaChi diaChi = diaChiOptional.get();
        if (diaChi.getTrangThai().equals(EntityStatus.INACTIVE)) {
          return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Địa chỉ mặc định đã ngưng hoạt động");
        }
        if (!diaChi.getTinhThanh().equals(request.getTinhThanh())
            && !diaChi.getPhuongXa().equals(request.getPhuongXa())
            && !diaChi
                .getDiaChiChiTiet()
                .toLowerCase()
                .equals(request.getDiaChiChiTiet().toLowerCase())) {
          return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Địa chỉ mặc định đã bị thay đổi ");
        }
      }
    }
    if (request.getPhieuGiamGiaId() != null) {
      Optional<PhieuGiamGia> phieuGiamGiaOptional = phieuGiamGiaRepository.findById(request.getPhieuGiamGiaId());
      if (!phieuGiamGiaOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiếu giảm giá không tồn tại");
      }
      PhieuGiamGia phieuGiamGia = phieuGiamGiaOptional.get();
      if (phieuGiamGia.getTrangThai().equals(EntityStatus.INACTIVE)) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá đã bị hủy");
      }
      LocalDateTime hienTai = LocalDateTime.now();
      LocalDateTime batDau = phieuGiamGia.getThoiGianBatDau();
      LocalDateTime ketThuc = phieuGiamGia.getThoiGianKetThuc();
      if ((hienTai.isAfter(batDau) || hienTai.isEqual(batDau))
          && (hienTai.isBefore(ketThuc) || hienTai.isEqual(ketThuc))) {
        String errorMsg = validatePhieuGiamGiaThayDoi(request, phieuGiamGia, hoaDon);
        if (errorMsg != null) {
          return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, errorMsg);
        }
        if (phieuGiamGia.getDoiTuongApDung().equals(EntityDoiTuongApDung.CA_NHAN)) {
          Optional<PhieuGiamGiaKhachHang> phieuGiamGiaKhachHangOptional = phieuGiamGiaKhachHangRepository
              .findByKhachHangAndPhieuGiamGia(
                  hoaDon.getKhachHang(), phieuGiamGia);
          if (!phieuGiamGiaKhachHangOptional.isPresent()) {
            return new ResponseObject<>(
                null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá cá nhân không tồn tại");
          }
          PhieuGiamGiaKhachHang phieuGiamGiaKhachHang = phieuGiamGiaKhachHangOptional.get();
          if (phieuGiamGiaKhachHang.getTrangThai().equals(EntityStatus.INACTIVE)) {
            return new ResponseObject<>(
                null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá cá nhân đã bị hủy");
          }
          phieuGiamGiaKhachHang.setTrangThai(EntityStatus.INACTIVE);
          phieuGiamGiaKhachHangRepository.save(phieuGiamGiaKhachHang);
          if (phieuGiamGia.getSoLuong() != null) {
            phieuGiamGia.setSoLuong(phieuGiamGia.getSoLuong() - 1);
          }
          phieuGiamGia.setSoLuongSuDung(phieuGiamGia.getSoLuongSuDung() + 1);
          phieuGiamGiaRepository.save(phieuGiamGia);
        } else {
          if (phieuGiamGia.getSoLuong() != null) {
            if (phieuGiamGia.getSoLuong() <= 0) {
              return new ResponseObject<>(
                  null,
                  HttpStatus.BAD_REQUEST,
                  " Số lượng mã " + phieuGiamGia.getMaPhieuGiamGia() + "phiếu giảm giá đã hết");
            }
            phieuGiamGia.setSoLuong(phieuGiamGia.getSoLuong() - 1);
            phieuGiamGia.setSoLuongSuDung(phieuGiamGia.getSoLuongSuDung() + 1);
            phieuGiamGiaRepository.save(phieuGiamGia);
          } else {
            phieuGiamGia.setSoLuongSuDung(phieuGiamGia.getSoLuongSuDung() + 1);
            phieuGiamGiaRepository.save(phieuGiamGia);
          }
        }
        hoaDon.setPhieuGiamGia(phieuGiamGia);
        hoaDon.setTongTienGiamGia(request.getSoTienGiamGia());
      } else {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá đã hết hiệu lực ");
      }
    }
    if (hoaDon.getSoDienThoaiKhachHang() == null && hoaDon.getHoVaTenKhachHang() == null) {
      hoaDon.setSoDienThoaiKhachHang(null);
      hoaDon.setHoVaTenKhachHang(null);
    }
    hoaDon.setNhanVien(nhanVien);
    hoaDon.setLoaiHoaDon(request.getLoaiHoaDon());
    BigDecimal phiVanChuyen = BigDecimal.ZERO;
    if (request.getLoaiHoaDon() != null
        && request
            .getLoaiHoaDon()
            .equals(GIAO_HANG)) {
      phiVanChuyen = request.getPhiVanChuyen() != null ? request.getPhiVanChuyen() : BigDecimal.ZERO;
      hoaDon.setPhiVanChuyen(phiVanChuyen);
    } else {
      hoaDon.setPhiVanChuyen(BigDecimal.ZERO);
    }
    hoaDon.setTongTienSauGiam(hoaDon.getTongTienTruocGiam().subtract(request.getSoTienGiamGia()));
    LocalDateTime now = LocalDateTime.now();

    if (phuongThucThanhToan.getMaPhuongThuc().contains("PAY_COD")
        && hoaDon.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
      ThanhToan hinhThucThanhToan = new ThanhToan();
      hinhThucThanhToan.setPhuongThucThanhToan(phuongThucThanhToan);
      hinhThucThanhToan.setThoiGianThanhToan(now);
      BigDecimal tongTienCanThanhToan = hoaDon
          .getTongTienSauGiam()
          .add(hoaDon.getPhiVanChuyen() != null ? hoaDon.getPhiVanChuyen() : BigDecimal.ZERO);
      hinhThucThanhToan.setSoTien(tongTienCanThanhToan);
      hinhThucThanhToan.setHinhThucThucTe(EntityHinhThucThucTe.TIEN_MAT);
      hinhThucThanhToan.setHoaDon(hoaDon);
      hinhThucThanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.PENDING);
      hinhThucThanhToanRepository.save(hinhThucThanhToan);
    } else {
      hoaDon.setThoiGianThanhToan(now);
      if (request.getCaHai().equals(Boolean.FALSE)) {
        boolean tmCk = request.getTienMat() != null;
        ThanhToan hinhThucThanhToan = new ThanhToan();
        hinhThucThanhToan.setPhuongThucThanhToan(phuongThucThanhToan);
        hinhThucThanhToan.setThoiGianThanhToan(now);
        hinhThucThanhToan.setSoTien(tmCk ? request.getTienMat() : request.getTienCk());
        hinhThucThanhToan.setHinhThucThucTe(
            tmCk ? EntityHinhThucThucTe.TIEN_MAT : EntityHinhThucThucTe.CHUYEN_KHOAN);
        hinhThucThanhToan.setHoaDon(hoaDon);
        hinhThucThanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.SUCCESS);
        hinhThucThanhToanRepository.save(hinhThucThanhToan);
      } else {
        ThanhToan hinhThucThanhToan = new ThanhToan();
        hinhThucThanhToan.setPhuongThucThanhToan(phuongThucThanhToan);
        hinhThucThanhToan.setThoiGianThanhToan(now);
        hinhThucThanhToan.setSoTien(request.getTienMat());
        hinhThucThanhToan.setHinhThucThucTe(EntityHinhThucThucTe.TIEN_MAT);
        hinhThucThanhToan.setHoaDon(hoaDon);
        hinhThucThanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.SUCCESS);
        hinhThucThanhToanRepository.save(hinhThucThanhToan);

        ThanhToan hinhThucThanhToan1 = new ThanhToan();
        hinhThucThanhToan1.setPhuongThucThanhToan(phuongThucThanhToan);
        hinhThucThanhToan1.setThoiGianThanhToan(now);
        hinhThucThanhToan1.setSoTien(request.getTienCk());
        hinhThucThanhToan1.setHinhThucThucTe(EntityHinhThucThucTe.CHUYEN_KHOAN);
        hinhThucThanhToan1.setHoaDon(hoaDon);
        hinhThucThanhToan1.setTrangThaiThanhToan(EntityTrangThaiThanhToan.SUCCESS);
        hinhThucThanhToanRepository.save(hinhThucThanhToan1);
      }
    }
    if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.TAI_QUAY)) {
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HOAN_THANH);

      hoaDon.setThoiGianHoanThanh(now);
      LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
      lichSuHoaDon.setHoaDon(hoaDon);
      lichSuHoaDon.setThoiGianHanhDong(now);
      lichSuHoaDon.setHanhDong("Đã hoàn thành");
      lichSuHoaDonRepository.save(lichSuHoaDon);
    } else if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_XAC_NHAN);

      hoaDon.setPhiVanChuyen(request.getPhiVanChuyen());
      LichSuHoaDon lichSuHoaDon = new LichSuHoaDon();
      lichSuHoaDon.setHoaDon(hoaDon);
      lichSuHoaDon.setThoiGianHanhDong(now);
      lichSuHoaDon.setHanhDong("Chờ xác nhận");
      lichSuHoaDonRepository.save(lichSuHoaDon);
      LichSuHoaDon lichSuHoaDon1 = new LichSuHoaDon();
      lichSuHoaDon1.setHoaDon(hoaDon);
      LocalDateTime now1=LocalDateTime.now();
      lichSuHoaDon1.setThoiGianHanhDong(now1);
      lichSuHoaDon1.setHanhDong("Đã xác nhận");
      lichSuHoaDonRepository.save(lichSuHoaDon1);
    }
    aDBanHangRepository.save(hoaDon);
    lichSuHoaDonService.luuLichSuHoaDon(hoaDon, "Thanh toán hóa đơn", null);
    return new ResponseObject<>(null, HttpStatus.OK, "Thanh toán hóa đơn thành công");
  }

  @Override
  public ResponseObject<?> checkPgg(String pggId) {
    Optional<PhieuGiamGia> phieuGiamGiaOptional = phieuGiamGiaRepository.findById(pggId);
    if (!phieuGiamGiaOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.OK, "Phiếu giảm giá không tồn tại");
    }
    PhieuGiamGia phieuGiamGia = phieuGiamGiaOptional.get();
    if (!phieuGiamGia.getTrangThaiPhieuGiamGia().equals(EntityTrangThaiPhieuGiamGia.HET_HAN)) {
      if (phieuGiamGia.getSoLuong() != null) {
        if (phieuGiamGia.getSoLuong() <= 0) {
          return new ResponseObject<>(
              banHangMapper.phieuGiamGiaToResponse(phieuGiamGia),
              HttpStatus.BAD_REQUEST,
              " Số lượng phiếu giảm giá đã hết");
        }
        if (phieuGiamGia.getTrangThai().equals(EntityStatus.INACTIVE)) {
          return new ResponseObject<>(
              banHangMapper.phieuGiamGiaToResponse(phieuGiamGia),
              HttpStatus.BAD_REQUEST,
              " Đã bị hủy");
        }
      }
      return new ResponseObject<>(
          banHangMapper.phieuGiamGiaToResponse(phieuGiamGia),
          HttpStatus.OK,
          "Phiểu giảm giá còn hiệu lực");
    } else {
      return new ResponseObject<>(
          banHangMapper.phieuGiamGiaToResponse(phieuGiamGia),
          HttpStatus.BAD_REQUEST,
          "Đã hết hiệu lực ");
    }
  }

  @Override
  public ResponseObject<?> checkDgg(CheckPggAndDggRequest request) {
    if (request.getDggId() != null && !request.getDggId().isEmpty()) {
      List<DotGiamGia> dotGiamGiaList = dotGiamGiaRepository.findAllById(request.getDggId());

      for (DotGiamGia dgg : dotGiamGiaList) {
        if (dgg.getTrangThaiDotGiamGia() == EntityTrangThaiDotGiamGia.EXPIRED
            || dgg.getTrangThaiDotGiamGia() == EntityTrangThaiDotGiamGia.CANCELLED) {
          return new ResponseObject<>(
              banHangMapper.dotGiamGiaToCheckDotGiamGiaResponse(dgg),
              HttpStatus.CONFLICT,
              "Đợt giảm giá đã bị hủy hoặc kết thúc");
        }
      }
    }
    return new ResponseObject<>(null, HttpStatus.OK, "Đợt giảm giá còn hiệu lực");
  }

  @Override
  public ResponseObject<?> checkThongTin(String hoaDonId, ThanhToanHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hóa đơn không tồn tại");
    }
    HoaDon hoaDon = hoaDonOptional.get();

    List<HoaDonChiTiet> listHdct = hoaDonChiTietRepository.findByHoaDon(hoaDon);
    if (listHdct.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Giỏ hàng trống, không thể thanh toán");
    }
    for (HoaDonChiTiet hdct : listHdct) {
      if (hdct.getSanPhamChiTiet().getSanPham().getTrangThai().equals(EntityStatus.INACTIVE) ||
          hdct.getSanPhamChiTiet().getTrangThai().equals(EntityStatus.INACTIVE)) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
            "Sản phẩm " + hdct.getSanPhamChiTiet().getSanPham().getTenSanPham()
                + " đã ngưng hoạt động. Vui lòng xóa khỏi giỏ hàng.");
      }
    }

    if (request.getTongTienHangFrontend() != null) {
      if (hoaDon.getTongTienTruocGiam().compareTo(request.getTongTienHangFrontend()) != 0) {
        return new ResponseObject<>(null, HttpStatus.CONFLICT, "PRICE_CHANGED");
      }
    }

    if (hoaDon.getKhachHang() != null) {
      Optional<KhachHang> khachHangOptional = khachHangRepository.findById(hoaDon.getKhachHang().getId());
      if (!khachHangOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khách hàng không tồn tại");
      }
      KhachHang khachHang = khachHangOptional.get();
      if (khachHang.getTrangThai().equals(EntityStatus.INACTIVE)) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khách hàng đã ngưng hoạt động");
      }
      if (request.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
        Optional<DiaChi> diaChiOptional = diaChiRepository.findByKhachHangAndDiaChiMacDinh(khachHang, true);
        if (!diaChiOptional.isPresent()) {
          return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Khách hàng chưa có địa chỉ mặc định ");
        }
        DiaChi diaChi = diaChiOptional.get();
        if (diaChi.getTrangThai().equals(EntityStatus.INACTIVE)) {
          return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Địa chỉ mặc định đã ngưng hoạt động");
        }
        if (!diaChi.getTinhThanh().equals(request.getTinhThanh())
            && !diaChi.getPhuongXa().equals(request.getPhuongXa())
            && !diaChi
                .getDiaChiChiTiet()
                .toLowerCase()
                .equals(request.getDiaChiChiTiet().toLowerCase())) {
          return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Địa chỉ mặc định đã bị thay đổi ");
        }
      }
    }
    if (request.getPhieuGiamGiaId() != null) {
      Optional<PhieuGiamGia> phieuGiamGiaOptional = phieuGiamGiaRepository.findById(request.getPhieuGiamGiaId());
      if (!phieuGiamGiaOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Phiếu giảm giá không tồn tại");
      }
      PhieuGiamGia phieuGiamGia = phieuGiamGiaOptional.get();
      if (phieuGiamGia.getTrangThai().equals(EntityStatus.INACTIVE)) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá " + phieuGiamGia.getTenPhieuGiamGia() +" "+ phieuGiamGia.getMaPhieuGiamGia() + " đã bị hủy");
      }
      LocalDateTime hienTai = LocalDateTime.now();
      LocalDateTime batDau = phieuGiamGia.getThoiGianBatDau();
      LocalDateTime ketThuc = phieuGiamGia.getThoiGianKetThuc();
      if ((hienTai.isAfter(batDau) || hienTai.isEqual(batDau))
          && (hienTai.isBefore(ketThuc) || hienTai.isEqual(ketThuc))) {
        String errorMsg = validatePhieuGiamGiaThayDoi(request, phieuGiamGia, hoaDon);
        if (errorMsg != null) {
          return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, errorMsg);
        }
        if (phieuGiamGia.getDoiTuongApDung().equals(EntityDoiTuongApDung.CA_NHAN)) {
          Optional<PhieuGiamGiaKhachHang> phieuGiamGiaKhachHangOptional = phieuGiamGiaKhachHangRepository
              .findByKhachHangAndPhieuGiamGia(
                  hoaDon.getKhachHang(), phieuGiamGia);
          if (!phieuGiamGiaKhachHangOptional.isPresent()) {
            return new ResponseObject<>(
                null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá cá nhân không tồn tại");
          }
          PhieuGiamGiaKhachHang phieuGiamGiaKhachHang = phieuGiamGiaKhachHangOptional.get();
          if (phieuGiamGiaKhachHang.getTrangThai().equals(EntityStatus.INACTIVE)) {
            return new ResponseObject<>(
                null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá cá nhân đã bị hủy");
          }

        } else {
          if (phieuGiamGia.getSoLuong() != null) {
            if (phieuGiamGia.getSoLuong() <= 0) {
              return new ResponseObject<>(
                  null,
                  HttpStatus.BAD_REQUEST,
                  " Số lượng mã " + phieuGiamGia.getMaPhieuGiamGia() + "phiếu giảm giá đã hết");
            }
          }
        }

      } else {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Phiếu giảm giá đã hết hiệu lực ");
      }
    }

    return new ResponseObject<>(null, HttpStatus.OK, "ok");
  }

  @Override
  public ResponseObject<?> updateLoaiHoaDon(String hoaDonId, String loaiHoaDon) {
    Optional<HoaDon> hoaDonOptional = aDBanHangRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hóa đơn không tồn tại");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    hoaDon.setLoaiHoaDon(EntityLoaiHoaDon.valueOf(loaiHoaDon));
    aDBanHangRepository.save(hoaDon);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật loại hóa đơn thành công");
  }
}

