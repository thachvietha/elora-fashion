package udpm.hn.server.core.admin.sanpham.service.impl;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.banhang.service.DotGiamGiaGioHangService;
import udpm.hn.server.core.admin.sanpham.dto.request.AddSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.AddSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.UpdateSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamChiTietDetailResponse;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamDetailResponse;
import udpm.hn.server.core.admin.sanpham.dto.response.SanPhamResponse;
import udpm.hn.server.core.admin.sanpham.repository.ADSanPhamChiTietRepository;
import udpm.hn.server.core.admin.sanpham.repository.ADSanPhamRepository;
import udpm.hn.server.core.admin.sanpham.service.SanPhamService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.ChatLieu;
import udpm.hn.server.entity.CoAo;
import udpm.hn.server.entity.HinhAnh;
import udpm.hn.server.entity.HoaTiet;
import udpm.hn.server.entity.Khoa;
import udpm.hn.server.entity.KichCo;
import udpm.hn.server.entity.MauSac;
import udpm.hn.server.entity.OngTayAo;
import udpm.hn.server.entity.SanPham;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.ThuongHieu;
import udpm.hn.server.entity.XuatXu;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.ChatLieuRepository;
import udpm.hn.server.repository.CoAoRepository;
import udpm.hn.server.repository.HinhAnhRepository;
import udpm.hn.server.repository.HoaTietRepository;
import udpm.hn.server.repository.KhoaRepository;
import udpm.hn.server.repository.KichCoRepository;
import udpm.hn.server.repository.MauSacRepository;
import udpm.hn.server.repository.OngTayAoRepository;
import udpm.hn.server.repository.ThuongHieuRepository;
import udpm.hn.server.repository.XuatXuRepository;
import udpm.hn.server.repository.KieuDangRepository;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;
import udpm.hn.server.utils.QRCodeGenerator;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SanPhamServiceImpl implements SanPhamService {

  ADSanPhamRepository sanPhamRepository;
  ADSanPhamChiTietRepository sanPhamChiTietRepository;
  HinhAnhRepository hinhAnhRepository;
  ThuongHieuRepository thuongHieuRepository;
  XuatXuRepository xuatXuRepository;
  ChatLieuRepository chatLieuRepository;
  CoAoRepository coAoRepository;
  OngTayAoRepository ongTayAoRepository;
  KhoaRepository khoaRepository;
  HoaTietRepository hoaTietRepository;
  MauSacRepository mauSacRepository;
  KichCoRepository kichCoRepository;
  KieuDangRepository kieuDangRepository;
  UpdateGiaSanPhamChiTietServiceImpl updateGiaSanPhamChiTietService;
  DotGiamGiaGioHangService dotGiamGiaGioHangService;

  @Override
  public ResponseObject<?> getAllSanPham(SearchSanPhamRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(sanPhamRepository.getAllSanPham(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách sản phẩm thành công");
  }

  @Override
  public ResponseObject<?> getSoLuongTrangThai(SearchSanPhamRequest request) {
    Map<String, Long> counts = new LinkedHashMap<>();
    counts.put(
        "soLuongKinhDoanh",
        Optional.ofNullable(
                sanPhamRepository.countByFiltersAndTrangThai(
                    request, EntityStatus.ACTIVE.ordinal()))
            .orElse(0L));
    counts.put(
        "soLuongNgungKinhDoanh",
        Optional.ofNullable(
                sanPhamRepository.countByFiltersAndTrangThai(
                    request, EntityStatus.INACTIVE.ordinal()))
            .orElse(0L));
    return new ResponseObject<>(
        counts, HttpStatus.OK, "Lấy số lượng trạng thái sản phẩm thành công");
  }

  @Override
  public ResponseObject<?> changeStatusSanPham(String id) {
    Optional<SanPham> sanPhamOptional = sanPhamRepository.findById(id);
    if (sanPhamOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại");
    }
    SanPham sanPham = sanPhamOptional.get();
    EntityStatus newStatus =
        EntityStatus.ACTIVE.equals(sanPham.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE;
    sanPham.setTrangThai(newStatus);
    sanPhamRepository.save(sanPham);

    // cascade status to all variants
    List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(id);
    for (SanPhamChiTiet variant : variants) {
      variant.setTrangThai(newStatus);
    }
    sanPhamChiTietRepository.saveAll(variants);

    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái sản phẩm thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelSanPham(SearchSanPhamRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("San pham");
      Row header = sheet.createRow(0);
      String[] headers = {
        "STT",
        "Mã sản phẩm",
        "Tên sản phẩm",
        "Thương hiệu",
        "Chất liệu",
        "Xuất xứ",
        "Số lượng tồn",
        "Trạng thái"
      };
      for (int i = 0; i < headers.length; i++) {
        header.createCell(i).setCellValue(headers[i]);
      }
      List<SanPhamResponse> data = sanPhamRepository.getAllSanPhamForExport(request);
      for (int i = 0; i < data.size(); i++) {
        SanPhamResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaSanPham());
        row.createCell(2).setCellValue(item.getTenSanPham());
        row.createCell(3)
            .setCellValue(item.getTenThuongHieu() == null ? "" : item.getTenThuongHieu());
        row.createCell(4).setCellValue(item.getTenChatLieu() == null ? "" : item.getTenChatLieu());
        row.createCell(5).setCellValue(item.getTenXuatXu() == null ? "" : item.getTenXuatXu());
        row.createCell(6).setCellValue(item.getSoLuongTon() == null ? 0 : item.getSoLuongTon());
        row.createCell(7)
            .setCellValue(
                EntityStatus.ACTIVE.ordinal() == item.getTrangThai()
                    ? "Kinh doanh"
                    : "Ngừng kinh doanh");
      }
      for (int i = 0; i < headers.length; i++) {
        sheet.autoSizeColumn(i);
      }
      workbook.write(out);
      return ResponseObject.successForward(out.toByteArray(), "Xuất Excel thành công");
    } catch (Exception e) {
      return ResponseObject.errorForward("Xuất Excel thất bại", HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @Override
  @Transactional
  public ResponseObject<?> addSanPham(AddSanPhamRequest request) {
    String tenSanPham = ProductValidationUtils.normalizeName(request.getTenSanPham());
    Optional<String> validationError = validateNewProduct(request, tenSanPham);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }

    SanPham sanPham = new SanPham();
    sanPham.setMaSanPham(generateMaSanPham());
    sanPham.setTenSanPham(tenSanPham);
    sanPham.setMoTa(request.getMoTa() == null ? null : request.getMoTa().trim());

    if (request.getThuongHieuId() != null) {
      ThuongHieu thuongHieu = new ThuongHieu();
      thuongHieu.setId(request.getThuongHieuId());
      sanPham.setThuongHieu(thuongHieu);
    }
    if (request.getXuatXuId() != null) {
      XuatXu xuatXu = new XuatXu();
      xuatXu.setId(request.getXuatXuId());
      sanPham.setXuatXu(xuatXu);
    }
    if (request.getChatLieuId() != null) {
      ChatLieu chatLieu = new ChatLieu();
      chatLieu.setId(request.getChatLieuId());
      sanPham.setChatLieu(chatLieu);
    }
    if (request.getCoAoId() != null) {
      CoAo coAo = new CoAo();
      coAo.setId(request.getCoAoId());
      sanPham.setCoAo(coAo);
    }
    if (request.getKieuDangId() != null) {
      udpm.hn.server.entity.KieuDang kieuDang = new udpm.hn.server.entity.KieuDang();
      kieuDang.setId(request.getKieuDangId());
      sanPham.setKieuDang(kieuDang);
    }
    if (request.getTayAoId() != null) {
      OngTayAo ongTayAo = new OngTayAo();
      ongTayAo.setId(request.getTayAoId());
      sanPham.setOngTayAo(ongTayAo);
    }
    if (request.getKhoaId() != null) {
      Khoa khoa = new Khoa();
      khoa.setId(request.getKhoaId());
      sanPham.setKhoa(khoa);
    }
    if (request.getHoaTietId() != null) {
      HoaTiet hoaTiet = new HoaTiet();
      hoaTiet.setId(request.getHoaTietId());
      sanPham.setHoaTiet(hoaTiet);
    }

    SanPham savedSanPham = sanPhamRepository.save(sanPham);

    for (AddSanPhamRequest.ChiTietSanPhamRequest chiTiet : request.getChiTietList()) {
      SanPhamChiTiet spct = new SanPhamChiTiet();
      String maSPCT = generateMaSanPhamChiTiet();
      spct.setMaSanPhamChiTiet(maSPCT);
      spct.setSanPham(savedSanPham);
      spct.setSoLuong(chiTiet.getSoLuong());
      spct.setGiaBan(chiTiet.getGiaBan());

      if (chiTiet.getMauSacId() != null) {
        MauSac mauSac = new MauSac();
        mauSac.setId(chiTiet.getMauSacId());
        spct.setMauSac(mauSac);
      }
      if (chiTiet.getKichCoId() != null) {
        KichCo kichCo = new KichCo();
        kichCo.setId(chiTiet.getKichCoId());
        spct.setKichCo(kichCo);
      }

      SanPhamChiTiet savedChiTiet = sanPhamChiTietRepository.save(spct);
      saveImages(savedChiTiet, chiTiet.getDanhSachAnh());
    }

    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo sản phẩm thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> updateSanPhamVaBienThe(String id, AddSanPhamRequest request) {
    Optional<SanPham> existingProduct = sanPhamRepository.findById(id);
    if (existingProduct.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại");
    }

    String tenSanPham = ProductValidationUtils.normalizeName(request.getTenSanPham());
    Optional<String> validationError = validateProductPayload(request, tenSanPham, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }

    SanPham sanPham = existingProduct.get();
    sanPham.setTenSanPham(tenSanPham);
    sanPham.setMoTa(request.getMoTa() == null ? null : request.getMoTa().trim());
    applyProductAttributes(sanPham, request);
    sanPhamRepository.save(sanPham);

    for (AddSanPhamRequest.ChiTietSanPhamRequest detail : request.getChiTietList()) {
      SanPhamChiTiet sanPhamChiTiet =
          sanPhamChiTietRepository
              .findBySanPhamIdAndMauSacIdAndKichCoId(id, detail.getMauSacId(), detail.getKichCoId())
              .orElseGet(
                  () -> {
                    SanPhamChiTiet newDetail = new SanPhamChiTiet();
                    newDetail.setMaSanPhamChiTiet(generateMaSanPhamChiTiet());
                    newDetail.setSanPham(sanPham);
                    return newDetail;
                  });

      // id còn null nghĩa là biến thể vừa được tạo mới trong lần cập nhật này
      boolean laBienTheMoi = sanPhamChiTiet.getId() == null;

      MauSac mauSac = new MauSac();
      mauSac.setId(detail.getMauSacId());
      sanPhamChiTiet.setMauSac(mauSac);
      KichCo kichCo = new KichCo();
      kichCo.setId(detail.getKichCoId());
      sanPhamChiTiet.setKichCo(kichCo);
      sanPhamChiTiet.setSoLuong(detail.getSoLuong());
      sanPhamChiTiet.setGiaBan(detail.getGiaBan());

      SanPhamChiTiet savedDetail = sanPhamChiTietRepository.save(sanPhamChiTiet);
      if (laBienTheMoi && EntityStatus.INACTIVE.equals(sanPham.getTrangThai())) {
        savedDetail.setTrangThai(EntityStatus.INACTIVE);
        savedDetail = sanPhamChiTietRepository.save(savedDetail);
      }
      hinhAnhRepository.deleteBySanPhamChiTietId(savedDetail.getId());
      saveImages(savedDetail, detail.getDanhSachAnh());
    }

    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật sản phẩm và biến thể thành công");
  }

  private void applyProductAttributes(SanPham sanPham, AddSanPhamRequest request) {
    ThuongHieu thuongHieu = new ThuongHieu();
    thuongHieu.setId(request.getThuongHieuId());
    sanPham.setThuongHieu(thuongHieu);

    XuatXu xuatXu = new XuatXu();
    xuatXu.setId(request.getXuatXuId());
    sanPham.setXuatXu(xuatXu);

    ChatLieu chatLieu = new ChatLieu();
    chatLieu.setId(request.getChatLieuId());
    sanPham.setChatLieu(chatLieu);

    CoAo coAo = new CoAo();
    coAo.setId(request.getCoAoId());
    sanPham.setCoAo(coAo);

    if (request.getKieuDangId() != null) {
      udpm.hn.server.entity.KieuDang kieuDang = new udpm.hn.server.entity.KieuDang();
      kieuDang.setId(request.getKieuDangId());
      sanPham.setKieuDang(kieuDang);
    }

    OngTayAo tayAo = new OngTayAo();
    tayAo.setId(request.getTayAoId());
    sanPham.setOngTayAo(tayAo);

    Khoa khoa = new Khoa();
    khoa.setId(request.getKhoaId());
    sanPham.setKhoa(khoa);

    HoaTiet hoaTiet = new HoaTiet();
    hoaTiet.setId(request.getHoaTietId());
    sanPham.setHoaTiet(hoaTiet);
  }

  private String generateMaSanPham() {
    int sequence = Optional.ofNullable(sanPhamRepository.getNextMaSanPhamSequence()).orElse(1);
    String maSanPham = "SP" + sequence;
    while (sanPhamRepository.existsByMaSanPham(maSanPham)) {
      sequence++;
      maSanPham = "SP" + sequence;
    }
    return maSanPham;
  }

  private String generateMaSanPhamChiTiet() {
    int sequence =
        Optional.ofNullable(sanPhamChiTietRepository.getNextMaSanPhamChiTietSequence()).orElse(1);
    String maSPCT = "SPCT" + sequence;
    while (sanPhamChiTietRepository.existsByMaSanPhamChiTiet(maSPCT)) {
      sequence++;
      maSPCT = "SPCT" + sequence;
    }
    return maSPCT;
  }

  @Override
  public ResponseObject<?> getSanPhamDetail(String id) {
    Optional<SanPhamDetailResponse> sanPhamOptional = sanPhamRepository.getSanPhamDetail(id);
    if (sanPhamOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại");
    }
    return new ResponseObject<>(
        sanPhamOptional.get(), HttpStatus.OK, "Lấy chi tiết sản phẩm thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamByTen(String tenSanPham) {
    String normalizedName = ProductValidationUtils.normalizeName(tenSanPham);
    Map<String, Object> result = new LinkedHashMap<>();
    sanPhamRepository
        .findByTenSanPhamIgnoreCase(normalizedName)
        .ifPresentOrElse(
            sanPham -> {
              result.put("exists", true);
              result.put("id", sanPham.getId());
              result.put("tenSanPham", sanPham.getTenSanPham());
            },
            () -> result.put("exists", false));
    return new ResponseObject<>(result, HttpStatus.OK, "Kiểm tra tên sản phẩm thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamCungThuocTinh(AddSanPhamRequest request) {
    List<Optional<String>> attributeErrors =
        List.of(
            validateActiveReference(request.getThuongHieuId(), "Thương hiệu", thuongHieuRepository),
            validateActiveReference(request.getXuatXuId(), "Xuất xứ", xuatXuRepository),
            validateActiveReference(request.getChatLieuId(), "Chất liệu", chatLieuRepository),
            validateActiveReference(request.getCoAoId(), "Cổ áo", coAoRepository),
            validateActiveReference(request.getTayAoId(), "Tay áo", ongTayAoRepository),
            validateActiveReference(request.getKhoaId(), "Khóa áo", khoaRepository),
            validateActiveReference(request.getHoaTietId(), "Họa tiết", hoaTietRepository),
            validateActiveReference(request.getKieuDangId(), "Kiểu dáng", kieuDangRepository));
    for (Optional<String> error : attributeErrors) {
      if (error.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, error.get());
      }
    }

    Map<String, Object> result = new LinkedHashMap<>();
    sanPhamRepository
        .findFirstByProductAttributes(
            request.getThuongHieuId(),
            request.getXuatXuId(),
            request.getChatLieuId(),
            request.getCoAoId(),
            request.getTayAoId(),
            request.getKhoaId(),
            request.getHoaTietId(),
                request.getKieuDangId())

        .ifPresentOrElse(
            sanPham -> {
              long existingVariantCount = 0;
              long newVariantCount = 0;
              if (request.getChiTietList() != null) {
                for (AddSanPhamRequest.ChiTietSanPhamRequest detail : request.getChiTietList()) {
                  boolean variantExists =
                      sanPhamChiTietRepository.existsBySanPhamIdAndMauSacIdAndKichCoId(
                          sanPham.getId(), detail.getMauSacId(), detail.getKichCoId());
                  if (variantExists) {
                    existingVariantCount++;
                  } else {
                    newVariantCount++;
                  }
                }
              }
              result.put("exists", true);
              result.put("id", sanPham.getId());
              result.put("maSanPham", sanPham.getMaSanPham());
              result.put("tenSanPham", sanPham.getTenSanPham());
              result.put("soBienTheDaTonTai", existingVariantCount);
              result.put("soBienTheMoi", newVariantCount);
            },
            () -> result.put("exists", false));
    return new ResponseObject<>(
        result, HttpStatus.OK, "Kiểm tra sản phẩm cùng thuộc tính thành công");
  }

  @Override
  public ResponseObject<?> getAllSanPhamChiTiet(SearchSanPhamChiTietRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(sanPhamChiTietRepository.getAllSanPhamChiTiet(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách chi tiết sản phẩm thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> addSanPhamChiTiet(AddSanPhamChiTietRequest request) {
    try {
      if (request.getSanPhamId() == null || request.getSanPhamId().isBlank()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Sản phẩm không được để trống");
      }
      if (request.getMauSacId() == null || request.getMauSacId().isBlank()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Màu sắc không được để trống");
      }
      if (request.getKichCoId() == null || request.getKichCoId().isBlank()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Kích cỡ không được để trống");
      }
      if (request.getGiaBan() == null || request.getGiaBan() <= 0) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Giá bán phải lớn hơn 0");
      }
      if (request.getSoLuong() == null || request.getSoLuong() < 0) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Số lượng không được âm");
      }
      if (request.getSoLuong() > 1_000_000) {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Số lượng không được vượt quá 1.000.000");
      }
      if (request.getGiaBan() > 1_000_000_000L) {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Giá bán không được vượt quá 1.000.000.000 VNĐ");
      }
      List<String> anhBienThe =
          resolveImages(request.getDanhSachAnh(), request.getAnhSanPham());
      if (anhBienThe.isEmpty()) {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Vui lòng chọn ít nhất 1 ảnh cho biến thể");
      }
      Optional<String> imageError = validateImages(anhBienThe);
      if (imageError.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, imageError.get());
      }

      Optional<SanPham> sanPhamOptional = sanPhamRepository.findById(request.getSanPhamId());
      if (sanPhamOptional.isEmpty()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại");
      }
      if (sanPhamChiTietRepository.existsBySanPhamIdAndMauSacIdAndKichCoId(
          request.getSanPhamId(), request.getMauSacId(), request.getKichCoId())) {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Biến thể màu sắc và kích cỡ đã tồn tại");
      }
      Optional<String> colorError =
          validateActiveReference(request.getMauSacId(), "Màu sắc", mauSacRepository);
      if (colorError.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, colorError.get());
      }
      Optional<String> sizeError =
          validateActiveReference(request.getKichCoId(), "Kích cỡ", kichCoRepository);
      if (sizeError.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, sizeError.get());
      }

      SanPhamChiTiet spct = new SanPhamChiTiet();
      String maSPCT = generateMaSanPhamChiTiet();
      spct.setMaSanPhamChiTiet(maSPCT);
      spct.setSanPham(sanPhamOptional.get());
      spct.setSoLuong(request.getSoLuong());
      spct.setGiaBan(BigDecimal.valueOf(request.getGiaBan()));

      if (request.getMauSacId() != null) {
        MauSac mauSac = new MauSac();
        mauSac.setId(request.getMauSacId());
        spct.setMauSac(mauSac);
      }
      if (request.getKichCoId() != null) {
        KichCo kichCo = new KichCo();
        kichCo.setId(request.getKichCoId());
        spct.setKichCo(kichCo);
      }

      SanPhamChiTiet savedChiTiet = sanPhamChiTietRepository.save(spct);
      saveImages(savedChiTiet, resolveImages(request.getDanhSachAnh(), request.getAnhSanPham()));

      // Listener @PrePersist luôn gán ACTIVE khi tạo mới nên phải đồng bộ lại theo sản phẩm cha:
      // sản phẩm đang ngừng kinh doanh thì biến thể mới cũng phải ngừng kinh doanh.
      if (EntityStatus.INACTIVE.equals(sanPhamOptional.get().getTrangThai())) {
        savedChiTiet.setTrangThai(EntityStatus.INACTIVE);
        sanPhamChiTietRepository.save(savedChiTiet);
        return new ResponseObject<>(
            null,
            HttpStatus.CREATED,
            "Thêm biến thể thành công. Sản phẩm đang ngừng kinh doanh nên biến thể mới cũng ở"
                + " trạng thái ngừng kinh doanh");
      }
      return new ResponseObject<>(null, HttpStatus.CREATED, "Thêm biến thể thành công");
    } catch (Exception e) {
      log.error("Lỗi thêm biến thể: ", e);
      return new ResponseObject<>(null, HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi: " + e.getMessage());
    }
  }

  @Override
  public ResponseObject<?> getSanPhamChiTietDetail(String id) {
    Optional<SanPhamChiTietDetailResponse> spctOptional =
        sanPhamChiTietRepository.getSanPhamChiTietDetail(id);
    if (spctOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chi tiết sản phẩm không tồn tại");
    }
    SanPhamChiTietDetailResponse detail = spctOptional.get();
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("id", detail.getId());
    response.put("maSanPhamChiTiet", detail.getMaSanPhamChiTiet());
    response.put("sanPhamId", detail.getSanPhamId());
    response.put("maSanPham", detail.getMaSanPham());
    response.put("tenSanPham", detail.getTenSanPham());
    response.put("thuongHieuId", detail.getThuongHieuId());
    response.put("tenThuongHieu", detail.getTenThuongHieu());
    response.put("chatLieuId", detail.getChatLieuId());
    response.put("tenChatLieu", detail.getTenChatLieu());
    response.put("coAoId", detail.getCoAoId());
    response.put("tenCoAo", detail.getTenCoAo());
    response.put("tayAoId", detail.getTayAoId());
    response.put("tenTayAo", detail.getTenTayAo());
    response.put("xuatXuId", detail.getXuatXuId());
    response.put("tenXuatXu", detail.getTenXuatXu());
    response.put("khoaId", detail.getKhoaId());
    response.put("tenKhoa", detail.getTenKhoa());
    response.put("kieuDangId", detail.getKieuDangId());
    response.put("tenKieuDang", detail.getTenKieuDang());
    response.put("hoaTietId", detail.getHoaTietId());
    response.put("tenHoaTiet", detail.getTenHoaTiet());
    response.put("mauSacId", detail.getMauSacId());
    response.put("tenMauSac", detail.getTenMauSac());
    response.put("kichCoId", detail.getKichCoId());
    response.put("tenKichCo", detail.getTenKichCo());
    response.put("giaBan", detail.getGiaBan());
    response.put("soLuong", detail.getSoLuong());
    response.put("moTa", detail.getMoTa());
    response.put("anhSanPham", detail.getAnhSanPham());
    response.put(
        "danhSachAnh",
        hinhAnhRepository.findBySanPhamChiTietIdOrderByLaAnhChinhDescNgayTaoAsc(id).stream()
            .map(HinhAnh::getDuongDanAnh)
            .toList());
    response.put("qrCode", QRCodeGenerator.generateQRCodeBase64(detail.getMaSanPhamChiTiet()));
    response.put("trangThai", detail.getTrangThai());
    return new ResponseObject<>(response, HttpStatus.OK, "Lấy chi tiết biến thể thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> updateSanPhamChiTiet(String id, UpdateSanPhamChiTietRequest request) {
    Optional<SanPhamChiTiet> spctOptional = sanPhamChiTietRepository.findById(id);
    if (spctOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chi tiết sản phẩm không tồn tại");
    }

    SanPhamChiTiet spct = spctOptional.get();
    SanPham sanPham = spct.getSanPham();
    String targetMauSacId =
        request.getMauSacId() == null || request.getMauSacId().isBlank()
            ? spct.getMauSac().getId()
            : request.getMauSacId();
    String targetKichCoId =
        request.getKichCoId() == null || request.getKichCoId().isBlank()
            ? spct.getKichCo().getId()
            : request.getKichCoId();
    if (sanPhamChiTietRepository.existsBySanPhamIdAndMauSacIdAndKichCoIdAndIdNot(
        sanPham.getId(), targetMauSacId, targetKichCoId, id)) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Biến thể màu sắc và kích cỡ đã tồn tại");
    }
    if (request.getGiaBan() != null
        && (request.getGiaBan().compareTo(BigDecimal.ONE) < 0
            || request.getGiaBan().compareTo(BigDecimal.valueOf(1_000_000_000L)) > 0)) {

      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Giá bán phải từ 1 đến 1.000.000.000 VNĐ");
    }
    if (request.getSoLuong() != null
        && (request.getSoLuong() < 0 || request.getSoLuong() > 1_000_000)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Số lượng phải từ 0 đến 1.000.000");
    }
    List<String> requestedImageUrls =
        resolveImages(request.getDanhSachAnh(), request.getAnhSanPham());
    if (request.getDanhSachAnh() != null || request.getAnhSanPham() != null) {
      if (requestedImageUrls.isEmpty()) {
        return new ResponseObject<>(
            null, HttpStatus.BAD_REQUEST, "Vui lòng chọn ít nhất 1 ảnh cho biến thể");
      }
      Optional<String> imageError = validateImages(requestedImageUrls);
      if (imageError.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, imageError.get());
      }
    }

    if (request.getThuongHieuId() != null && !request.getThuongHieuId().isBlank()) {
      ThuongHieu thuongHieu = new ThuongHieu();
      thuongHieu.setId(request.getThuongHieuId());
      sanPham.setThuongHieu(thuongHieu);
    }
    if (request.getChatLieuId() != null && !request.getChatLieuId().isBlank()) {
      ChatLieu chatLieu = new ChatLieu();
      chatLieu.setId(request.getChatLieuId());
      sanPham.setChatLieu(chatLieu);
    }
    if (request.getCoAoId() != null && !request.getCoAoId().isBlank()) {
      CoAo coAo = new CoAo();
      coAo.setId(request.getCoAoId());
      sanPham.setCoAo(coAo);
    }
    if (request.getKieuDangId() != null && !request.getKieuDangId().isBlank()) {
      udpm.hn.server.entity.KieuDang kieuDang = new udpm.hn.server.entity.KieuDang();
      kieuDang.setId(request.getKieuDangId());
      sanPham.setKieuDang(kieuDang);
    }
    if (request.getKhoaId() != null && !request.getKhoaId().isBlank()) {
      Khoa khoa = new Khoa();
      khoa.setId(request.getKhoaId());
      sanPham.setKhoa(khoa);
    }
    if (request.getHoaTietId() != null && !request.getHoaTietId().isBlank()) {
      HoaTiet hoaTiet = new HoaTiet();
      hoaTiet.setId(request.getHoaTietId());
      sanPham.setHoaTiet(hoaTiet);
    }
    if (request.getTayAoId() != null && !request.getTayAoId().isBlank()) {
      OngTayAo ongTayAo = new OngTayAo();
      ongTayAo.setId(request.getTayAoId());
      sanPham.setOngTayAo(ongTayAo);
    }
    if (request.getXuatXuId() != null && !request.getXuatXuId().isBlank()) {
      XuatXu xuatXu = new XuatXu();
      xuatXu.setId(request.getXuatXuId());
      sanPham.setXuatXu(xuatXu);
    }
    if (request.getMoTa() != null) {
      sanPham.setMoTa(request.getMoTa().trim());
    }

    if (request.getMauSacId() != null && !request.getMauSacId().isBlank()) {
      Optional<String> colorError =
          validateActiveReference(request.getMauSacId(), "Màu sắc", mauSacRepository);
      if (colorError.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, colorError.get());
      }
      MauSac mauSac = new MauSac();
      mauSac.setId(request.getMauSacId());
      spct.setMauSac(mauSac);
    }
    if (request.getKichCoId() != null && !request.getKichCoId().isBlank()) {
      Optional<String> sizeError =
          validateActiveReference(request.getKichCoId(), "Kích cỡ", kichCoRepository);
      if (sizeError.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, sizeError.get());
      }
      KichCo kichCo = new KichCo();
      kichCo.setId(request.getKichCoId());
      spct.setKichCo(kichCo);
    }
    if (request.getGiaBan() != null && request.getGiaBan().compareTo(BigDecimal.ZERO) > 0) {

      spct.setGiaBan(request.getGiaBan());
    }
    if (request.getSoLuong() != null && request.getSoLuong() >= 0) {
      spct.setSoLuong(request.getSoLuong());
    }
    sanPhamRepository.save(sanPham);
    sanPhamChiTietRepository.save(spct);
    if (request.getDanhSachAnh() != null || request.getAnhSanPham() != null) {
      hinhAnhRepository.deleteBySanPhamChiTietId(spct.getId());
      saveImages(spct, requestedImageUrls);
    }
    updateGiaSanPhamChiTietService.updateGiaThuocDotGiamGia(request.getGiaBan(), spct);
    //    dotGiamGiaGioHangService.addDotUpdateGiaOSanPham(spct.getId());
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật biến thể thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> deleteSanPhamChiTiet(String id) {
    Optional<SanPhamChiTiet> spctOptional = sanPhamChiTietRepository.findById(id);
    if (spctOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chi tiết sản phẩm không tồn tại");
    }
    SanPhamChiTiet spct = spctOptional.get();
    spct.setTrangThai(EntityStatus.INACTIVE);
    sanPhamChiTietRepository.save(spct);
    return new ResponseObject<>(null, HttpStatus.OK, "Xóa biến thể thành công");
  }

  /**
   * Bật/tắt trạng thái kinh doanh của một biến thể. Trước đây chỉ có thao tác xoá một chiều
   * (đưa về INACTIVE) nên biến thể đã ẩn không có cách bật lại; phương thức này cho phép đảo
   * trạng thái hai chiều giống như đổi trạng thái sản phẩm.
   */
  @Override
  public ResponseObject<?> changeStatusSanPhamChiTiet(String id) {
    Optional<SanPhamChiTiet> spctOptional = sanPhamChiTietRepository.findById(id);
    if (spctOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chi tiết sản phẩm không tồn tại");
    }
    SanPhamChiTiet spct = spctOptional.get();

    // Không cho bật lại biến thể khi sản phẩm cha đang ngừng kinh doanh, vì trạng thái
    // sản phẩm cha sẽ ghi đè xuống toàn bộ biến thể ở lần đổi trạng thái tiếp theo.
    if (EntityStatus.INACTIVE.equals(spct.getTrangThai())
        && spct.getSanPham() != null
        && EntityStatus.INACTIVE.equals(spct.getSanPham().getTrangThai())) {
      return new ResponseObject<>(
          null,
          HttpStatus.BAD_REQUEST,
          "Sản phẩm đang ngừng kinh doanh, vui lòng bật lại sản phẩm trước khi bật biến thể");
    }

    EntityStatus newStatus =
        EntityStatus.ACTIVE.equals(spct.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE;
    spct.setTrangThai(newStatus);
    sanPhamChiTietRepository.save(spct);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái biến thể thành công");
  }

  @Override
  public ResponseObject<?> getToanBoSanPhamChiTiet(SearchSanPhamChiTietRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(sanPhamChiTietRepository.getToanBoSanPhamChiTiet(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách toàn bộ biến thể thành công");
  }

  @Override
  public ResponseObject<?> getSoLuongTrangThaiBienThe(SearchSanPhamChiTietRequest request) {
    Map<String, Long> counts = new LinkedHashMap<>();
    counts.put(
        "soLuongKinhDoanh",
        Optional.ofNullable(
                sanPhamChiTietRepository.countBienTheByFiltersAndTrangThai(
                    request, EntityStatus.ACTIVE.ordinal()))
            .orElse(0L));
    counts.put(
        "soLuongNgungKinhDoanh",
        Optional.ofNullable(
                sanPhamChiTietRepository.countBienTheByFiltersAndTrangThai(
                    request, EntityStatus.INACTIVE.ordinal()))
            .orElse(0L));
    return new ResponseObject<>(
        counts, HttpStatus.OK, "Lấy số lượng trạng thái biến thể thành công");
  }

  @Override
  public ResponseObject<?> getSoLuongTrangThaiToanBoBienThe(SearchSanPhamChiTietRequest request) {
    Map<String, Long> counts = new LinkedHashMap<>();
    counts.put(
        "soLuongKinhDoanh",
        Optional.ofNullable(
                sanPhamChiTietRepository.countToanBoBienTheByFiltersAndTrangThai(
                    request, EntityStatus.ACTIVE.ordinal()))
            .orElse(0L));
    counts.put(
        "soLuongNgungKinhDoanh",
        Optional.ofNullable(
                sanPhamChiTietRepository.countToanBoBienTheByFiltersAndTrangThai(
                    request, EntityStatus.INACTIVE.ordinal()))
            .orElse(0L));
    return new ResponseObject<>(
        counts, HttpStatus.OK, "Lấy số lượng trạng thái toàn bộ biến thể thành công");
  }

  @Override
  public ResponseObject<?> getMaxGiaBanBySanPhamId(String sanPhamId) {
    BigDecimal max =
        Optional.ofNullable(sanPhamChiTietRepository.getMaxGiaBanBySanPhamId(sanPhamId))
            .orElse(BigDecimal.ZERO);
    return new ResponseObject<>(max, HttpStatus.OK, "Lấy giá tối đa thành công");
  }

  @Override
  public ResponseObject<?> getMaxGiaBan() {
    BigDecimal max =
        Optional.ofNullable(sanPhamChiTietRepository.getMaxGiaBan()).orElse(BigDecimal.ZERO);
    return new ResponseObject<>(max, HttpStatus.OK, "Lấy giá tối đa thành công");
  }

  private void saveImages(SanPhamChiTiet sanPhamChiTiet, List<String> imageUrls) {
    if (imageUrls == null || imageUrls.isEmpty()) {
      imageUrls = List.of("https://res.cloudinary.com/dkeb5f3nm/image/upload/v1787067009/vngslhrfct4kyiynxhzc.jpg");
    }
    List<String> validUrls =
        imageUrls.stream()
            .filter(url -> url != null && !url.isBlank())
            .distinct()
            .limit(5)
            .toList();
    for (int index = 0; index < validUrls.size(); index++) {
      HinhAnh hinhAnh = new HinhAnh();
      hinhAnh.setSanPhamChiTiet(sanPhamChiTiet);
      hinhAnh.setDuongDanAnh(validUrls.get(index));
      hinhAnh.setLaAnhChinh(index == 0);
      hinhAnhRepository.save(hinhAnh);
    }
  }

  private List<String> resolveImages(List<String> imageUrls, String legacyImageUrl) {
    if (imageUrls != null) {
      return imageUrls;
    }
    if (legacyImageUrl == null || legacyImageUrl.isBlank()) {
      return List.of();
    }
    return List.of(legacyImageUrl);
  }

  private Optional<String> validateNewProduct(
      AddSanPhamRequest request, String normalizedProductName) {
    return validateProductPayload(request, normalizedProductName, true);
  }

  private Optional<String> validateProductPayload(
      AddSanPhamRequest request, String normalizedProductName, boolean validateDuplicateName) {
    Optional<String> nameError =
        ProductValidationUtils.validateName(normalizedProductName, "Tên sản phẩm", 2, 200, false);
    if (nameError.isPresent()) {
      return nameError;
    }
    if (validateDuplicateName
        && sanPhamRepository.existsByTenSanPhamIgnoreCase(normalizedProductName)) {
      return Optional.of(
          "Tên sản phẩm đã tồn tại. Hãy mở sản phẩm hiện có để bổ sung hoặc cập nhật biến thể");
    }
    // Giới hạn 255 ký tự cho khớp với cột mo_ta trong DB (varchar(255)).
    // Nếu để lớn hơn thì mô tả dài sẽ qua được validate rồi mới nổ lỗi ở tầng DB.
    if (request.getMoTa() != null && request.getMoTa().trim().length() > 255) {
      return Optional.of("Mô tả sản phẩm không được vượt quá 255 ký tự");
    }

    List<Optional<String>> attributeErrors =
        List.of(
            validateActiveReference(request.getThuongHieuId(), "Thương hiệu", thuongHieuRepository),
            validateActiveReference(request.getXuatXuId(), "Xuất xứ", xuatXuRepository),
            validateActiveReference(request.getChatLieuId(), "Chất liệu", chatLieuRepository),
            validateActiveReference(request.getCoAoId(), "Cổ áo", coAoRepository),
            validateActiveReference(request.getTayAoId(), "Tay áo", ongTayAoRepository),
            validateActiveReference(request.getKhoaId(), "Khóa áo", khoaRepository),
            validateActiveReference(request.getHoaTietId(), "Họa tiết", hoaTietRepository),
            validateActiveReference(request.getKieuDangId(), "Kiểu dáng", kieuDangRepository));
    for (Optional<String> error : attributeErrors) {
      if (error.isPresent()) {
        return error;
      }
    }

    if (request.getChiTietList() == null || request.getChiTietList().isEmpty()) {
      return Optional.of("Phải có ít nhất một biến thể sản phẩm");
    }
    Set<String> variantKeys = new HashSet<>();
    Map<String, List<String>> imagesByColor = new LinkedHashMap<>();
    for (int index = 0; index < request.getChiTietList().size(); index++) {
      AddSanPhamRequest.ChiTietSanPhamRequest detail = request.getChiTietList().get(index);
      String rowLabel = "Biến thể thứ " + (index + 1);
      Optional<String> colorError =
          validateActiveReference(detail.getMauSacId(), "Màu sắc", mauSacRepository);
      if (colorError.isPresent()) {
        return Optional.of(rowLabel + ": " + colorError.get());
      }
      Optional<String> sizeError =
          validateActiveReference(detail.getKichCoId(), "Kích cỡ", kichCoRepository);
      if (sizeError.isPresent()) {
        return Optional.of(rowLabel + ": " + sizeError.get());
      }
      String variantKey = detail.getMauSacId() + "::" + detail.getKichCoId();
      if (!variantKeys.add(variantKey)) {
        return Optional.of("Không được có hai biến thể trùng màu sắc và kích cỡ");
      }
      if (detail.getSoLuong() == null
          || detail.getSoLuong() < 0
          || detail.getSoLuong() > 1_000_000) {
        return Optional.of(rowLabel + ": số lượng phải từ 0 đến 1.000.000");
      }
      Optional<String> salePriceError = validateMoney(detail.getGiaBan(), rowLabel + ": giá bán");
      if (salePriceError.isPresent()) {
        return salePriceError;
      }
      Optional<String> imageError = validateImages(detail.getDanhSachAnh());
      if (imageError.isPresent()) {
        return Optional.of(rowLabel + ": " + imageError.get());
      }
      List<String> normalizedImages =
          detail.getDanhSachAnh().stream().map(String::trim).distinct().toList();
      List<String> colorImages = imagesByColor.putIfAbsent(detail.getMauSacId(), normalizedImages);
      if (colorImages != null && !colorImages.equals(normalizedImages)) {
        return Optional.of("Các kích cỡ cùng màu phải sử dụng chung một danh sách ảnh");
      }
    }
    return Optional.empty();
  }

  private Optional<String> validateMoney(BigDecimal value, String fieldLabel) {
    if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
      return Optional.of(fieldLabel + " phải lớn hơn 0");
    }
    if (value.compareTo(BigDecimal.valueOf(1_000_000_000L)) > 0) {
      return Optional.of(fieldLabel + " không được vượt quá 1.000.000.000 VNĐ");
    }
    if (value.stripTrailingZeros().scale() > 0) {
      return Optional.of(fieldLabel + " phải là số nguyên VNĐ");
    }
    return Optional.empty();
  }

  private Optional<String> validateImages(List<String> images) {
    if (images == null || images.isEmpty()) {
      return Optional.empty();
    }
    if (images.size() > 5) {
      return Optional.of("Mỗi màu chỉ được chọn tối đa 5 ảnh");
    }
    Set<String> uniqueImages = new HashSet<>();
    for (String image : images) {
      if (image == null || image.isBlank()) {
        return Optional.of("Đường dẫn ảnh không được để trống");
      }
      String normalizedImage = image.trim();
      if (!normalizedImage.startsWith("https://") && !normalizedImage.startsWith("http://")) {
        return Optional.of("Đường dẫn ảnh không hợp lệ");
      }
      if (!uniqueImages.add(normalizedImage)) {
        return Optional.of("Danh sách ảnh không được trùng lặp");
      }
    }
    return Optional.empty();
  }

  private Optional<String> validateActiveReference(
      String id, String fieldLabel, JpaRepository<? extends PrimaryEntity, String> repository) {
    if (id == null || id.isBlank()) {
      return Optional.of(fieldLabel + " không được để trống");
    }
    Optional<? extends PrimaryEntity> entity = repository.findById(id);
    if (entity.isEmpty()) {
      return Optional.of(fieldLabel + " không tồn tại");
    }
    if (!EntityStatus.ACTIVE.equals(entity.get().getTrangThai())) {
      return Optional.of(fieldLabel + " đã ngừng hoạt động");
    }
    return Optional.empty();
  }
}
