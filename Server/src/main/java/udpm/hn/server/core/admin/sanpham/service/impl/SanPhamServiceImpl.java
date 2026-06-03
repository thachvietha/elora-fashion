package udpm.hn.server.core.admin.sanpham.service.impl;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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
import udpm.hn.server.entity.HoaTiet;
import udpm.hn.server.entity.Khoa;
import udpm.hn.server.entity.KichCo;
import udpm.hn.server.entity.MauSac;
import udpm.hn.server.entity.OngTayAo;
import udpm.hn.server.entity.SanPham;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.ThuongHieu;
import udpm.hn.server.entity.XuatXu;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.QRCodeGenerator;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SanPhamServiceImpl implements SanPhamService {

  ADSanPhamRepository sanPhamRepository;
  ADSanPhamChiTietRepository sanPhamChiTietRepository;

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
  public ResponseObject<?> changeStatusSanPham(String id) {
    Optional<SanPham> sanPhamOptional = sanPhamRepository.findById(id);
    if (sanPhamOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại");
    }
    SanPham sanPham = sanPhamOptional.get();
    sanPham.setTrangThai(EntityStatus.ACTIVE.equals(sanPham.getTrangThai()) ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
    sanPhamRepository.save(sanPham);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái sản phẩm thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelSanPham(SearchSanPhamRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("San pham");
      Row header = sheet.createRow(0);
      String[] headers = {"STT", "Mã sản phẩm", "Tên sản phẩm", "Thương hiệu", "Chất liệu", "Xuất xứ", "Số lượng tồn", "Trạng thái"};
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
        row.createCell(3).setCellValue(item.getTenThuongHieu() == null ? "" : item.getTenThuongHieu());
        row.createCell(4).setCellValue(item.getTenChatLieu() == null ? "" : item.getTenChatLieu());
        row.createCell(5).setCellValue(item.getTenXuatXu() == null ? "" : item.getTenXuatXu());
        row.createCell(6).setCellValue(item.getSoLuongTon() == null ? 0 : item.getSoLuongTon());
        row.createCell(7).setCellValue(EntityStatus.ACTIVE.ordinal() == item.getTrangThai() ? "Kinh doanh" : "Ngừng kinh doanh");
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
  public ResponseObject<?> addSanPham(AddSanPhamRequest request) {
    String tenSanPham = Helper.normalizeSpace(Optional.ofNullable(request.getTenSanPham()).orElse(""));
    if (tenSanPham.isBlank()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên sản phẩm không được để trống");
    }
    if (request.getChiTietList() == null || request.getChiTietList().isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Phải có ít nhất một chi tiết sản phẩm");
    }

    SanPham sanPham = new SanPham();
    sanPham.setMaSanPham(generateMaSanPham());
    sanPham.setTenSanPham(tenSanPham);
    sanPham.setMoTa(request.getMoTa());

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
      
      // Tự động sinh mã QR từ mã sản phẩm chi tiết
      try {
        String qrCode = QRCodeGenerator.generateQRCodeBase64(maSPCT);
        spct.setQrCode(qrCode);
      } catch (Exception e) {
        // Nếu không tạo được QR code thì bỏ qua
      }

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

      sanPhamChiTietRepository.save(spct);
    }

    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo sản phẩm thành công");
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
    int sequence = Optional.ofNullable(sanPhamChiTietRepository.getNextMaSanPhamChiTietSequence()).orElse(1);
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
    return new ResponseObject<>(sanPhamOptional.get(), HttpStatus.OK, "Lấy chi tiết sản phẩm thành công");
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

      Optional<SanPham> sanPhamOptional = sanPhamRepository.findById(request.getSanPhamId());
      if (sanPhamOptional.isEmpty()) {
        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại");
      }

      SanPhamChiTiet spct = new SanPhamChiTiet();
      String maSPCT = generateMaSanPhamChiTiet();
      spct.setMaSanPhamChiTiet(maSPCT);
      spct.setSanPham(sanPhamOptional.get());
      spct.setSoLuong(request.getSoLuong());
      spct.setGiaBan(BigDecimal.valueOf(request.getGiaBan()));
      
      // Lưu URL ảnh nếu có
      if (request.getAnhSanPham() != null && !request.getAnhSanPham().isBlank()) {
        spct.setAnhSanPham(request.getAnhSanPham());
      }
      
      // Tự động sinh mã QR từ mã sản phẩm chi tiết
      try {
        String qrCode = QRCodeGenerator.generateQRCodeBase64(maSPCT);
        spct.setQrCode(qrCode);
      } catch (Exception e) {
        // Nếu không tạo được QR code thì bỏ qua
      }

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

      sanPhamChiTietRepository.save(spct);
      return new ResponseObject<>(null, HttpStatus.CREATED, "Thêm biến thể thành công");
    } catch (Exception e) {
      e.printStackTrace();
      return new ResponseObject<>(null, HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi: " + e.getMessage());
    }
  }

  @Override
  public ResponseObject<?> getSanPhamChiTietDetail(String id) {
    Optional<SanPhamChiTietDetailResponse> spctOptional = sanPhamChiTietRepository.getSanPhamChiTietDetail(id);
    if (spctOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chi tiết sản phẩm không tồn tại");
    }
    return new ResponseObject<>(spctOptional.get(), HttpStatus.OK, "Lấy chi tiết biến thể thành công");
  }

  @Override
  public ResponseObject<?> updateSanPhamChiTiet(String id, UpdateSanPhamChiTietRequest request) {
    Optional<SanPhamChiTiet> spctOptional = sanPhamChiTietRepository.findById(id);
    if (spctOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Chi tiết sản phẩm không tồn tại");
    }

    SanPhamChiTiet spct = spctOptional.get();
    SanPham sanPham = spct.getSanPham();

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
      sanPham.setMoTa(request.getMoTa());
    }

    if (request.getMauSacId() != null && !request.getMauSacId().isBlank()) {
      MauSac mauSac = new MauSac();
      mauSac.setId(request.getMauSacId());
      spct.setMauSac(mauSac);
    }
    if (request.getKichCoId() != null && !request.getKichCoId().isBlank()) {
      KichCo kichCo = new KichCo();
      kichCo.setId(request.getKichCoId());
      spct.setKichCo(kichCo);
    }
    if (request.getGiaBan() != null && request.getGiaBan() > 0) {
      spct.setGiaBan(BigDecimal.valueOf(request.getGiaBan()));
    }
    if (request.getSoLuong() != null && request.getSoLuong() >= 0) {
      spct.setSoLuong(request.getSoLuong());
    }
    if (request.getAnhSanPham() != null && !request.getAnhSanPham().isBlank()) {
      spct.setAnhSanPham(request.getAnhSanPham());
    }

    sanPhamRepository.save(sanPham);
    sanPhamChiTietRepository.save(spct);

    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật biến thể thành công");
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
}
