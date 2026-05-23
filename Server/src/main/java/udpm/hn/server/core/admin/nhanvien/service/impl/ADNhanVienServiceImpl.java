package udpm.hn.server.core.admin.nhanvien.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Name;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienExportExcelRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.AddAndUpdateNhanVienRequest;
import udpm.hn.server.core.admin.nhanvien.dto.response.ADNhanVienResponse;
import udpm.hn.server.core.admin.nhanvien.dto.response.NhanVienDTOResponse;
import udpm.hn.server.core.admin.nhanvien.repository.ADNhanVienExtendRepository;
import udpm.hn.server.core.admin.nhanvien.repository.ADVaiTroExtendRepository;
import udpm.hn.server.core.admin.nhanvien.service.ADNhanVienService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.NhanVien;
import udpm.hn.server.entity.VaiTro;
import udpm.hn.server.infrastructure.address.dto.response.ProvinceResponse;
import udpm.hn.server.infrastructure.address.dto.response.WardResponse;
import udpm.hn.server.infrastructure.address.service.AddressService;
import udpm.hn.server.infrastructure.cloudinary.CloudinaryUploadImages;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.email.AccountEmailService;
import udpm.hn.server.infrastructure.email.EmailService;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ADNhanVienServiceImpl implements ADNhanVienService {
  ADNhanVienExtendRepository adNhanVienExtendRepository;
  ADVaiTroExtendRepository adVaiTroExtendRepository;
  CloudinaryUploadImages cloudinaryUploadImages;
  PasswordEncoder passwordEncoder;
  EmailService emailService;
  AddressService addressService;
  ObjectMapper objectMapper;
  AccountEmailService accountEmailService;

  @Override
  public ResponseObject<?> getAllNhanVien(ADSearchNhanVienRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(adNhanVienExtendRepository.getAllNhanVien(pageable, request)),
        HttpStatus.OK,
        "Lấy thành công nhan vien thành công");
  }

  @Override
  public ResponseObject<?> addNhanVien(AddAndUpdateNhanVienRequest request) {
    Optional<VaiTro> vaiTroOptional = adVaiTroExtendRepository.findById(request.getVaiTroId());
    if (!vaiTroOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Vai trò này không tồn tại");
    }
    if (request.getCccd() != null && !request.getCccd().isEmpty()) {
      if (adNhanVienExtendRepository.existsByCccd(request.getCccd())) {
        return new ResponseObject<>(
            null, HttpStatus.CONFLICT, "CCCD này đã tồn tại trong hệ thống");
      }
    }

    if (adNhanVienExtendRepository.existsByEmailIgnoreCase(
        Helper.normalizeSpace(request.getEmail()))) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Email này đã tồn tại trong hệ thống");
    } else if (adNhanVienExtendRepository.existsBySoDienThoai(
        Helper.normalizeSpace(request.getSoDienThoai()))) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Email này đã tồn tại trong hệ thống");
    }
    VaiTro vaiTro = vaiTroOptional.get();
    NhanVien nhanVien = new NhanVien();
    String base = Helper.generateBaseUsername(Helper.normalizeSpace(request.getHoVaTen()));

    long count = adNhanVienExtendRepository.countByPrefix(base);

    String maNV = (count == 0) ? base : base + (count + 1);
    String password = Helper.generateRandomPassword();
    nhanVien.setMaNhanVien(maNV);
    nhanVien.setMatKhau(passwordEncoder.encode(password));
    nhanVien.setCccd(request.getCccd());
    nhanVien.setEmail(Helper.normalizeSpace(request.getEmail().toLowerCase()));
    nhanVien.setDiaChi(request.getDiaChi());
    nhanVien.setVaiTro(vaiTro);
    nhanVien.setHoVaTen(Helper.normalizeSpace(request.getHoVaTen()));
    nhanVien.setNgaySinh(request.getNgaySinh());
    nhanVien.setSoDienThoai(Helper.normalizeSpace(request.getSoDienThoai()));
    nhanVien.setGioiTinh(request.getGioiTinh());
    if (request.getAnhNhanVien() == null || request.getAnhNhanVien().isBlank()) {
      nhanVien.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
    } else {

      nhanVien.setAnhNhanVien(request.getAnhNhanVien());
    }
    adNhanVienExtendRepository.save(nhanVien);
    accountEmailService.sendAccountEmail(nhanVien, password);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Thêm nhân viên thành công");
  }

  @Override
  public ResponseObject<?> updateNhanVien(AddAndUpdateNhanVienRequest request, String id) {
    Optional<NhanVien> optionalNhanVien = adNhanVienExtendRepository.findById(id);
    if (!optionalNhanVien.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Nhân vien này không tồn tại");
    }
    NhanVien nhanVien = optionalNhanVien.get();
    Optional<VaiTro> vaiTroOptional = adVaiTroExtendRepository.findById(request.getVaiTroId());
    if (!vaiTroOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Vai trò này không tồn tại");
    }
    if (request.getCccd() != null && !request.getCccd().isEmpty()) {
      if (adNhanVienExtendRepository.existsByCccdAndIdNot(request.getCccd(), nhanVien.getId())) {
        return new ResponseObject<>(
            null, HttpStatus.CONFLICT, "CCCD này đã tồn tại trong hệ thống");
      }
    }

    if (adNhanVienExtendRepository.existsByEmailIgnoreCaseAndIdNot(
        Helper.normalizeSpace(request.getEmail()), nhanVien.getId())) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Email này đã tồn tại trong hệ thống");
    } else if (adNhanVienExtendRepository.existsBySoDienThoaiAndIdNot(
        Helper.normalizeSpace(request.getSoDienThoai()), nhanVien.getId())) {
      return new ResponseObject<>(
          null, HttpStatus.CONFLICT, "Số điện thoại này đã tồn tại trong hệ thống");
    }
    VaiTro vaiTro = vaiTroOptional.get();

    nhanVien.setCccd(request.getCccd());
    nhanVien.setEmail(Helper.normalizeSpace(request.getEmail().toLowerCase()));
    nhanVien.setDiaChi(request.getDiaChi());
    nhanVien.setVaiTro(vaiTro);
    nhanVien.setHoVaTen(Helper.normalizeSpace(request.getHoVaTen()));
    nhanVien.setNgaySinh(request.getNgaySinh());
    nhanVien.setSoDienThoai(Helper.normalizeSpace(request.getSoDienThoai()));
    nhanVien.setGioiTinh(request.getGioiTinh());
    if (Boolean.TRUE.equals(request.getRemoveAvatar())) {

      String oldUrl = nhanVien.getAnhNhanVien();

      if (oldUrl != null && !oldUrl.equals(Helper.DEFAULT_AVATAR_URL)) {

        String publicId = Helper.extractPublicId(oldUrl);

        if (publicId != null) {
          cloudinaryUploadImages.deleteImage(publicId);
        }
      }

      nhanVien.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);
    } else if (request.getAnhNhanVien() != null && !request.getAnhNhanVien().isEmpty()) {

      String oldUrl = nhanVien.getAnhNhanVien();

      if (oldUrl != null && !oldUrl.equals(Helper.DEFAULT_AVATAR_URL)) {

        String publicId = Helper.extractPublicId(oldUrl);

        if (publicId != null) {
          cloudinaryUploadImages.deleteImage(publicId);
        }
      }

      nhanVien.setAnhNhanVien(request.getAnhNhanVien());
    }

    adNhanVienExtendRepository.save(nhanVien);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Cập nhật nhân viên thành công");
  }

  @Override
  public ResponseObject<?> changeStatusNhanVien(String id) {
    Optional<NhanVien> nhanVienOptional = adNhanVienExtendRepository.findById(id);
    if (nhanVienOptional.isPresent()) {
      NhanVien nhanVien = nhanVienOptional.get();
      if (nhanVien.getTrangThai().equals(EntityStatus.ACTIVE)) {
        nhanVien.setTrangThai(EntityStatus.INACTIVE);
      } else nhanVien.setTrangThai(EntityStatus.ACTIVE);
      adNhanVienExtendRepository.save(nhanVien);
      return new ResponseObject<>(null, HttpStatus.OK, "Thay đổi trạng thái nhân viên thành công");

    } else return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên");
  }

  @Override
  public ResponseObject<?> getDataVaiTroCombobox() {
    return ResponseObject.successForward(
        adVaiTroExtendRepository.getVaiTroCombobox(), "Lấy data vai tro thành công");
  }

  @Override
  public ResponseObject<?> detailNhanVien(String id) {
    Optional<NhanVien> nhanVienOptional = adNhanVienExtendRepository.findById(id);
    if (!nhanVienOptional.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên");
    }
    NhanVien nhanVien = nhanVienOptional.get();
    return new ResponseObject<>(
        new NhanVienDTOResponse(
            nhanVien.getId(),
            nhanVien.getHoVaTen(),
            nhanVien.getSoDienThoai(),
            nhanVien.getEmail(),
            nhanVien.getCccd(),
            nhanVien.getNgaySinh(),
            nhanVien.getGioiTinh(),
            nhanVien.getAnhNhanVien(),
            nhanVien.getDiaChi(),
            nhanVien.getVaiTro().getId()),
        HttpStatus.OK,
        "Detail thành công nhân viên");
  }

  @Override
  public ResponseObject<byte[]> xuatExcelNhanVien(ADSearchNhanVienExportExcelRequest request) {
    try {

      List<ADNhanVienResponse> list = adNhanVienExtendRepository.searchForExport(request);

      XSSFWorkbook workbook = new XSSFWorkbook();
      XSSFSheet sheet = workbook.createSheet("Danh sách nhân viên");

      // ================= TITLE STYLE =================
      CellStyle titleStyle = workbook.createCellStyle();
      Font titleFont = workbook.createFont();
      titleFont.setBold(true);
      titleFont.setFontHeightInPoints((short) 16);
      titleStyle.setFont(titleFont);
      titleStyle.setAlignment(HorizontalAlignment.CENTER);
      titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      // ================= HEADER STYLE =================
      CellStyle headerStyle = workbook.createCellStyle();
      Font headerFont = workbook.createFont();
      headerFont.setBold(true);
      headerFont.setColor(IndexedColors.WHITE.getIndex()); // chữ trắng cho đẹp
      headerStyle.setFont(headerFont);

      headerStyle.setAlignment(HorizontalAlignment.CENTER);
      headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      XSSFColor greenColor = new XSSFColor(new java.awt.Color(27, 179, 98), null);
      ((XSSFCellStyle) headerStyle).setFillForegroundColor(greenColor);
      headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

      // ===== BORDER =====
      headerStyle.setBorderTop(BorderStyle.THIN);
      headerStyle.setBorderBottom(BorderStyle.THIN);
      headerStyle.setBorderLeft(BorderStyle.THIN);
      headerStyle.setBorderRight(BorderStyle.THIN);

      // CENTER STYLE
      CellStyle centerStyle = workbook.createCellStyle();
      centerStyle.setAlignment(HorizontalAlignment.CENTER);
      centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      centerStyle.setBorderTop(BorderStyle.THIN);
      centerStyle.setBorderBottom(BorderStyle.THIN);
      centerStyle.setBorderLeft(BorderStyle.THIN);
      centerStyle.setBorderRight(BorderStyle.THIN);
      // NORMAL STYLE
      CellStyle normalStyle = workbook.createCellStyle();
      normalStyle.setAlignment(HorizontalAlignment.CENTER); // ✅ THÊM
      normalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      normalStyle.setBorderTop(BorderStyle.THIN);
      normalStyle.setBorderBottom(BorderStyle.THIN);
      normalStyle.setBorderLeft(BorderStyle.THIN);
      normalStyle.setBorderRight(BorderStyle.THIN);

      // WRAP STYLE
      CellStyle wrapStyle = workbook.createCellStyle();
      wrapStyle.setWrapText(true);
      wrapStyle.setAlignment(HorizontalAlignment.CENTER); // ✅ THÊM
      wrapStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      wrapStyle.setBorderTop(BorderStyle.THIN);
      wrapStyle.setBorderBottom(BorderStyle.THIN);
      wrapStyle.setBorderLeft(BorderStyle.THIN);
      wrapStyle.setBorderRight(BorderStyle.THIN);

      // ================= TITLE ROW =================
      Row titleRow = sheet.createRow(0);
      titleRow.setHeightInPoints(35);

      Cell titleCell = titleRow.createCell(0);
      titleCell.setCellValue("DANH SÁCH NHÂN VIÊN");
      titleCell.setCellStyle(titleStyle);

      sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

      // ================= HEADER =================
      String[] headers = {
        "STT",
        "Ảnh",
        "Họ và tên",
        "Vai trò",
        "CCCD",
        "Giới tính",
        "Ngày sinh",
        "Liên hệ",
        "Địa chỉ",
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

      // ================= WIDTH =================
      sheet.setColumnWidth(0, 8 * 256);
      sheet.setColumnWidth(1, 20 * 256);
      sheet.setColumnWidth(2, 25 * 256);
      sheet.setColumnWidth(3, 20 * 256);
      sheet.setColumnWidth(4, 18 * 256);
      sheet.setColumnWidth(5, 12 * 256);
      sheet.setColumnWidth(6, 15 * 256);
      sheet.setColumnWidth(7, 40 * 256);
      sheet.setColumnWidth(8, 40 * 256);
      sheet.setColumnWidth(9, 18 * 256);

      Drawing<?> drawing = sheet.createDrawingPatriarch();
      ObjectMapper mapper = new ObjectMapper();

      int rowIndex = 2;
      int stt = 1;

      for (ADNhanVienResponse obj : list) {

        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(80);

        // ✅ TẠO ĐỦ 10 CELL ĐỂ LUÔN CÓ BORDER
        for (int i = 0; i <= 9; i++) {
          Cell cell = row.createCell(i);
          cell.setCellStyle(centerStyle);
        }

        // STT
        row.getCell(0).setCellValue(stt++);

        // ẢNH (cell index 1 đã được tạo ở trên)
        if (obj.getAnhNhanVien() != null && !obj.getAnhNhanVien().isEmpty()) {
          try (InputStream is = new URL(obj.getAnhNhanVien()).openStream()) {

            byte[] bytes = IOUtils.toByteArray(is);
            int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);

            CreationHelper helper = workbook.getCreationHelper();
            ClientAnchor anchor = helper.createClientAnchor();

            anchor.setCol1(1);
            anchor.setRow1(rowIndex);

            anchor.setCol2(2);
            anchor.setRow2(rowIndex + 1);

            anchor.setDx1(Units.toEMU(10));
            anchor.setDy1(Units.toEMU(5));

            Picture pict = drawing.createPicture(anchor, pictureIdx);
            pict.resize(0.9);

          } catch (Exception ignored) {
          }
        }

        // Họ tên
        row.getCell(2).setCellValue(obj.getHoVaTen() != null ? obj.getHoVaTen() : "");
        row.getCell(2).setCellStyle(normalStyle);

        // Vai trò
        row.getCell(3).setCellValue(obj.getTenVaiTro() != null ? obj.getTenVaiTro() : "");
        row.getCell(3).setCellStyle(normalStyle);

        // CCCD
        row.getCell(4).setCellValue(obj.getCccd() != null ? obj.getCccd() : "");

        // Giới tính
        row.getCell(5).setCellValue("NAM".equalsIgnoreCase(obj.getGioiTinh()) ? "Nam" : "Nữ");

        // Ngày sinh
        if (obj.getNgaySinh() != null) {
          row.getCell(6)
              .setCellValue(DateTimeFormatter.ofPattern("dd-MM-yyyy").format(obj.getNgaySinh()));
        }

        // Liên hệ
        String lienHe = "";
        if (obj.getSoDienThoai() != null) {
          lienHe += "SDT: " + obj.getSoDienThoai();
        }
        if (obj.getEmail() != null) {
          lienHe += "\nEmail: " + obj.getEmail();
        }
        row.getCell(7).setCellValue(lienHe);
        row.getCell(7).setCellStyle(wrapStyle);

        // Địa chỉ
        String diaChiText = "";
        if (obj.getDiaChi() != null && !obj.getDiaChi().isEmpty()) {
          try {
            JsonNode node = mapper.readTree(obj.getDiaChi());

            String detail = node.path("detail").asText("");
            String ward = node.path("ward").path("name").asText("");
            String province = node.path("province").path("name").asText("");

            diaChiText =
                Stream.of(detail, ward, province)
                    .filter(s -> s != null && !s.isBlank())
                    .collect(Collectors.joining(", "));
          } catch (Exception e) {
            diaChiText = obj.getDiaChi();
          }
        }

        row.getCell(8).setCellValue(diaChiText);
        row.getCell(8).setCellStyle(wrapStyle);

        // Trạng thái
        row.getCell(9)
            .setCellValue(
                obj.getTrangThai() != null && obj.getTrangThai() == 0
                    ? "Hoạt động"
                    : "Ngừng hoạt động");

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
  public ByteArrayResource dowloadTemplateNhanVien() {

    List<VaiTro> vaiTroList = adVaiTroExtendRepository.findAll();
    List<ProvinceResponse> provinces = addressService.getProvinces();

    try (Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {

      Sheet sheet = workbook.createSheet("NhanVien");
      Sheet hiddenSheet = workbook.createSheet("DATA");

      // ================= TITLE =================
      Row titleRow = sheet.createRow(0);
      titleRow.setHeightInPoints(28);

      Cell titleCell = titleRow.createCell(0);
      titleCell.setCellValue("TEMPLATE IMPORT NHÂN VIÊN");

      sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));

      CellStyle titleStyle = workbook.createCellStyle();
      Font titleFont = workbook.createFont();
      titleFont.setBold(true);
      titleFont.setFontHeightInPoints((short) 14);
      titleStyle.setFont(titleFont);
      titleStyle.setAlignment(HorizontalAlignment.CENTER);
      titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      titleCell.setCellStyle(titleStyle);

      // ================= HEADER STYLE =================
      CellStyle headerStyle = workbook.createCellStyle();
      Font headerFont = workbook.createFont();
      headerFont.setBold(true);
      headerFont.setColor(IndexedColors.WHITE.getIndex());
      headerStyle.setFont(headerFont);
      headerStyle.setAlignment(HorizontalAlignment.CENTER);
      headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      XSSFColor headerColor = new XSSFColor(new java.awt.Color(24, 160, 88), null);
      ((XSSFCellStyle) headerStyle).setFillForegroundColor(headerColor);
      headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
      headerStyle.setBorderTop(BorderStyle.THIN);
      headerStyle.setBorderBottom(BorderStyle.THIN);
      headerStyle.setBorderLeft(BorderStyle.THIN);
      headerStyle.setBorderRight(BorderStyle.THIN);

      // ================= HEADER =================
      Row headerRow1 = sheet.createRow(1);
      Row headerRow2 = sheet.createRow(2);

      // ===== BỎ CCCD, CÁC CỘT SAU DỊCH LÙI 1 =====
      String[] mainColumns = {
        "Họ và tên", // col 0
        "Ngày sinh (dd-MM-yyyy)", // col 1
        "Giới tính", // col 2
        "Số điện thoại", // col 3
        "Email", // col 4
        "Vai trò" // col 5
      };

      for (int i = 0; i < mainColumns.length; i++) {
        Cell cell = headerRow1.createCell(i);
        cell.setCellValue(mainColumns[i]);
        cell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(1, 2, i, i));
      }

      // ===== ĐỊA CHỈ: bắt đầu từ col 6 =====
      int addressStartCol = 6;

      Cell addressCell = headerRow1.createCell(addressStartCol);
      addressCell.setCellValue("Địa chỉ");
      addressCell.setCellStyle(headerStyle);
      sheet.addMergedRegion(new CellRangeAddress(1, 1, 6, 8));

      String[] subAddress = {
        "Tỉnh thành", // col 6
        "Phường xã", // col 7
        "Địa chỉ chi tiết" // col 8
      };

      for (int i = 0; i < subAddress.length; i++) {
        Cell cell = headerRow2.createCell(addressStartCol + i);
        cell.setCellValue(subAddress[i]);
        cell.setCellStyle(headerStyle);
      }

      // Apply style cho row2 các cột đã merge phía trên
      for (int i = 0; i < 6; i++) {
        Cell cell = headerRow2.createCell(i);
        cell.setCellStyle(headerStyle);
      }

      sheet.createFreezePane(0, 3);

      // ================= WIDTH =================
      sheet.setColumnWidth(0, 25 * 256); // Họ và tên
      sheet.setColumnWidth(1, 25 * 256); // Ngày sinh
      sheet.setColumnWidth(2, 12 * 256); // Giới tính
      sheet.setColumnWidth(3, 25 * 256); // SĐT
      sheet.setColumnWidth(4, 35 * 256); // Email
      sheet.setColumnWidth(5, 25 * 256); // Vai trò
      sheet.setColumnWidth(6, 25 * 256); // Tỉnh thành
      sheet.setColumnWidth(7, 30 * 256); // Phường xã
      sheet.setColumnWidth(8, 30 * 256); // Địa chỉ chi tiết

      // ===== STYLE TEXT CHO SỐ ĐIỆN THOẠI (col 3) =====
      CellStyle phoneTextStyle = workbook.createCellStyle();
      phoneTextStyle.setDataFormat(workbook.createDataFormat().getFormat("@"));

      for (int i = 3; i <= 1000; i++) {
        Row row = sheet.getRow(i);
        if (row == null) row = sheet.createRow(i);
        Cell cell = row.createCell(3);
        cell.setCellStyle(phoneTextStyle);
      }

      // ===== STYLE DATE dd-MM-yyyy (col 1) =====
      CellStyle dateStyle = workbook.createCellStyle();
      dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd-MM-yyyy"));

      for (int i = 3; i <= 1000; i++) {
        Row row = sheet.getRow(i);
        if (row == null) row = sheet.createRow(i);
        Cell cell = row.createCell(1);
        cell.setCellStyle(dateStyle);
      }

      // ================= DATA ẨN =================
      String[] genders = {"Nam", "Nữ"};
      for (int i = 0; i < genders.length; i++) {
        Row row = hiddenSheet.getRow(i);
        if (row == null) row = hiddenSheet.createRow(i);
        row.createCell(0).setCellValue(genders[i]);
      }

      for (int i = 0; i < vaiTroList.size(); i++) {
        Row row = hiddenSheet.getRow(i);
        if (row == null) row = hiddenSheet.createRow(i);
        row.createCell(1).setCellValue(vaiTroList.get(i).getTenVaiTro());
      }

      int provinceRowIndex = 0;
      int wardStartCol = 3;
      int currentCol = wardStartCol;

      for (ProvinceResponse province : provinces) {

        if (province.getCode() == null) continue;

        String displayName = province.getName();

        Row provinceRow = hiddenSheet.getRow(provinceRowIndex);
        if (provinceRow == null) provinceRow = hiddenSheet.createRow(provinceRowIndex);
        provinceRow.createCell(2).setCellValue(displayName);

        List<WardResponse> wards = addressService.getWards(String.valueOf(province.getCode()));

        if (wards == null || wards.isEmpty()) {
          provinceRowIndex++;
          continue;
        }

        String provinceKey = displayName.replace(" ", "_").replace("-", "_");

        for (int i = 0; i < wards.size(); i++) {
          Row wardRow = hiddenSheet.getRow(i);
          if (wardRow == null) wardRow = hiddenSheet.createRow(i);
          wardRow.createCell(currentCol).setCellValue(wards.get(i).getName());
        }

        Name namedRange = workbook.createName();
        namedRange.setNameName(provinceKey);
        namedRange.setRefersToFormula(
            "DATA!$"
                + CellReference.convertNumToColString(currentCol)
                + "$1:$"
                + CellReference.convertNumToColString(currentCol)
                + "$"
                + wards.size());

        provinceRowIndex++;
        currentCol++;
      }

      workbook.setSheetHidden(workbook.getSheetIndex(hiddenSheet), true);

      DataValidationHelper helper = sheet.getDataValidationHelper();

      // Giới tính: col 2
      sheet.addValidationData(
          helper.createValidation(
              helper.createFormulaListConstraint("DATA!$A$1:$A$2"),
              new CellRangeAddressList(3, 1000, 2, 2)));

      // Vai trò: col 5
      sheet.addValidationData(
          helper.createValidation(
              helper.createFormulaListConstraint("DATA!$B$1:$B$" + vaiTroList.size()),
              new CellRangeAddressList(3, 1000, 5, 5)));

      // Tỉnh: col 6
      sheet.addValidationData(
          helper.createValidation(
              helper.createFormulaListConstraint("DATA!$C$1:$C$" + provinceRowIndex),
              new CellRangeAddressList(3, 1000, 6, 6)));

      // Phường: col 7, INDIRECT theo $G4 (col 6)
      sheet.addValidationData(
          helper.createValidation(
              helper.createFormulaListConstraint(
                  "INDIRECT(SUBSTITUTE(SUBSTITUTE($G4,\" \",\"_\"),\"-\",\"_\"))"),
              new CellRangeAddressList(3, 1000, 7, 7)));

      workbook.write(out);
      return new ByteArrayResource(out.toByteArray());

    } catch (IOException e) {
      throw new RuntimeException("Lỗi tạo file Excel", e);
    }
  }

  @Override
  @Transactional
  public void importNhanVien(MultipartFile file) {

    try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {

      Sheet sheet = workbook.getSheetAt(0);

      List<NhanVien> nhanVienList = new ArrayList<>();
      List<Map.Entry<NhanVien, String>> emailQueue = new ArrayList<>();

      // ===== LOAD PROVINCES 1 LẦN =====
      List<ProvinceResponse> provinces = addressService.getProvinces();
      Map<String, ProvinceResponse> provinceMap =
          provinces.stream()
              .collect(
                  Collectors.toMap(
                      p ->
                          p.getName()
                              .replaceFirst("(?i)^tỉnh\\s+", "")
                              .replaceFirst("(?i)^thành phố\\s+", "")
                              .toLowerCase()
                              .trim(),
                      p -> p));

      Map<String, List<WardResponse>> wardCache = new HashMap<>();

      // ===== TRACK TRÙNG TRONG FILE =====
      Set<String> emailsInFile = new HashSet<>();
      Set<String> sdtsInFile = new HashSet<>();

      for (int i = 3; i <= sheet.getLastRowNum(); i++) {

        final int rowIndex = i + 1;

        Row row = sheet.getRow(i);
        if (row == null) continue;

        boolean isEmptyRow = true;
        for (int c = 0; c <= 8; c++) {
          String value = Helper.getCellValue(row.getCell(c));
          if (value != null && !value.trim().isEmpty()) {
            isEmptyRow = false;
            break;
          }
        }
        if (isEmptyRow) continue;

        String hoTen = Helper.getCellValue(row.getCell(0));
        String ngaySinhStr = Helper.getCellValue(row.getCell(1));
        String gioiTinhStr = Helper.getCellValue(row.getCell(2));
        String soDienThoai = Helper.getCellValue(row.getCell(3));
        String email = Helper.getCellValue(row.getCell(4));
        String vaiTroStr = Helper.getCellValue(row.getCell(5));
        String provinceName = Helper.getCellValue(row.getCell(6));
        String wardName = Helper.getCellValue(row.getCell(7));
        String detail = Helper.getCellValue(row.getCell(8));

        // ===== VALIDATE HỌ TÊN =====
        if (hoTen == null || hoTen.isBlank()) continue;
        String hoTenNorm = Helper.normalizeSpace(hoTen);
        if (hoTenNorm.length() <= 2) {
          throw new RuntimeException(
              "Họ tên phải có hơn 2 ký tự tại dòng " + rowIndex + " - Giá trị: " + hoTenNorm);
        }
        if (hoTenNorm.length() >= 50) {
          throw new RuntimeException(
              "Họ tên không được đạt 50 ký tự trở lên tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + hoTenNorm);
        }
        if (!hoTenNorm.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
          throw new RuntimeException(
              "Họ tên không được chứa số hoặc ký tự đặc biệt tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + hoTenNorm);
        }

        // ===== VALIDATE NGÀY SINH =====
        if (ngaySinhStr == null || ngaySinhStr.isBlank()) {
          throw new RuntimeException("Ngày sinh không được để trống tại dòng " + rowIndex);
        }
        LocalDate ngaySinh;
        try {
          String ngaySinhCleaned = ngaySinhStr.trim().replace("/", "-");
          DateTimeFormatter f1 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
          DateTimeFormatter f2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
          try {
            ngaySinh = LocalDate.parse(ngaySinhCleaned, f1);
          } catch (Exception e1) {
            ngaySinh = LocalDate.parse(ngaySinhCleaned, f2);
          }
        } catch (Exception e) {
          throw new RuntimeException(
              "Sai định dạng ngày sinh tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + ngaySinhStr
                  + " (yêu cầu dd-MM-yyyy hoặc yyyy-MM-dd)");
        }
        if (ngaySinh.isAfter(LocalDate.now())) {
          throw new RuntimeException(
              "Ngày sinh không được là ngày trong tương lai tại dòng " + rowIndex);
        }
        if (ngaySinh.isEqual(LocalDate.now())) {
          throw new RuntimeException("Ngày sinh không được là ngày hôm nay tại dòng " + rowIndex);
        }

        // ===== VALIDATE GIỚI TÍNH =====
        if (gioiTinhStr == null || gioiTinhStr.isBlank()) {
          throw new RuntimeException("Giới tính không được để trống tại dòng " + rowIndex);
        }
        String gt = gioiTinhStr.trim();
        EntityGioiTinh gioiTinh;
        if (gt.equalsIgnoreCase("Nam")) {
          gioiTinh = EntityGioiTinh.NAM;
        } else if (gt.equalsIgnoreCase("Nữ")) {
          gioiTinh = EntityGioiTinh.NU;
        } else {
          throw new RuntimeException(
              "Giới tính không hợp lệ tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + gt
                  + " (chỉ chấp nhận Nam hoặc Nữ)");
        }

        // ===== VALIDATE VAI TRÒ =====
        if (vaiTroStr == null || vaiTroStr.isBlank()) {
          throw new RuntimeException("Vai trò không được để trống tại dòng " + rowIndex);
        }
        VaiTro vaiTro =
            adVaiTroExtendRepository
                .findByTenVaiTroIgnoreCase(vaiTroStr.trim())
                .orElseThrow(
                    () ->
                        new RuntimeException(
                            "Không tìm thấy vai trò tại dòng "
                                + rowIndex
                                + " - Giá trị: "
                                + vaiTroStr));

        // ===== NORMALIZE EMAIL & SĐT =====
        String emailNorm = email != null ? Helper.normalizeSpace(email.toLowerCase()) : null;
        String sdtNorm = Helper.normalizeSpace(soDienThoai);

        // ===== VALIDATE SĐT =====
        if (sdtNorm == null || sdtNorm.isBlank()) {
          throw new RuntimeException("Số điện thoại không được để trống tại dòng " + rowIndex);
        }
        if (!sdtNorm.matches("^(0[35789])\\d{8}$")) {
          throw new RuntimeException(
              "Số điện thoại không hợp lệ tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + sdtNorm
                  + " (phải bắt đầu bằng 03, 05, 07, 08, 09 và đủ 10 số)");
        }

        // ===== VALIDATE EMAIL =====
        if (emailNorm == null || emailNorm.isBlank()) {
          throw new RuntimeException("Email không được để trống tại dòng " + rowIndex);
        }
        if (emailNorm.length() > 100) {
          throw new RuntimeException("Email không được vượt quá 100 ký tự tại dòng " + rowIndex);
        }
        if (!emailNorm.matches("^[a-zA-Z0-9._%+\\-]+@gmail\\.com$")) {
          throw new RuntimeException(
              "Email không hợp lệ tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + emailNorm
                  + " (phải là địa chỉ @gmail.com)");
        }

        // ===== VALIDATE TỈNH =====
        if (provinceName == null || provinceName.isBlank()) {
          throw new RuntimeException("Tỉnh/thành phố không được để trống tại dòng " + rowIndex);
        }
        provinceName =
            provinceName
                .trim()
                .replaceFirst("(?i)^tỉnh\\s+", "")
                .replaceFirst("(?i)^thành phố\\s+", "")
                .trim();
        ProvinceResponse province = provinceMap.get(provinceName.toLowerCase());
        if (province == null) {
          throw new RuntimeException(
              "Tỉnh không tồn tại tại dòng " + rowIndex + " - Giá trị: " + provinceName);
        }

        // ===== VALIDATE PHƯỜNG/XÃ =====
        if (wardName == null || wardName.isBlank()) {
          throw new RuntimeException("Phường/xã không được để trống tại dòng " + rowIndex);
        }

        // ===== VALIDATE ĐỊA CHỈ CHI TIẾT =====
        if (detail == null || detail.isBlank()) {
          throw new RuntimeException("Địa chỉ chi tiết không được để trống tại dòng " + rowIndex);
        }
        String detailTrim = detail.trim();
        if (detailTrim.length() <= 2) {
          throw new RuntimeException(
              "Địa chỉ chi tiết phải có hơn 2 ký tự tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + detailTrim);
        }
        if (detailTrim.length() >= 70) {
          throw new RuntimeException(
              "Địa chỉ chi tiết không được vượt quá 70 ký tự tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + detailTrim);
        }
        if (detailTrim.matches(".*[#@!$%^&*(){}\\[\\]<>?|\\\\=+\"'`~;].*")) {
          throw new RuntimeException(
              "Địa chỉ chi tiết chứa ký tự đặc biệt không hợp lệ tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + detailTrim);
        }

        // ===== WARD CACHE =====
        String provinceCode = String.valueOf(province.getCode());
        if (!wardCache.containsKey(provinceCode)) {
          wardCache.put(provinceCode, addressService.getWards(provinceCode));
        }
        List<WardResponse> wards = wardCache.get(provinceCode);
        WardResponse ward =
            wards.stream()
                .filter(w -> w.getName().equalsIgnoreCase(wardName))
                .findFirst()
                .orElseThrow(
                    () ->
                        new RuntimeException(
                            "Phường/xã không tồn tại tại dòng "
                                + rowIndex
                                + " - Giá trị: "
                                + wardName));

        // ===== CHECK TRÙNG TRONG FILE =====
        if (!emailsInFile.add(emailNorm)) {
          throw new RuntimeException(
              "Email bị trùng trong file tại dòng " + rowIndex + " - Giá trị: " + emailNorm);
        }
        if (!sdtsInFile.add(sdtNorm)) {
          throw new RuntimeException(
              "Số điện thoại bị trùng trong file tại dòng " + rowIndex + " - Giá trị: " + sdtNorm);
        }

        // ===== CHECK TRÙNG TRONG DATABASE =====
        if (adNhanVienExtendRepository.existsByEmailIgnoreCase(emailNorm)) {
          throw new RuntimeException(
              "Email đã tồn tại trong hệ thống tại dòng " + rowIndex + " - Giá trị: " + emailNorm);
        }
        if (adNhanVienExtendRepository.existsBySoDienThoai(sdtNorm)) {
          throw new RuntimeException(
              "Số điện thoại đã tồn tại trong hệ thống tại dòng "
                  + rowIndex
                  + " - Giá trị: "
                  + sdtNorm);
        }

        // ===== BUILD JSON ĐỊA CHỈ =====
        Map<String, Object> diaChiMap = new HashMap<>();
        diaChiMap.put("detail", detailTrim);
        diaChiMap.put(
            "province",
            Map.of(
                "code", String.valueOf(province.getCode()),
                "name", province.getName()));
        diaChiMap.put(
            "ward",
            Map.of(
                "code", String.valueOf(ward.getCode()),
                "name", ward.getName()));
        String diaChiJson = objectMapper.writeValueAsString(diaChiMap);

        // ===== TẠO NHÂN VIÊN =====
        NhanVien nv = new NhanVien();
        String base = Helper.generateBaseUsername(Helper.normalizeSpace(hoTen));
        long count = adNhanVienExtendRepository.countByPrefix(base);
        String maNV = (count == 0) ? base : base + (count + 1);
        String rawPassword = Helper.generateRandomPassword();

        nv.setMaNhanVien(maNV);
        nv.setMatKhau(passwordEncoder.encode(rawPassword));
        nv.setHoVaTen(hoTenNorm);
        nv.setEmail(emailNorm);
        nv.setSoDienThoai(sdtNorm);
        nv.setNgaySinh(ngaySinh);
        nv.setGioiTinh(gioiTinh);
        nv.setVaiTro(vaiTro);
        nv.setDiaChi(diaChiJson);
        nv.setAnhNhanVien(Helper.DEFAULT_AVATAR_URL);

        nhanVienList.add(nv);
        emailQueue.add(Map.entry(nv, rawPassword));
      }

      // ===== SAVE =====
      adNhanVienExtendRepository.saveAll(nhanVienList);

      // ===== GỬI EMAIL =====
      for (Map.Entry<NhanVien, String> entry : emailQueue) {
        try {
          accountEmailService.sendAccountEmail(entry.getKey(), entry.getValue());
        } catch (Exception e) {
          System.err.println("Gửi email thất bại: " + entry.getKey().getEmail());
        }
      }

    } catch (Exception e) {
      throw new RuntimeException("Lỗi import file: " + e.getMessage(), e);
    }
  }
}
