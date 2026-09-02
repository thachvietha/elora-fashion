package udpm.hn.server.core.admin.hoadon.service.impl;

import udpm.hn.server.repository.KichCoRepository;
import static udpm.hn.server.utils.Helper.createColorStyle;
import static udpm.hn.server.utils.Helper.setBorders;

import jakarta.transaction.Transactional;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangKhachHangRepository;
import udpm.hn.server.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.server.core.admin.banhang.service.LichSuHoaDonService;
import udpm.hn.server.core.admin.hoadon.dto.request.ChuyenTrangThaiHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonSoLuongRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.UpdateThongTinHoaDonNguoiNhanRequest;
import udpm.hn.server.core.admin.hoadon.dto.response.HoaDonDetailResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.InThongTinHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.LichSuTrangThaiHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.ThongTinSanPhamInHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.dto.response.XuatExcelHoaDonResponse;
import udpm.hn.server.core.admin.hoadon.mapper.HoaDonMapper;
import udpm.hn.server.core.admin.hoadon.repository.ADHoaDonRepository;
import udpm.hn.server.core.admin.hoadon.service.HoaDonService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.HoaDonChiTiet;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.ThanhToan;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.constant.EntityDaDoiDiaChi;
import udpm.hn.server.infrastructure.constant.EntityDaHoanPhi;
import udpm.hn.server.infrastructure.constant.EntityLoaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;
import udpm.hn.server.infrastructure.email.EmailService;
import udpm.hn.server.infrastructure.pdf.PdfExportService;
import udpm.hn.server.repository.ChiTietDotGiamGiaRepository;
import udpm.hn.server.repository.DiaChiRepository;
import udpm.hn.server.repository.HinhThucThanhToanRepository;
import udpm.hn.server.repository.HoaDonChiTietRepository;
import udpm.hn.server.repository.LichSuHoaDonRepository;
import udpm.hn.server.repository.MauSacRepository;
import udpm.hn.server.repository.SanPhamChiTietRepository;
import udpm.hn.server.utils.Helper;

import udpm.hn.server.infrastructure.email.AccountEmailService;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HoaDonServiceImpl implements HoaDonService {
  ADBanHangRepository adBanHangRepository;
  ADHoaDonRepository aDHoaDonRepository;
  HoaDonMapper hoaDonMapper;
  HinhThucThanhToanRepository hinhThucThanhToanRepository;
  LichSuHoaDonRepository lichSuHoaDonRepository;
  MauSacRepository mauSacRepository;
  KichCoRepository kichCoRepository;
  PdfExportService pdfExportService;
  HoaDonChiTietRepository hoaDonChiTietRepository;
  SanPhamChiTietRepository sanPhamChiTietRepository;
  LichSuHoaDonService lichSuHoaDonService;
  DiaChiRepository diaChiRepository;
  AccountEmailService accountEmailService;
  ADBanHangKhachHangRepository adBanHangKhachHangRepository;
  EmailService emailService;
  ChiTietDotGiamGiaRepository chiTietDotGiamGiaRepository;

  @Override
  public ResponseObject<?> getAllHoaDon(SearchHoaDonRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(aDHoaDonRepository.getAllHoaDon(pageable, request)),
        HttpStatus.OK,
        "Lấy thành công danh sách hóa đơn thành công");
  }

  @Override
  public ResponseObject<byte[]> xuatExcelHoaDon(SearchHoaDonXuatExcelRequest request) {
    try {
      List<XuatExcelHoaDonResponse> list = aDHoaDonRepository.xuatExcelHoaDon(request);

      XSSFWorkbook workbook = new XSSFWorkbook();
      XSSFSheet sheet = workbook.createSheet("Danh sách hóa đơn");

      // ================= STYLE CƠ BẢN =================
      CellStyle titleStyle = workbook.createCellStyle();
      Font titleFont = workbook.createFont();
      titleFont.setBold(true);
      titleFont.setFontHeightInPoints((short) 16);
      titleStyle.setFont(titleFont);
      titleStyle.setAlignment(HorizontalAlignment.CENTER);
      titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      CellStyle headerStyle = workbook.createCellStyle();
      Font headerFont = workbook.createFont();
      headerFont.setBold(true);
      headerFont.setColor(IndexedColors.WHITE.getIndex());
      headerStyle.setFont(headerFont);
      headerStyle.setAlignment(HorizontalAlignment.CENTER);
      headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      headerStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(169, 130, 72), null));
      headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
      setBorders(headerStyle);
      CellStyle centerStyle = workbook.createCellStyle();
      centerStyle.setAlignment(HorizontalAlignment.CENTER);
      centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      setBorders(centerStyle);

      // ================= DÙNG CHUNG ĐỂ TẠO STYLE MÀU SẮC =================
      // Định nghĩa hàm phụ tạo nhanh Style màu ngay trong hàm hoặc khai báo tường
      // minh

      // --- LOẠI ĐƠN STYLES ---
      CellStyle styleTaiQuay =
          createColorStyle(
              workbook, new java.awt.Color(241, 245, 249), new java.awt.Color(71, 85, 105));
      CellStyle styleTrucTuyen =
          createColorStyle(
              workbook, new java.awt.Color(243, 232, 255), new java.awt.Color(124, 58, 237));
      CellStyle styleGiaoHang =
          createColorStyle(
              workbook, new java.awt.Color(224, 231, 255), new java.awt.Color(79, 70, 229));

      // --- TRẠNG THÁI STYLES ---
      CellStyle styleChoXacNhan =
          createColorStyle(
              workbook, new java.awt.Color(254, 243, 199), new java.awt.Color(217, 119, 6));
      CellStyle styleChoNhapHang =
          createColorStyle(
              workbook, new java.awt.Color(254, 243, 199), new java.awt.Color(217, 119, 6));
      CellStyle styleDaXacNhan =
          createColorStyle(
              workbook, new java.awt.Color(224, 231, 255), new java.awt.Color(79, 70, 229));
      CellStyle styleChoGiaoHang =
          createColorStyle(
              workbook, new java.awt.Color(254, 215, 170), new java.awt.Color(234, 88, 12));
      CellStyle styleDangGiao =
          createColorStyle(
              workbook, new java.awt.Color(224, 242, 254), new java.awt.Color(2, 132, 199));
      CellStyle styleGapSuCo =
          createColorStyle(
              workbook, new java.awt.Color(254, 226, 226), new java.awt.Color(220, 38, 38));
      CellStyle styleDaGiao =
          createColorStyle(
              workbook, new java.awt.Color(220, 252, 231), new java.awt.Color(22, 163, 74));
      CellStyle styleDaHoanThanh =
          createColorStyle(
              workbook, new java.awt.Color(204, 251, 241), new java.awt.Color(13, 148, 136));
      CellStyle styleDaHuy =
          createColorStyle(
              workbook, new java.awt.Color(254, 226, 226), new java.awt.Color(220, 38, 38));
      CellStyle styleYeuCauHuy =
          createColorStyle(
              workbook, new java.awt.Color(255, 237, 213), new java.awt.Color(234, 88, 12));
      CellStyle styleDaHoanTien =
          createColorStyle(
              workbook, new java.awt.Color(243, 232, 255), new java.awt.Color(124, 58, 237));
      CellStyle styleDefaultTrangThai =
          createColorStyle(
              workbook, new java.awt.Color(243, 244, 246), new java.awt.Color(55, 65, 81));

      // ================= TITLE =================
      Row titleRow = sheet.createRow(0);
      titleRow.setHeightInPoints(35);
      Cell titleCell = titleRow.createCell(0);
      titleCell.setCellValue("DANH SÁCH HÓA ĐƠN");
      titleCell.setCellStyle(titleStyle);
      sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8)); // Đổi thành 8 vì có 9 cột (0-8)

      // ================= HEADER =================
      String[] headers = {
        "STT",
        "Mã hóa đơn",
        "Tên nhân viên",
        "Tên khách hàng",
        "SĐT khách hàng",
        "Tổng tiền",
        "Loại đơn",
        "Ngày tạo",
        "Trạng thái"
      };

      Row headerRow = sheet.createRow(1);
      headerRow.setHeightInPoints(25);
      for (int i = 0; i < headers.length; i++) {
        Cell cell = headerRow.createCell(i);
        cell.setCellValue(headers[i]);
        cell.setCellStyle(headerStyle);
      }

      sheet.createFreezePane(0, 2);

      // Đặt độ rộng các cột phù hợp
      sheet.setColumnWidth(0, 8 * 256); // STT
      sheet.setColumnWidth(1, 18 * 256); // Mã HD
      sheet.setColumnWidth(2, 22 * 256); // Tên NV
      sheet.setColumnWidth(3, 22 * 256); // Tên KH
      sheet.setColumnWidth(4, 16 * 256); // SĐT KH
      sheet.setColumnWidth(5, 18 * 256); // Tổng tiền
      sheet.setColumnWidth(6, 18 * 256); // Loại đơn
      sheet.setColumnWidth(7, 20 * 256); // Ngày tạo
      sheet.setColumnWidth(8, 20 * 256); // Trạng thái

      int rowIndex = 2;
      int stt = 1;

      for (XuatExcelHoaDonResponse obj : list) {
        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(28); // Đơn hàng chữ ngắn đặt tầm 28pt là đẹp dữ dội rồi

        // Khởi tạo các ô và gán viền mặc định
        for (int i = 0; i < headers.length; i++) {
          Cell cell = row.createCell(i);
          cell.setCellStyle(centerStyle);
        }

        // 0. STT
        row.getCell(0).setCellValue(stt++);

        // 1. Mã hóa đơn
        row.getCell(1).setCellValue(obj.getMaHoaDon() != null ? obj.getMaHoaDon() : "");

        // 2. Tên nhân viên
        row.getCell(2).setCellValue(
            (obj.getHoVaTen() != null && !obj.getHoVaTen().trim().isEmpty()) ? obj.getHoVaTen() : "Hệ thống");

        // 3. Tên khách hàng
        row.getCell(3)
            .setCellValue(
                (obj.getHoVaTenKhachHang() != null && !obj.getHoVaTenKhachHang().trim().isEmpty()) ? obj.getHoVaTenKhachHang() : "Khách vãng lai");

        // 4. SĐT khách hàng
        row.getCell(4)
            .setCellValue(
                (obj.getSoDienThoaiKhachHang() != null && !obj.getSoDienThoaiKhachHang().trim().isEmpty()) ? obj.getSoDienThoaiKhachHang() : "Không xác định");

        // 5. Tổng tiền (Format số hoặc chuỗi, khuyến nghị truyền số nếu có)
        if (obj.getTongTienSauGiam() != null) {
          row.getCell(5).setCellValue(obj.getTongTienSauGiam().doubleValue());
          // Thêm định dạng tiền tệ nếu muốn: e.g. #,##0 VNĐ
        } else {
          row.getCell(5).setCellValue(0);
        }

        // 6. Loại đơn + ĐỔ MÀU NỀN
        String loaiHD = obj.getLoaiHoaDon();
        Cell cellLoaiDon = row.getCell(6);
        if ("TAI_QUAY".equalsIgnoreCase(loaiHD)) {
          cellLoaiDon.setCellValue("Tại quầy");
          cellLoaiDon.setCellStyle(styleTaiQuay);
        } else if ("TRUC_TUYEN".equalsIgnoreCase(loaiHD)) {
          cellLoaiDon.setCellValue("Trực tuyến");
          cellLoaiDon.setCellStyle(styleTrucTuyen);
        } else if ("GIAO_HANG".equalsIgnoreCase(loaiHD)) {
          cellLoaiDon.setCellValue("Giao hàng");
          cellLoaiDon.setCellStyle(styleGiaoHang);
        } else {
          cellLoaiDon.setCellValue(loaiHD != null ? loaiHD : "");
        }

        // 7. Ngày tạo
        if (obj.getNgayTao() != null) {
          // 1. Chuyển số Long (milliseconds) thành Instant
          java.time.Instant instant = java.time.Instant.ofEpochMilli(obj.getNgayTao());

          // 2. Chuyển Instant thành LocalDateTime dựa theo múi giờ hệ thống/Việt Nam
          java.time.LocalDateTime ngayTaoDt =
              java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault());

          // 3. Format và ghi vào ô Excel
          row.getCell(7)
              .setCellValue(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss").format(ngayTaoDt));
        }
        // 8. Trạng thái + ĐỔ MÀU NỀN
        String trangThai = obj.getTrangThaiHoaDon();
        Cell cellTrangThai = row.getCell(8);

        if (trangThai == null) {
          cellTrangThai.setCellValue("");
        } else {
          switch (trangThai) {
            case "CHO_XAC_NHAN":
              cellTrangThai.setCellValue("Chờ xác nhận");
              cellTrangThai.setCellStyle(styleChoXacNhan);
              break;
            case "CHO_NHAP_HANG":
              cellTrangThai.setCellValue("Chờ nhập hàng");
              cellTrangThai.setCellStyle(styleChoNhapHang);
              break;
            case "DA_XAC_NHAN":
              cellTrangThai.setCellValue("Đã xác nhận");
              cellTrangThai.setCellStyle(styleDaXacNhan);
              break;
            case "CHO_GIAO_HANG":
              cellTrangThai.setCellValue("Chờ giao hàng");
              cellTrangThai.setCellStyle(styleChoGiaoHang);
              break;
            case "DANG_GIAO_HANG":
              cellTrangThai.setCellValue("Đang giao hàng");
              cellTrangThai.setCellStyle(styleDangGiao);
              break;
            case "GAP_SU_CO":
              cellTrangThai.setCellValue("Gặp sự cố");
              cellTrangThai.setCellStyle(styleGapSuCo);
              break;
            case "DA_GIAO_HANG":
              cellTrangThai.setCellValue("Đã giao hàng");
              cellTrangThai.setCellStyle(styleDaGiao);
              break;
            case "DA_HOAN_THANH":
              cellTrangThai.setCellValue("Đã hoàn thành");
              cellTrangThai.setCellStyle(styleDaHoanThanh);
              break;
            case "DA_HUY":
              cellTrangThai.setCellValue("Đã hủy");
              cellTrangThai.setCellStyle(styleDaHuy);
              break;
            case "YEU_CAU_HUY":
              cellTrangThai.setCellValue("Yêu cầu hủy");
              cellTrangThai.setCellStyle(styleYeuCauHuy);
              break;
            case "DA_HOAN_TIEN":
              cellTrangThai.setCellValue("Đã hoàn tiền");
              cellTrangThai.setCellStyle(styleDaHoanTien);
              break;
            default:
              cellTrangThai.setCellValue(trangThai);
              cellTrangThai.setCellStyle(styleDefaultTrangThai);
              break;
          }
        }

        rowIndex++;
      }

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      workbook.write(out);
      workbook.close();

      return ResponseObject.successForward(out.toByteArray(), "Xuất Excel thành công");

    } catch (Exception e) {
      e.printStackTrace();
      return ResponseObject.errorForward("Xuất Excel thất bại", HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @Override
  public ResponseObject<?> getHoaDonDetail(String id) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    HoaDonDetailResponse response = hoaDonMapper.hoaDonToHoaDonDetailResponse(hoaDon);
    List<LichSuTrangThaiHoaDonResponse> dsThoiGian =
        lichSuHoaDonRepository.findThoiGianByHoaDon(hoaDon);
    response.setThoiGianHanhDong(dsThoiGian);
    return new ResponseObject<>(response, HttpStatus.OK, "Lấy hóa đơn chi tiết thành công");
  }

  @Override
  public ResponseObject<?> getLichSuThanhToanHoaDonDetail(String id) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    Optional<List<ThanhToan>> hinhThucThanhToanOptional =
        hinhThucThanhToanRepository.findAllByHoaDon(hoaDon);
    if (!hinhThucThanhToanOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không tìm thấy httt ");
    }
    List<ThanhToan> hinhThucThanhToans = hinhThucThanhToanOptional.get();
    return new ResponseObject<>(
        hoaDonMapper.hinhThucThanhToanToLichSuThanhToanHoaDonResponse(hinhThucThanhToans),
        HttpStatus.OK,
        "Lấy lịch sử thanh toán hóa đơn thành công");
  }

  @Override
  public ResponseObject<?> getHoaDonSanPham(String id, SanPhamHoaDonChiTietRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(aDHoaDonRepository.getSanPhamCtHoaDon(pageable, request, hoaDon.getId())),
        HttpStatus.OK,
        "Lấy thành công danh sách sản phẩm hóa đơn chi tiết thành công");
  }

  @Override
  public ResponseObject<?> getLichSuThaoTacHoaDon(String id, SearchLichSuHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Không tìm thấy hóa đơn ");
    }
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(
            aDHoaDonRepository.getLichSuThaoTacHoaDon(
                pageable, request, hoaDonOptional.get().getId())),
        HttpStatus.OK,
        "Lấy thành công danh sách lịch sử hóa đơn thành công");
  }

  @Override
  public ResponseObject<?> getAllMauSacCombobox() {
    return new ResponseObject<>(
        hoaDonMapper.mauSacToThuocTinhComboboxResponse(mauSacRepository.findAll()),
        HttpStatus.OK,
        "Lấy danh sách màu sắc thành công");
  }

  @Override
  public ResponseObject<?> getAllKichCoCombobox() {
    return new ResponseObject<>(
        hoaDonMapper.kichCoToThuocTinhComboboxResponse(kichCoRepository.findAll()),
        HttpStatus.OK,
        "Lấy danh sách kich cỡ thành công");
  }

  @Override
  public ResponseObject<?> inHoaDon(String id) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    InThongTinHoaDonResponse inThongTinHoaDonResponse =
        hoaDonMapper.hoaDonToInThongTinHoaDonResponse(hoaDon);
    List<HoaDonChiTiet> chiTietList =
        hoaDonChiTietRepository.findByHoaDonOrderByNgayTaoDesc(hoaDon);
    List<ThongTinSanPhamInHoaDonResponse> listSp = new ArrayList<>();
    for (int i = 0; i < chiTietList.size(); i++) {
      ThongTinSanPhamInHoaDonResponse sp =
          hoaDonMapper.hoaDonChiTietToThongTinSanPhamInHoaDonResponse(chiTietList.get(i));
      sp.setStt((long) (i + 1));
      listSp.add(sp);
    }
    inThongTinHoaDonResponse.setListSp(listSp);
    inThongTinHoaDonResponse.setHoVaTenKhachHang(hoaDon.getHoVaTenKhachHang());
    inThongTinHoaDonResponse.setSoDienThoaiKhachHang(hoaDon.getSoDienThoaiKhachHang());
    if (hoaDon.getLoaiHoaDon() == EntityLoaiHoaDon.GIAO_HANG) {
      inThongTinHoaDonResponse.setDiaChiKhachHang(hoaDon.getDiaChiKhachHang());
    }

    List<ThanhToan> thanhToanList = hinhThucThanhToanRepository.findAllByHoaDon(hoaDon).orElse(new ArrayList<>());
    String ptttNames = thanhToanList.stream()
        .filter(tt -> tt.getPhuongThucThanhToan() != null)
        .map(tt -> tt.getPhuongThucThanhToan().getTenPhuongThuc())
        .distinct()
        .collect(java.util.stream.Collectors.joining(", "));
    inThongTinHoaDonResponse.setPhuongThucThanhToan(ptttNames.isEmpty() ? "Chưa thanh toán" : ptttNames);

    byte[] pdfBytes = pdfExportService.xuatPdfHoaDon(inThongTinHoaDonResponse);

    String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);
    return new ResponseObject<>(base64Pdf, HttpStatus.OK, "In hóa đơn thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> chuyenTTChoXacNhanSangChoNhapHang(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_XAC_NHAN) || 
        hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.GAP_SU_CO)) {
      String oldStatus = "Chờ xác nhận";
      String mes = "Chờ nhập hàng";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.CHO_NHAP_HANG);
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  @Transactional
  public ResponseObject<?> chuyenTTTuChoXacNhanSangDaXacNhan(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_XAC_NHAN) || 
        hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_NHAP_HANG)) {
      String oldStatus = hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_XAC_NHAN) ? "Chờ xác nhận" : "Chờ nhập hàng";
      String mes = "Đã xác nhận";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_XAC_NHAN);
      List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
      for (HoaDonChiTiet hdct : chiTietList) {
        SanPhamChiTiet spct = hdct.getSanPhamChiTiet();
        if (spct.getTrangThai().equals(EntityStatus.INACTIVE) || spct.getSanPham().getTrangThai().equals(EntityStatus.INACTIVE)) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Sản phẩm " + spct.getSanPham().getTenSanPham() + " đã ngưng hoạt động!");
        }
        long soLuongMoi = spct.getSoLuong() - hdct.getSoLuong();
        if (soLuongMoi < 0) {
          throw new AppException(
              HttpStatus.BAD_REQUEST,
              "Sản phẩm " + spct.getSanPham().getTenSanPham() + " (Mã: " + spct.getMaSanPhamChiTiet() + ") không đủ số lượng trong kho, hiện tại chỉ còn " + spct.getSoLuong() + " sản phẩm!");
        }
        spct.setSoLuong(soLuongMoi);
        sanPhamChiTietRepository.save(spct);
      }
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  public ResponseObject<?> chuyenTTTuDaXacNhanSangChoGiaoHang(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    EntityTrangThaiHoaDon oldEnum = hoaDon.getTrangThaiHoaDon();
    if (oldEnum.equals(EntityTrangThaiHoaDon.DA_XAC_NHAN) ||
        oldEnum.equals(EntityTrangThaiHoaDon.CHO_NHAP_HANG) ||
        oldEnum.equals(EntityTrangThaiHoaDon.GAP_SU_CO)) {
      String oldStatus = "";
      if (oldEnum.equals(EntityTrangThaiHoaDon.DA_XAC_NHAN)) oldStatus = "Đã xác nhận";
      else if (oldEnum.equals(EntityTrangThaiHoaDon.CHO_NHAP_HANG)) oldStatus = "Chờ nhập hàng";
      else if (oldEnum.equals(EntityTrangThaiHoaDon.GAP_SU_CO)) oldStatus = "Gặp sự cố";

      String mes = "Chờ giao hàng";
      
      if (oldEnum.equals(EntityTrangThaiHoaDon.GAP_SU_CO)) {
        List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
        for (HoaDonChiTiet hdct : chiTietList) {
          SanPhamChiTiet spct = hdct.getSanPhamChiTiet();
          if (spct.getSanPham().getTrangThai().equals(EntityStatus.INACTIVE) || spct.getTrangThai().equals(EntityStatus.INACTIVE)) {
            throw new AppException(
                HttpStatus.CONFLICT,
                "Sản phẩm " + spct.getSanPham().getTenSanPham() + " đã ngưng hoạt động");
          }
          long soLuongMoi = spct.getSoLuong() - hdct.getSoLuong();
          if (soLuongMoi < 0) {
            throw new AppException(
                HttpStatus.BAD_REQUEST,
                "Sản phẩm " + spct.getSanPham().getTenSanPham() + " (Mã: " + spct.getMaSanPhamChiTiet() + ") không đủ số lượng trong kho, hiện tại chỉ còn " + spct.getSoLuong() + " sản phẩm!");
          }
          spct.setSoLuong(soLuongMoi);
          sanPhamChiTietRepository.save(spct);
        }
      }

      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.CHO_GIAO_HANG);
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  public ResponseObject<?> chuyenTTTuChoGiaoHangSangDangGiaoHang(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_GIAO_HANG)) {
      String oldStatus = "Chờ giao hàng";
      String mes = "Đang giao hàng";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DANG_GIAO_HANG);
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  public ResponseObject<?> chuyenTTSangGapSuCo(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DANG_GIAO_HANG)) {
      String oldStatus = "Đang giao hàng";
      String mes = "Gặp sự cố";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.GAP_SU_CO);
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  public ResponseObject<?> chuyenTTTuDangGiaoHangSangDaGiaoHang(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DANG_GIAO_HANG)) {
      String oldStatus = "Đang giao hàng";
      String mes = "Đã giao hàng";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_GIAO_HANG);
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      if (hoaDon.getLoaiHoaDon().equals(EntityLoaiHoaDon.TRUC_TUYEN)
          || hoaDon.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
        Optional<ThanhToan> hinhThucThanhToanOptional =
            hinhThucThanhToanRepository.findByHoaDon(hoaDon);
        if (!hinhThucThanhToanOptional.isPresent()) {
          return new ResponseObject<>(
              null, HttpStatus.NOT_FOUND, "Không tìm thấy hình thức thanh toán cho hóa đơn này");
        }
        ThanhToan hinhThucThanhToan = hinhThucThanhToanOptional.get();
        if (hinhThucThanhToan.getPhuongThucThanhToan().getMaPhuongThuc() != null
            && hinhThucThanhToan.getPhuongThucThanhToan().getMaPhuongThuc().contains("PAY_COD")) {
          hinhThucThanhToan.setTrangThaiThanhToan(EntityTrangThaiThanhToan.SUCCESS);
          hinhThucThanhToan.setThoiGianThanhToan(LocalDateTime.now());
          hinhThucThanhToanRepository.save(hinhThucThanhToan);
          hoaDon.setThoiGianThanhToan(LocalDateTime.now());
          aDHoaDonRepository.save(hoaDon);
        }
      }
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  public ResponseObject<?> chuyenTTTuDaGiaoHangSangDaHoanThanh(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DA_GIAO_HANG)) {
      String oldStatus = "Đã giao hàng";
      String mes = "Đã hoàn thành";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HOAN_THANH);
      hoaDon.setThoiGianHoanThanh(LocalDateTime.now());
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      sendEmailStatusChange(hoaDon, oldStatus, mes, request.getGhiChu());
      return new ResponseObject<>(null, HttpStatus.OK, mes);
    } else {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  public ResponseObject<?> chuyenTTChoXacNhanSangHuy(
      String id, ChuyenTrangThaiHoaDonRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_XAC_NHAN) ||
        hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_NHAP_HANG) ||
        hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.GAP_SU_CO)) {
      String mes = "Đã hủy";
      hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
      lichSuHoaDonService.luuLichSuHoaDon(hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
      
      java.util.List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
      accountEmailService.sendCancelOrderEmail(hoaDon, chiTietList, request.getGhiChu());
      
      return new ResponseObject<>(null, HttpStatus.OK, mes);

    } else {
      if (hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DA_XAC_NHAN)
          || hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.CHO_GIAO_HANG)
          || hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DANG_GIAO_HANG)) {
        List<HoaDonChiTiet> list = hoaDonChiTietRepository.findByHoaDon(hoaDon);
        Map<String, Long> hoanSLSP = new HashMap<String, Long>();
        for (HoaDonChiTiet hdct : list) {
          hoanSLSP.put(hdct.getSanPhamChiTiet().getId(), hdct.getSoLuong());
        }
        for (Map.Entry<String, Long> entry : hoanSLSP.entrySet()) {
          Optional<SanPhamChiTiet> sanPhamChiTietOptional =
              sanPhamChiTietRepository.findById(entry.getKey());
          if (!sanPhamChiTietOptional.isPresent()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm chi tiết");
          }
          SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietOptional.get();
          if (sanPhamChiTiet.getTrangThai().equals(EntityStatus.INACTIVE) || sanPhamChiTiet.getSanPham().getTrangThai().equals(EntityStatus.INACTIVE)) {
              throw new AppException(HttpStatus.BAD_REQUEST, "Sản phẩm " + sanPhamChiTiet.getSanPham().getTenSanPham() + " đang ngừng hoạt động. Vui lòng bật lại trạng thái sản phẩm để hoàn tất việc hủy đơn hàng!");
          }
          sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() + entry.getValue());
          sanPhamChiTietRepository.save(sanPhamChiTiet);
        }
        String mes = "Đã hủy";
        hoaDon.setTrangThaiHoaDon(EntityTrangThaiHoaDon.DA_HUY);
        lichSuHoaDonService.luuLichSuHoaDon(
            hoaDon, mes, Helper.normalizeSpace(request.getGhiChu()));
            
        accountEmailService.sendCancelOrderEmail(hoaDon, list, request.getGhiChu());
        
        return new ResponseObject<>(null, HttpStatus.OK, mes);
      }
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái hóa đơn để chuyển trạng thái");
    }
  }

  @Override
  @Transactional
  public ResponseObject<?> hoanTien(String id) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(id);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn ");
    }
    HoaDon hoaDon = hoaDonOptional.get();
    if (!hoaDon.getTrangThaiHoaDon().equals(EntityTrangThaiHoaDon.DA_HUY)) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không đúng trạng thái để hoàn tiền ");
    }

    Optional<List<ThanhToan>> optionalHinhThucThanhToans =
        hinhThucThanhToanRepository.findAllByHoaDon(hoaDon);
    if (optionalHinhThucThanhToans.isEmpty() || optionalHinhThucThanhToans.get().isEmpty()) {
      return new ResponseObject<>(
          null, HttpStatus.BAD_REQUEST, "Không có hình thức thanh toán nào");
    }

    List<ThanhToan> hinhThucThanhToans = optionalHinhThucThanhToans.get();
    boolean isCOD = false;
    for (ThanhToan ht : hinhThucThanhToans) {
      if (ht.getPhuongThucThanhToan() != null
          && ht.getPhuongThucThanhToan().getMaPhuongThuc() != null
          && ht.getPhuongThucThanhToan().getMaPhuongThuc().contains("PAY_COD")) {
        isCOD = true;
        break;
      }
    }
    if (isCOD) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Hóa đơn chưa thanh toán");
    }
    hoaDon.setDaHoanPhi(EntityDaHoanPhi.DA_HOAN_PHI);
    aDHoaDonRepository.save(hoaDon);
    lichSuHoaDonService.luuLichSuHoaDon(hoaDon, "Hoàn tiền", null);
    return new ResponseObject<>(null, HttpStatus.OK, "Hoàn tiền thành công ");
  }

  @Override
  public ResponseObject<?> hienThiSoLuongDon(SearchHoaDonSoLuongRequest request) {
    return new ResponseObject<>(
        aDHoaDonRepository.getHienThiSoLuong(request),
        HttpStatus.OK,
        "Lấy số lượng trạng thái thành công");
  }

  @Transactional
  @Override
  public ResponseObject<?> thayDoiThongTinNhanHang1Lan(
      String hoaDonId, UpdateThongTinHoaDonNguoiNhanRequest request) {
    Optional<HoaDon> hoaDonOptional = aDHoaDonRepository.findById(hoaDonId);
    if (!hoaDonOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hóa đơn không tồn tại");
    }
    HoaDon hoaDon = hoaDonOptional.get();

    if (hoaDon.getDaDoiDiaChi() == EntityDaDoiDiaChi.DA_DOI) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Hóa đơn này đã được thay đổi thông tin giao hàng 1 lần rồi");
    }

    String oldDiaChi = hoaDon.getDiaChiKhachHang();
    String newDiaChi = "";

    if (request.getDiaChiId() != null) {
      Optional<DiaChi> diaChiOptional = diaChiRepository.findById(request.getDiaChiId());
      if (!diaChiOptional.isPresent()) {
        return new ResponseObject<>(null, HttpStatus.OK, "Địa chỉ không tồn tại");
      }
      DiaChi diaChi = diaChiOptional.get();
      if (!diaChi.getDiaChiMacDinh().equals(Boolean.TRUE)) {
        adBanHangKhachHangRepository.resetDiaChiMacDinhBanHang(hoaDon.getKhachHang().getId());
        diaChi.setDiaChiMacDinh(true);
        diaChiRepository.save(diaChi);
      }
      newDiaChi =
          diaChi.getDiaChiChiTiet() + ", " + diaChi.getPhuongXa() + ", " + diaChi.getTinhThanh();
    } else {
      newDiaChi = request.getDiaChiKhachHang();
    }

    String oldNormalized = oldDiaChi == null ? "" : Helper.normalizeSpace(oldDiaChi);
    String newNormalized = newDiaChi == null ? "" : Helper.normalizeSpace(newDiaChi);
    boolean isAddressChanged = !oldNormalized.equalsIgnoreCase(newNormalized);

    hoaDon.setDiaChiKhachHang(newDiaChi);
    hoaDon.setHoVaTenKhachHang(Helper.normalizeSpace(request.getHoVaTenKhachHang()));
    hoaDon.setSoDienThoaiKhachHang(Helper.normalizeSpace(request.getSoDienThoaiKhachHang()));
    hoaDon.setEmailKhachHang(Helper.normalizeSpace(request.getEmailKhachHang()));
    hoaDon.setGhiChu(Helper.normalizeSpace(request.getGhiChu()));

    if (isAddressChanged) {
      hoaDon.setDaDoiDiaChi(EntityDaDoiDiaChi.DA_DOI);

      if (request.getPhiVanChuyen() != null
          && (hoaDon.getPhiVanChuyen() == null
              || hoaDon.getPhiVanChuyen().compareTo(request.getPhiVanChuyen()) != 0)) {
        BigDecimal chenhLech =
            request
                .getPhiVanChuyen()
                .subtract(
                    hoaDon.getPhiVanChuyen() != null ? hoaDon.getPhiVanChuyen() : BigDecimal.ZERO);

        hoaDon.setPhiVanChuyen(request.getPhiVanChuyen());

        Optional<ThanhToan> htttOpt =
            hinhThucThanhToanRepository.findByTrangThaiThanhToanAndHoaDon(
                EntityTrangThaiThanhToan.PENDING, hoaDon);
        if (htttOpt.isPresent()) {
          ThanhToan httt = htttOpt.get();
          httt.setSoTien(httt.getSoTien().add(chenhLech));
          hinhThucThanhToanRepository.save(httt);
        }

        BigDecimal oldFee =
            hoaDon.getPhiVanChuyen() != null
                ? hoaDon.getPhiVanChuyen().subtract(chenhLech)
                : BigDecimal.ZERO;
        BigDecimal totalAmount = hoaDon.getTongTienSauGiam().add(request.getPhiVanChuyen());
        emailService.sendShippingFeeChangeEmail(
            hoaDon.getEmailKhachHang(),
            hoaDon.getMaHoaDon(),
            oldFee,
            request.getPhiVanChuyen(),
            totalAmount);

        NumberFormat format =
            java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("vi", "VN"));
        String oldShipStr = format.format(oldFee);
        String newShipStr = format.format(request.getPhiVanChuyen());
        BigDecimal oldTotal = hoaDon.getTongTienSauGiam().add(oldFee);
        String oldTotalStr = format.format(oldTotal);
        String newTotalStr = format.format(totalAmount);

        String ghiChuText = "";
        if (chenhLech.compareTo(BigDecimal.ZERO) > 0) {
          ghiChuText =
              "Thay đổi địa chỉ giao hàng. Phí vận chuyển tăng từ "
                  + oldShipStr
                  + " lên "
                  + newShipStr
                  + ", tổng tiền tăng từ "
                  + oldTotalStr
                  + " lên "
                  + newTotalStr;
        } else {
          ghiChuText =
              "Thay đổi địa chỉ giao hàng. Phí vận chuyển giảm từ "
                  + oldShipStr
                  + " xuống "
                  + newShipStr
                  + ", tổng tiền giảm từ "
                  + oldTotalStr
                  + " xuống "
                  + newTotalStr;
        }

        lichSuHoaDonService.luuLichSuHoaDon(hoaDon, "Cập nhật địa chỉ nhận", ghiChuText);
      } else {
        lichSuHoaDonService.luuLichSuHoaDon(
            hoaDon, "Cập nhật địa chỉ nhận", "Thay đổi thông tin nhận hàng (Không đổi phí ship)");
      }
    } else {
      lichSuHoaDonService.luuLichSuHoaDon(
          hoaDon, "Cập nhật thông tin nhận", "Thay đổi thông tin người nhận hàng");
    }

    aDHoaDonRepository.save(hoaDon);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật thông tin người nhận thành công");
  }

  @Override
  @Transactional
  public ResponseObject<?> muaLai(String id) {
    HoaDon oldHd =
        aDHoaDonRepository
            .findById(id)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn"));
    HoaDon newHd = new HoaDon();
    newHd.setTrangThaiHoaDon(EntityTrangThaiHoaDon.TAO_MOI);
    if (oldHd.getLoaiHoaDon().equals(EntityLoaiHoaDon.TRUC_TUYEN)) {
      newHd.setLoaiHoaDon(EntityLoaiHoaDon.GIAO_HANG);
    } else {
      newHd.setLoaiHoaDon(oldHd.getLoaiHoaDon());
    }
    if (oldHd.getKhachHang() != null) {
      KhachHang kh = oldHd.getKhachHang();
      if (kh.getTrangThai().equals(EntityStatus.INACTIVE)) {
        throw new AppException(HttpStatus.CONFLICT, "Khách hàng đã ngưng hoạt động");
      }
      newHd.setKhachHang(kh);

      if (newHd.getLoaiHoaDon().equals(EntityLoaiHoaDon.TAI_QUAY)) {
        newHd.setHoVaTenKhachHang(
            oldHd.getHoVaTenKhachHang() != null && !oldHd.getHoVaTenKhachHang().trim().isEmpty()
                ? oldHd.getHoVaTenKhachHang()
                : kh.getHoVaTen());
        newHd.setSoDienThoaiKhachHang(
            oldHd.getSoDienThoaiKhachHang() != null
                    && !oldHd.getSoDienThoaiKhachHang().trim().isEmpty()
                ? oldHd.getSoDienThoaiKhachHang()
                : kh.getSoDienThoai());
        newHd.setDiaChiKhachHang(null);
        newHd.setEmailKhachHang(null);
      } else if (newHd.getLoaiHoaDon().equals(EntityLoaiHoaDon.GIAO_HANG)) {
        Optional<DiaChi> diaChiOptional =
            diaChiRepository.findByKhachHangAndDiaChiMacDinh(kh, true);
        if (diaChiOptional.isPresent()) {
          DiaChi diaChi = diaChiOptional.get();
          newHd.setDiaChiKhachHang(
              diaChi.getDiaChiChiTiet()
                  + ", "
                  + diaChi.getPhuongXa()
                  + ", "
                  + diaChi.getTinhThanh());
        } else {
          newHd.setDiaChiKhachHang(oldHd.getDiaChiKhachHang());
        }
        newHd.setHoVaTenKhachHang(
            oldHd.getHoVaTenKhachHang() != null && !oldHd.getHoVaTenKhachHang().trim().isEmpty()
                ? oldHd.getHoVaTenKhachHang()
                : kh.getHoVaTen());
        newHd.setSoDienThoaiKhachHang(
            oldHd.getSoDienThoaiKhachHang() != null
                    && !oldHd.getSoDienThoaiKhachHang().trim().isEmpty()
                ? oldHd.getSoDienThoaiKhachHang()
                : kh.getSoDienThoai());
        newHd.setEmailKhachHang(kh.getEmail());
      }
    } else {
      if (newHd.getLoaiHoaDon().equals(EntityLoaiHoaDon.TAI_QUAY)) {
        newHd.setHoVaTenKhachHang(oldHd.getHoVaTenKhachHang());
        newHd.setSoDienThoaiKhachHang(oldHd.getSoDienThoaiKhachHang());
        newHd.setDiaChiKhachHang(null);
        newHd.setEmailKhachHang(null);
      } else {
        newHd.setHoVaTenKhachHang(oldHd.getHoVaTenKhachHang());
        newHd.setSoDienThoaiKhachHang(oldHd.getSoDienThoaiKhachHang());
        newHd.setDiaChiKhachHang(oldHd.getDiaChiKhachHang());
        newHd.setEmailKhachHang(oldHd.getEmailKhachHang());
      }
    }
    newHd.setPhieuGiamGia(null);
    aDHoaDonRepository.save(newHd);
    lichSuHoaDonService.luuLichSuHoaDon(
        newHd, "Tạo hóa đơn chờ", "Mua lại từ đơn hàng " + oldHd.getMaHoaDon());

    List<HoaDonChiTiet> oldDetails = hoaDonChiTietRepository.findByHoaDon(oldHd);
    BigDecimal tongTien = BigDecimal.ZERO;

    for (HoaDonChiTiet oldDetail : oldDetails) {
      SanPhamChiTiet spct = oldDetail.getSanPhamChiTiet();
      if (spct.getSanPham().getTrangThai().equals(EntityStatus.INACTIVE)) {
        throw new AppException(
            HttpStatus.CONFLICT,
            "Sản phẩm " + spct.getSanPham().getTenSanPham() + " đã ngưng hoạt động");
      }
      if (spct.getSoLuong() <= 0) {
        throw new AppException(
            HttpStatus.BAD_REQUEST,
            "Sản phẩm " + spct.getSanPham().getTenSanPham() + " trong kho đã hết");
      }
      if (spct.getSoLuong() < oldDetail.getSoLuong()) {
        throw new AppException(
            HttpStatus.BAD_REQUEST,
            "Sản phẩm "
                + spct.getSanPham().getTenSanPham()
                + " (Mã: " + spct.getMaSanPhamChiTiet() + ")"
                + " trong kho không đủ, hiện tại chỉ còn "
                + spct.getSoLuong() + " sản phẩm!");
      }
      long soLuongToAdd = oldDetail.getSoLuong();

      List<ChiTietDotGiamGia> dsGiamGia =
          chiTietDotGiamGiaRepository.findAllByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(
              EntityTrangThaiDotGiamGia.ONGOING, spct);

      BigDecimal donGia =
          (dsGiamGia.isEmpty()
                  ? spct.getGiaBan()
                  : dsGiamGia.stream()
                      .map(ChiTietDotGiamGia::getGiaSauGiam)
                      .filter(Objects::nonNull)
                      .reduce(BigDecimal.ZERO, BigDecimal::add)
                      .divide(BigDecimal.valueOf(dsGiamGia.size()), 0, RoundingMode.HALF_UP))
              .setScale(2, RoundingMode.HALF_UP);

      BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(soLuongToAdd));
      tongTien = tongTien.add(thanhTien);

      HoaDonChiTiet newDetail = new HoaDonChiTiet();
      newDetail.setHoaDon(newHd);
      newDetail.setSanPhamChiTiet(spct);
      newDetail.setSoLuong(soLuongToAdd);
      newDetail.setDonGia(donGia);
      newDetail.setGiaBanTruocGiam(spct.getGiaBan());
      newDetail.setThanhTien(thanhTien);
      hoaDonChiTietRepository.save(newDetail);

      spct.setSoLuong(spct.getSoLuong() - (int) soLuongToAdd);
      sanPhamChiTietRepository.save(spct);

      lichSuHoaDonService.luuLichSuHoaDon(
          newHd,
          "Thêm sản phẩm",
          "Thêm sản phẩm "
              + spct.getSanPham().getTenSanPham()
              + " "
              + spct.getMaSanPhamChiTiet()
              + " vào giỏ hàng");
    }

    newHd.setTongTienTruocGiam(tongTien);
    aDHoaDonRepository.save(newHd);

    return new ResponseObject<>(newHd.getId(), HttpStatus.CREATED, "Mua lại thành công");
  }

  private void sendEmailStatusChange(HoaDon hoaDon, String oldStatus, String newStatus, String ghiChu) {
    String email = hoaDon.getEmailKhachHang();
    if (email == null || email.trim().isEmpty()) {
      if (hoaDon.getKhachHang() != null) {
        email = hoaDon.getKhachHang().getEmail();
      }
    }
    if (email != null && !email.trim().isEmpty()) {
      java.util.List<HoaDonChiTiet> chiTietList = hoaDonChiTietRepository.findByHoaDon(hoaDon);
      java.util.List<ThanhToan> htList = hinhThucThanhToanRepository.findAllByHoaDon(hoaDon).orElse(null);
      String phuongThuc = "Thanh toán khi nhận hàng";
      if (htList != null && !htList.isEmpty() && htList.get(0).getPhuongThucThanhToan() != null) {
        phuongThuc = htList.get(0).getPhuongThucThanhToan().getTenPhuongThuc();
      }

      String trangThaiInfo = oldStatus + " ➔ " + newStatus;
      String tieuDeH2 = "Cập nhật trạng thái đơn hàng";
      
      accountEmailService.sendOrderStatusChangeDetailedEmail(hoaDon, chiTietList, phuongThuc, trangThaiInfo, tieuDeH2, ghiChu);
    }
  }
}
