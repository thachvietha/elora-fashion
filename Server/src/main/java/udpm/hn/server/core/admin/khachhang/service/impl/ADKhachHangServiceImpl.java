package udpm.hn.server.core.admin.khachhang.service.impl;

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
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangExportExcelRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchLichSuKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.response.ADDiaChiKhachHangResponse;
import udpm.hn.server.core.admin.khachhang.dto.response.ADKhachHangResponse;
import udpm.hn.server.core.admin.khachhang.dto.response.ADLichSuKhachHangResponse;
import udpm.hn.server.core.admin.khachhang.dto.response.KhachHangDetailDTO;
import udpm.hn.server.core.admin.khachhang.repository.ADDiaChiRepository;
import udpm.hn.server.core.admin.khachhang.repository.ADKhachHangRepository;
import udpm.hn.server.core.admin.khachhang.service.ADKhachHangService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.DiaChi;
import udpm.hn.server.entity.KhachHang;
import udpm.hn.server.infrastructure.address.dto.response.ProvinceResponse;
import udpm.hn.server.infrastructure.address.dto.response.WardResponse;
import udpm.hn.server.infrastructure.address.service.AddressService;
import udpm.hn.server.infrastructure.cloudinary.CloudinaryUploadImages;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ADKhachHangServiceImpl implements ADKhachHangService {
  ADKhachHangRepository adKhachHangRepository;
  ADDiaChiRepository adDiaChiRepository;
  CloudinaryUploadImages cloudinaryUploadImages;
  AddressService addressService;

  @Override
  public ResponseObject<?> getAllKhachHang(ADSearchKhachHangRequest request) {

    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
            PageableObject.of(adKhachHangRepository.getAllKhachHang(pageable, request)),
            HttpStatus.OK,
            "Lấy thành công khách hàng thành công");
  }

  /**
   * Invariant bắt buộc khi thêm khách hàng mới:
   * 1) Khách hàng phải có ít nhất 1 địa chỉ (diaChiIds không được rỗng/null).
   * 2) Trong tập địa chỉ được gắn, phải có đúng 1 địa chỉ mặc định:
   *    - Nếu không có địa chỉ nào được đánh dấu mặc định -> tự động ép địa chỉ đầu tiên làm mặc định
   *      (đồng bộ với luồng importKhachHang).
   *    - Nếu có nhiều hơn 1 địa chỉ được đánh dấu mặc định -> từ chối, yêu cầu FE chỉ gửi đúng 1.
   * @Transactional đảm bảo nếu bất kỳ bước nào thất bại (validate địa chỉ, ràng buộc mặc định...)
   * thì khách hàng vừa insert cũng được rollback, không để lại bản ghi khách hàng mồ côi không địa chỉ.
   */
  @Transactional
  @Override
  public ResponseObject<?> addKhachHang(ADAddAndUpdateKhachHangRequest request) {
    if (adKhachHangRepository.existsKhachHangByEmailIgnoreCase(
            Helper.normalizeSpace(request.getEmail()))) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Email này đã tồn tại trong hệ thống");
    }
    if (adKhachHangRepository.existsKhachHangBySoDienThoai(
            Helper.normalizeSpace(request.getSoDienThoai()))) {
      return new ResponseObject<>(
              null, HttpStatus.CONFLICT, "Số điện thoại này đã tồn tại trong hệ thống");
    }

    // Bắt buộc phải có ít nhất 1 địa chỉ ngay từ khi validate request,
    // tránh insert khách hàng rồi mới phát hiện thiếu địa chỉ.
    if (request.getDiaChiIds() == null || request.getDiaChiIds().isEmpty()) {
      return new ResponseObject<>(
              null, HttpStatus.BAD_REQUEST, "Khách hàng phải có ít nhất 1 địa chỉ");
    }

    List<DiaChi> diaChiList = adDiaChiRepository.findAllById(request.getDiaChiIds());
    if (diaChiList.size() != request.getDiaChiIds().size()) {
      return new ResponseObject<>(
              null, HttpStatus.NOT_FOUND, "Một hoặc nhiều địa chỉ không tồn tại");
    }

    long soMacDinh =
            diaChiList.stream().filter(d -> Boolean.TRUE.equals(d.getDiaChiMacDinh())).count();
    if (soMacDinh > 1) {
      return new ResponseObject<>(
              null, HttpStatus.CONFLICT, "Chỉ được chọn 1 địa chỉ mặc định");
    }

    KhachHang khachHang = new KhachHang();
    khachHang.setHoVaTen(Helper.normalizeSpace(request.getHoVaTen()));
    khachHang.setNgaySinh(request.getNgaySinh());
    khachHang.setGioiTinh(request.getGioiTinh());
    khachHang.setEmail(Helper.normalizeSpace(request.getEmail()));
    khachHang.setSoDienThoai(Helper.normalizeSpace(request.getSoDienThoai()));

    if (request.getAnhKhachHang() != null && !request.getAnhKhachHang().isBlank()) {
      khachHang.setAnhKhachHang(request.getAnhKhachHang());

    } else {
      khachHang.setAnhKhachHang(Helper.DEFAULT_AVATAR_URL);
    }

    adKhachHangRepository.save(khachHang);

    for (DiaChi diaChi : diaChiList) {
      diaChi.setKhachHang(khachHang);
    }

    // Chốt invariant: nếu FE không gửi lên địa chỉ nào là mặc định thì tự động
    // ép địa chỉ đầu tiên làm mặc định, thay vì để khách hàng có 0 địa chỉ mặc định.
    if (soMacDinh == 0) {
      diaChiList.get(0).setDiaChiMacDinh(true);
    }

    adDiaChiRepository.saveAll(diaChiList);

    return new ResponseObject<>(null, HttpStatus.OK, "Thêm khách hàng thành công");
  }

  @Override
  public ResponseObject<?> changeStatusKhachHang(String id) {
    Optional<KhachHang> khachHangOptional = adKhachHangRepository.findById(id);
    if (khachHangOptional.isPresent()) {
      KhachHang khachHang = khachHangOptional.get();
      if (khachHang.getTrangThai().equals(EntityStatus.ACTIVE)) {
        khachHang.setTrangThai(EntityStatus.INACTIVE);
      } else khachHang.setTrangThai(EntityStatus.ACTIVE);
      adKhachHangRepository.save(khachHang);
      return new ResponseObject<>(null, HttpStatus.OK, "Thay đổi trạng thái khách hàng thành công");

    } else return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng");
  }

  /**
   * Khi cập nhật khách hàng, nếu request có gắn thêm địa chỉ (diaChiIds), áp dụng lại đúng
   * invariant "đúng 1 địa chỉ mặc định" nhưng xét trên TOÀN BỘ địa chỉ hiện có của khách hàng
   * (bao gồm cả địa chỉ cũ đã có từ trước), không chỉ riêng danh sách gửi lên trong request.
   * Điều này tránh trường hợp khách hàng đã có 1 mặc định từ trước, sau đó gắn thêm địa chỉ mới
   * cũng được đánh dấu mặc định -> sinh ra 2 mặc định cùng lúc mà không bị phát hiện.
   */
  @Transactional
  @Override
  public ResponseObject<?> updateKhachHang(ADAddAndUpdateKhachHangRequest request, String id) {

    Optional<KhachHang> optional = adKhachHangRepository.findById(id);
    if (optional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khách hàng không tồn tại");
    }

    KhachHang khachHang = optional.get();
    if (adKhachHangRepository.existsKhachHangByEmailIgnoreCaseAndIdNot(
            Helper.normalizeSpace(request.getEmail()), khachHang.getId())) {
      return new ResponseObject<>(null, HttpStatus.CONFLICT, "Email này đã tồn tại trong hệ thống");
    }
    if (adKhachHangRepository.existsKhachHangBySoDienThoaiAndIdNot(
            Helper.normalizeSpace(request.getSoDienThoai()), khachHang.getId())) {
      return new ResponseObject<>(
              null, HttpStatus.CONFLICT, "Số điện thoại này đã tồn tại trong hệ thống");
    }
    khachHang.setHoVaTen(Helper.normalizeSpace(request.getHoVaTen()));
    khachHang.setNgaySinh(request.getNgaySinh());
    khachHang.setGioiTinh(request.getGioiTinh());
    khachHang.setEmail(Helper.normalizeSpace(request.getEmail()));
    khachHang.setSoDienThoai(Helper.normalizeSpace(request.getSoDienThoai()));

    // Case 1: user xoá avatar
    if (Boolean.TRUE.equals(request.getRemoveAvatar())) {

      String oldUrl = khachHang.getAnhKhachHang();

      if (oldUrl != null && !oldUrl.equals(Helper.DEFAULT_AVATAR_URL)) {

        String publicId = Helper.extractPublicId(oldUrl);
        if (publicId != null) {
          cloudinaryUploadImages.deleteImage(publicId);
        }
      }

      khachHang.setAnhKhachHang(Helper.DEFAULT_AVATAR_URL);
    }

    // Case 2: user upload ảnh mới (đã upload trước đó)
    else if (request.getAnhKhachHang() != null && !request.getAnhKhachHang().isBlank()) {

      String oldUrl = khachHang.getAnhKhachHang();

      if (oldUrl != null && !oldUrl.equals(Helper.DEFAULT_AVATAR_URL)) {

        String publicId = Helper.extractPublicId(oldUrl);
        if (publicId != null) {
          cloudinaryUploadImages.deleteImage(publicId);
        }
      }

      khachHang.setAnhKhachHang(request.getAnhKhachHang());
    }

    adKhachHangRepository.save(khachHang);

    if (request.getDiaChiIds() != null && !request.getDiaChiIds().isEmpty()) {

      List<DiaChi> diaChiList = adDiaChiRepository.findAllById(request.getDiaChiIds());

      if (diaChiList.size() != request.getDiaChiIds().size()) {
        return new ResponseObject<>(
                null, HttpStatus.NOT_FOUND, "Một hoặc nhiều địa chỉ không tồn tại");
      }

      long soMacDinhTrongRequest =
              diaChiList.stream().filter(d -> Boolean.TRUE.equals(d.getDiaChiMacDinh())).count();
      if (soMacDinhTrongRequest > 1) {
        return new ResponseObject<>(
                null, HttpStatus.CONFLICT, "Chỉ được chọn 1 địa chỉ mặc định");
      }

      for (DiaChi diaChi : diaChiList) {
        diaChi.setKhachHang(khachHang);
      }
      adDiaChiRepository.saveAll(diaChiList);

      // Xét lại trên TOÀN BỘ địa chỉ đang hoạt động của khách hàng (cũ + mới) để chốt invariant.
      List<DiaChi> tatCaDiaChi = adDiaChiRepository.findByKhachHang_Id(khachHang.getId());
      List<DiaChi> diaChiActive =
              tatCaDiaChi.stream()
                      .filter(d -> d.getTrangThai() == null || d.getTrangThai().equals(EntityStatus.ACTIVE))
                      .collect(Collectors.toList());

      long tongSoMacDinh =
              diaChiActive.stream().filter(d -> Boolean.TRUE.equals(d.getDiaChiMacDinh())).count();

      if (tongSoMacDinh == 0 && !diaChiActive.isEmpty()) {
        // Không có địa chỉ mặc định nào trong toàn bộ danh sách -> ép địa chỉ đầu tiên làm mặc định
        DiaChi macDinhMoi = diaChiActive.get(0);
        macDinhMoi.setDiaChiMacDinh(true);
        adDiaChiRepository.save(macDinhMoi);
      } else if (tongSoMacDinh > 1) {
        // Có nhiều hơn 1 địa chỉ mặc định (do dữ liệu cũ trước khi có fix, hoặc do race-condition)
        // -> chỉ giữ lại mặc định của địa chỉ được cập nhật/tạo gần nhất trong request, reset các cái còn lại.
        Set<String> idTrongRequest =
                diaChiList.stream().map(DiaChi::getId).collect(Collectors.toSet());
        for (DiaChi d : diaChiActive) {
          boolean giuMacDinh =
                  Boolean.TRUE.equals(d.getDiaChiMacDinh()) && idTrongRequest.contains(d.getId());
          if (Boolean.TRUE.equals(d.getDiaChiMacDinh()) && !giuMacDinh) {
            d.setDiaChiMacDinh(false);
            adDiaChiRepository.save(d);
          }
        }
      }
    }

    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật khách hàng thành công");
  }

  @Override
  public ResponseObject<?> detailKhachHang(String id, ADSearchDiaChiKhachHangRequest request) {

    Optional<KhachHang> khachHangOptional = adKhachHangRepository.findById(id);
    if (khachHangOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng");
    }

    KhachHang khachHang = khachHangOptional.get();

    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");

    Page<ADDiaChiKhachHangResponse> diaChiPage =
            adDiaChiRepository.getAllDiaChiKhachHangCoId(pageable, request, khachHang.getId());

    KhachHangDetailDTO dto =
            new KhachHangDetailDTO(
                    khachHang.getId(),
                    khachHang.getHoVaTen(),
                    khachHang.getSoDienThoai(),
                    khachHang.getNgaySinh(),
                    khachHang.getGioiTinh(),
                    khachHang.getEmail(),
                    khachHang.getTrangThai(),
                    khachHang.getAnhKhachHang(),
                    diaChiPage);

    return new ResponseObject<>(dto, HttpStatus.OK, "Detail thành công");
  }

  @Override
  public ResponseObject<?> getAllLichSuKhachHang(
          ADSearchLichSuKhachHangRequest request, String id) {

    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");

    Page<ADLichSuKhachHangResponse> page =
            adKhachHangRepository.getAllLichSuKhachHang(pageable, request, id);

    return new ResponseObject<>(
            PageableObject.of(page), HttpStatus.OK, "Lấy thành công lịch sử khách hàng");
  }

  @Override
  public ResponseObject<byte[]> xuatExcelKhachHang(ADSearchKhachHangExportExcelRequest request) {

    try {

      List<ADKhachHangResponse> list = adKhachHangRepository.searchForExport(request);

      XSSFWorkbook workbook = new XSSFWorkbook();
      XSSFSheet sheet = workbook.createSheet("Danh sách khách hàng");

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
      headerFont.setColor(IndexedColors.WHITE.getIndex());
      headerStyle.setFont(headerFont);
      headerStyle.setAlignment(HorizontalAlignment.CENTER);
      headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      XSSFColor greenColor = new XSSFColor(new java.awt.Color(27, 179, 98), null);
      ((XSSFCellStyle) headerStyle).setFillForegroundColor(greenColor);
      headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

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
      normalStyle.setAlignment(HorizontalAlignment.CENTER); // ✅ thêm dòng này
      normalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      normalStyle.setBorderTop(BorderStyle.THIN);
      normalStyle.setBorderBottom(BorderStyle.THIN);
      normalStyle.setBorderLeft(BorderStyle.THIN);
      normalStyle.setBorderRight(BorderStyle.THIN);

      // WRAP STYLE
      CellStyle wrapStyle = workbook.createCellStyle();
      wrapStyle.setWrapText(true);
      wrapStyle.setAlignment(HorizontalAlignment.CENTER); // ✅ thêm dòng này
      wrapStyle.setVerticalAlignment(VerticalAlignment.CENTER);
      wrapStyle.setBorderTop(BorderStyle.THIN);
      wrapStyle.setBorderBottom(BorderStyle.THIN);
      wrapStyle.setBorderLeft(BorderStyle.THIN);
      wrapStyle.setBorderRight(BorderStyle.THIN);

      // ================= TITLE =================
      Row titleRow = sheet.createRow(0);
      titleRow.setHeightInPoints(35);

      Cell titleCell = titleRow.createCell(0);
      titleCell.setCellValue("DANH SÁCH KHÁCH HÀNG");
      titleCell.setCellStyle(titleStyle);

      sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

      // ================= HEADER =================
      String[] headers = {
              "STT", "Ảnh", "Họ và tên", "Giới tính", "Ngày sinh", "Liên hệ", "Địa chỉ", "Trạng thái"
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
      sheet.setColumnWidth(3, 12 * 256);
      sheet.setColumnWidth(4, 15 * 256);
      sheet.setColumnWidth(5, 40 * 256);
      sheet.setColumnWidth(6, 40 * 256);
      sheet.setColumnWidth(7, 18 * 256);

      Drawing<?> drawing = sheet.createDrawingPatriarch();

      int rowIndex = 2;
      int stt = 1;

      for (ADKhachHangResponse obj : list) {

        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(80);

        // tạo đủ 8 cell
        for (int i = 0; i <= 7; i++) {
          Cell cell = row.createCell(i);
          cell.setCellStyle(centerStyle);
        }

        // STT
        row.getCell(0).setCellValue(stt++);

        // Ảnh
        if (obj.getAnhKhachHang() != null && !obj.getAnhKhachHang().isEmpty()) {
          try (InputStream is = new URL(obj.getAnhKhachHang()).openStream()) {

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

        // Họ và tên
        row.getCell(2).setCellValue(obj.getHoVaTen() != null ? obj.getHoVaTen() : "");
        row.getCell(2).setCellStyle(normalStyle);

        // Giới tính
        row.getCell(3).setCellValue("NAM".equalsIgnoreCase(obj.getGioiTinh()) ? "Nam" : "Nữ");

        // Ngày sinh
        if (obj.getNgaySinh() != null) {
          row.getCell(4)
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

        row.getCell(5).setCellValue(lienHe);
        row.getCell(5).setCellStyle(wrapStyle);

        // Địa chỉ
        String diaChiText =
                Stream.of(obj.getDiaChiChiTiet(), obj.getPhuongXa(), obj.getTinhThanh())
                        .filter(s -> s != null && !s.isBlank())
                        .collect(Collectors.joining(", "));

        row.getCell(6).setCellValue(diaChiText);
        row.getCell(6).setCellStyle(wrapStyle);

        // Trạng thái
        row.getCell(7)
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
  public ByteArrayResource dowloadTemplateKhachHang() {

    List<ProvinceResponse> provinces = addressService.getProvinces();

    try (Workbook workbook = new XSSFWorkbook();
         ByteArrayOutputStream out = new ByteArrayOutputStream()) {

      Sheet sheet = workbook.createSheet("KhachHang");
      Sheet hiddenSheet = workbook.createSheet("DATA");

      // ================= TITLE =================
      Row titleRow = sheet.createRow(0);
      titleRow.setHeightInPoints(28);

      Cell titleCell = titleRow.createCell(0);
      titleCell.setCellValue("TEMPLATE IMPORT KHÁCH HÀNG");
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

      String[] mainColumns = {
              "Họ và tên", "Ngày sinh (dd-MM-yyyy)", "Giới tính", "Số điện thoại", "Email"
      };

      for (int i = 0; i < mainColumns.length; i++) {
        Cell cell = headerRow1.createCell(i);
        cell.setCellValue(mainColumns[i]);
        cell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(1, 2, i, i));
      }

      Cell addressTitle = headerRow1.createCell(5);
      addressTitle.setCellValue("Địa chỉ");
      addressTitle.setCellStyle(headerStyle);
      sheet.addMergedRegion(new CellRangeAddress(1, 1, 5, 8));

      String[] subAddress = {
              "Tỉnh thành", "Phường xã",
              "Địa chỉ chi tiết", "Mặc định (P)"
      };

      for (int i = 0; i < 4; i++) {
        Cell cell = headerRow2.createCell(5 + i);
        cell.setCellValue(subAddress[i]);
        cell.setCellStyle(headerStyle);
      }

      sheet.createFreezePane(0, 3);

      for (int i = 0; i <= 8; i++) {
        sheet.setColumnWidth(i, 25 * 256);
      }

      // ================= STYLE =================
      CellStyle center = workbook.createCellStyle();
      center.setAlignment(HorizontalAlignment.CENTER);
      center.setVerticalAlignment(VerticalAlignment.CENTER);

      CellStyle dateStyle = workbook.createCellStyle();
      dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd-MM-yyyy"));
      dateStyle.setAlignment(HorizontalAlignment.CENTER);
      dateStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      CellStyle textStyle = workbook.createCellStyle();
      textStyle.setDataFormat(workbook.createDataFormat().getFormat("@"));
      textStyle.setAlignment(HorizontalAlignment.CENTER);
      textStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      // ===== WINGDINGS CHECK STYLE =====
      CellStyle checkStyle = workbook.createCellStyle();
      Font wingFont = workbook.createFont();
      wingFont.setFontName("Wingdings 2");
      wingFont.setFontHeightInPoints((short) 12);
      checkStyle.setFont(wingFont);
      checkStyle.setAlignment(HorizontalAlignment.CENTER);
      checkStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      // ===== TẠO DÒNG DATA =====
      for (int i = 3; i <= 1000; i++) {
        Row row = sheet.createRow(i);

        for (int col = 0; col <= 8; col++) {

          Cell cell = row.createCell(col);

          if (col == 1) {
            cell.setCellStyle(dateStyle);
          } else if (col == 3) {
            cell.setCellStyle(textStyle);
          } else if (col == 8) {
            cell.setCellStyle(checkStyle);
          } else {
            cell.setCellStyle(center);
          }
        }
      }

      // ================= DATA ẨN =================
      hiddenSheet.createRow(0).createCell(0).setCellValue("Nam");
      hiddenSheet.createRow(1).createCell(0).setCellValue("Nữ");

      int provinceIndex = 0;
      int wardCol = 3;

      for (ProvinceResponse province : provinces) {

        List<WardResponse> wards = addressService.getWards(String.valueOf(province.getCode()));
        // giữ nguyên

        if (wards == null || wards.isEmpty()) continue;

        Row provinceRow = hiddenSheet.getRow(provinceIndex);
        if (provinceRow == null) provinceRow = hiddenSheet.createRow(provinceIndex);

        String provinceName = province.getName();

        provinceRow.createCell(2).setCellValue(provinceName);

        String key = provinceName.replace(" ", "_").replace("-", "_");

        for (int i = 0; i < wards.size(); i++) {
          Row row = hiddenSheet.getRow(i);
          if (row == null) row = hiddenSheet.createRow(i);

          row.createCell(wardCol).setCellValue(wards.get(i).getName());
        }

        Name namedRange = workbook.createName();
        namedRange.setNameName(key);
        namedRange.setRefersToFormula(
                "DATA!$"
                        + CellReference.convertNumToColString(wardCol)
                        + "$1:$"
                        + CellReference.convertNumToColString(wardCol)
                        + "$"
                        + wards.size());

        provinceIndex++;
        wardCol++;
      }

      workbook.setSheetHidden(workbook.getSheetIndex(hiddenSheet), true);

      DataValidationHelper helper = sheet.getDataValidationHelper();

      // ===== GIỚI TÍNH =====
      for (int row = 3; row <= 1000; row += 3) {

        DataValidation genderValidation =
                helper.createValidation(
                        helper.createExplicitListConstraint(new String[] {"Nam", "Nữ"}),
                        new CellRangeAddressList(row, row, 2, 2));

        sheet.addValidationData(genderValidation);

        sheet.addMergedRegion(new CellRangeAddress(row, row + 2, 2, 2));
      }

      // ===== CỘT MẶC ĐỊNH (✓) =====
      for (int row = 3; row <= 1000; row++) {

        int startBlock = row - (row - 3) % 3;
        int endBlock = startBlock + 2;

        String formula =
                "AND("
                        + "OR($I"
                        + (row + 1)
                        + "=\"\",$I"
                        + (row + 1)
                        + "=\"P\"),"
                        + "COUNTIF($I$"
                        + (startBlock + 1)
                        + ":$I$"
                        + (endBlock + 1)
                        + ",\"P\")<=1"
                        + ")";

        DataValidationConstraint constraint = helper.createCustomConstraint(formula);

        DataValidation validation =
                helper.createValidation(constraint, new CellRangeAddressList(row, row, 8, 8));

        validation.setErrorStyle(DataValidation.ErrorStyle.STOP);
        validation.setShowErrorBox(true);
        validation.createErrorBox("Lỗi", "Chỉ được chọn 1 địa chỉ mặc định!");

        sheet.addValidationData(validation);
      }

      // ===== TỈNH =====
      sheet.addValidationData(
              helper.createValidation(
                      helper.createFormulaListConstraint("DATA!$C$1:$C$" + provinceIndex),
                      new CellRangeAddressList(3, 1000, 5, 5)));

      // ===== PHƯỜNG =====
      sheet.addValidationData(
              helper.createValidation(
                      helper.createFormulaListConstraint(
                              "INDIRECT(SUBSTITUTE(SUBSTITUTE($F4,\" \",\"_\"),\"-\",\"_\"))"),
                      new CellRangeAddressList(3, 1000, 6, 6)));

      // ===== MERGE THÔNG TIN CHÍNH =====
      for (int row = 3; row <= 1000; row += 3) {

        for (int col = 0; col <= 4; col++) {
          if (col == 2) continue;
          sheet.addMergedRegion(new CellRangeAddress(row, row + 2, col, col));
        }
      }

      workbook.write(out);
      return new ByteArrayResource(out.toByteArray());

    } catch (IOException e) {
      throw new RuntimeException("Lỗi tạo file Excel", e);
    }
  }

  @Override
  @Transactional
  public void importKhachHang(MultipartFile file) {
    try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
      Sheet sheet = workbook.getSheetAt(0);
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
      Set<String> emailsInFile = new HashSet<>();
      Set<String> sdtsInFile = new HashSet<>();
      boolean hasData = false;

      for (int rowIndex = 3; rowIndex <= sheet.getLastRowNum(); rowIndex += 3) {
        Row mainRow = sheet.getRow(rowIndex);
        if (mainRow == null) continue;

        String hoTen = Helper.getCellValue(mainRow.getCell(0));
        if (hoTen == null || hoTen.isBlank()) {
          if (hasData) break;
          else throw new RuntimeException("Họ tên không được để trống tại dòng " + (rowIndex + 1));
        }
        hasData = true;

        String ngaySinhStr = Helper.getCellValue(mainRow.getCell(1));
        String gioiTinhStr = Helper.getCellValue(mainRow.getCell(2));
        String soDienThoai = Helper.getCellValue(mainRow.getCell(3));
        String email = Helper.getCellValue(mainRow.getCell(4));
        int currentMainRow = rowIndex + 1;

        // Validate họ tên
        String hoTenNorm = Helper.normalizeSpace(hoTen);
        if (hoTenNorm.length() <= 2)
          throw new RuntimeException("Họ tên phải có hơn 2 ký tự tại dòng " + currentMainRow);
        if (hoTenNorm.length() >= 50)
          throw new RuntimeException(
                  "Họ tên không được vượt quá 50 ký tự tại dòng " + currentMainRow);
        if (!hoTenNorm.matches("^[a-zA-ZÀ-ỶỹĐđ\\s]+$"))
          throw new RuntimeException(
                  "Họ tên không được chứa số hoặc ký tự đặc biệt tại dòng " + currentMainRow);

        // Validate ngày sinh (>=13 và <=85 tuổi)
        if (ngaySinhStr == null || ngaySinhStr.isBlank())
          throw new RuntimeException("Ngày sinh không được để trống tại dòng " + currentMainRow);
        LocalDate ngaySinh;
        try {
          String cleaned = ngaySinhStr.trim().replace("/", "-");
          ngaySinh = LocalDate.parse(cleaned, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        } catch (Exception e) {
          try {
            ngaySinh =
                    LocalDate.parse(ngaySinhStr.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
          } catch (Exception ex) {
            throw new RuntimeException(
                    "Sai định dạng ngày sinh tại dòng "
                            + currentMainRow
                            + " (dd-MM-yyyy hoặc yyyy-MM-dd)");
          }
        }
        if (ngaySinh.isAfter(LocalDate.now()))
          throw new RuntimeException(
                  "Ngày sinh không được là ngày trong tương lai tại dòng " + currentMainRow);
        if (ngaySinh.isEqual(LocalDate.now()))
          throw new RuntimeException(
                  "Ngày sinh không được là ngày hôm nay tại dòng " + currentMainRow);
        if (ngaySinh.isAfter(LocalDate.now().minusYears(13)))
          throw new RuntimeException("Khách hàng phải đủ 13 tuổi tại dòng " + currentMainRow);
        if (ngaySinh.isBefore(LocalDate.now().minusYears(85)))
          throw new RuntimeException("Khách hàng không được quá 85 tuổi tại dòng " + currentMainRow);

        // Validate giới tính
        if (gioiTinhStr == null || gioiTinhStr.isBlank())
          throw new RuntimeException("Giới tính không được để trống tại dòng " + currentMainRow);
        String gt = gioiTinhStr.trim();
        EntityGioiTinh gioiTinh;
        if (gt.equalsIgnoreCase("Nam")) gioiTinh = EntityGioiTinh.NAM;
        else if (gt.equalsIgnoreCase("Nữ")) gioiTinh = EntityGioiTinh.NU;
        else
          throw new RuntimeException(
                  "Giới tính chỉ chấp nhận 'Nam' hoặc 'Nữ' tại dòng " + currentMainRow);

        // Validate SĐT
        String sdtRaw = Helper.normalizeSpace(soDienThoai);
        if (sdtRaw == null || sdtRaw.isBlank())
          throw new RuntimeException(
                  "Số điện thoại không được để trống tại dòng " + currentMainRow);
        String sdtDigits = sdtRaw.replaceAll("\\s|-", "");
        if (!sdtDigits.matches("^(0[35789])\\d{8}$"))
          throw new RuntimeException(
                  "Số điện thoại không hợp lệ tại dòng "
                          + currentMainRow
                          + " (phải bắt đầu bằng 03,05,07,08,09 và đủ 10 số, bao gồm số 0 đầu)");
        String sdtNorm = sdtDigits;

        // Validate email
        String emailNorm = email != null ? Helper.normalizeSpace(email.toLowerCase()) : null;
        if (emailNorm == null || emailNorm.isBlank())
          throw new RuntimeException("Email không được để trống tại dòng " + currentMainRow);
        if (emailNorm.length() > 100)
          throw new RuntimeException(
                  "Email không được vượt quá 100 ký tự tại dòng " + currentMainRow);
        if (!emailNorm.matches("^[a-zA-Z0-9._%+\\-]+@gmail\\.com$"))
          throw new RuntimeException(
                  "Email phải là địa chỉ @gmail.com hợp lệ tại dòng " + currentMainRow);

        // Kiểm tra trùng trong file
        if (!emailsInFile.add(emailNorm))
          throw new RuntimeException("Email bị trùng trong file tại dòng " + currentMainRow);
        if (!sdtsInFile.add(sdtNorm))
          throw new RuntimeException(
                  "Số điện thoại bị trùng trong file tại dòng " + currentMainRow);

        // Kiểm tra trùng DB
        if (adKhachHangRepository.existsKhachHangByEmailIgnoreCase(emailNorm))
          throw new RuntimeException("Email đã tồn tại trong hệ thống tại dòng " + currentMainRow);
        if (adKhachHangRepository.existsKhachHangBySoDienThoai(sdtNorm))
          throw new RuntimeException(
                  "Số điện thoại đã tồn tại trong hệ thống tại dòng " + currentMainRow);

        // ===== XỬ LÝ 3 DÒNG ĐỊA CHỈ =====
        List<DiaChi> diaChiList = new ArrayList<>();
        int defaultCount = 0;

        for (int offset = 0; offset < 3; offset++) {
          Row addrRow = sheet.getRow(rowIndex + offset);
          if (addrRow == null) continue;

          String provinceName = Helper.getCellValue(addrRow.getCell(5));
          String wardName = Helper.getCellValue(addrRow.getCell(6));
          String detailAddr = Helper.getCellValue(addrRow.getCell(7));
          String macDinhRaw = Helper.getCellValue(addrRow.getCell(8));
          int currentAddrRow = rowIndex + offset + 1;

          boolean isEmptyAddress =
                  (provinceName == null || provinceName.isBlank())
                          && (wardName == null || wardName.isBlank())
                          && (detailAddr == null || detailAddr.isBlank());
          if (isEmptyAddress) continue;

          if (provinceName == null || provinceName.isBlank())
            throw new RuntimeException(
                    "Tỉnh/thành phố không được để trống tại dòng " + currentAddrRow);
          if (wardName == null || wardName.isBlank())
            throw new RuntimeException("Phường/xã không được để trống tại dòng " + currentAddrRow);
          if (detailAddr == null || detailAddr.isBlank())
            throw new RuntimeException(
                    "Địa chỉ chi tiết không được để trống tại dòng " + currentAddrRow);

          provinceName =
                  provinceName
                          .trim()
                          .replaceFirst("(?i)^tỉnh\\s+", "")
                          .replaceFirst("(?i)^thành phố\\s+", "")
                          .trim();
          ProvinceResponse province = provinceMap.get(provinceName.toLowerCase());
          if (province == null)
            throw new RuntimeException(
                    "Tỉnh '" + provinceName + "' không tồn tại tại dòng " + currentAddrRow);

          String provinceCode = String.valueOf(province.getCode());
          if (!wardCache.containsKey(provinceCode)) {
            List<WardResponse> wards = addressService.getWards(provinceCode);
            if (wards == null)
              throw new RuntimeException(
                      "Không thể lấy danh sách phường/xã cho tỉnh "
                              + province.getName()
                              + " tại dòng "
                              + currentAddrRow);
            wardCache.put(provinceCode, wards);
          }
          List<WardResponse> wards = wardCache.get(provinceCode);
          WardResponse ward =
                  wards.stream()
                          .filter(w -> w.getName().equalsIgnoreCase(wardName.trim()))
                          .findFirst()
                          .orElseThrow(
                                  () ->
                                          new RuntimeException(
                                                  "Phường/xã '"
                                                          + wardName
                                                          + "' không tồn tại tại dòng "
                                                          + currentAddrRow));

          String detailTrim = detailAddr.trim();
          if (detailTrim.length() <= 2)
            throw new RuntimeException(
                    "Địa chỉ chi tiết phải có hơn 2 ký tự tại dòng " + currentAddrRow);
          if (detailTrim.length() >= 70)
            throw new RuntimeException(
                    "Địa chỉ chi tiết không được vượt quá 70 ký tự tại dòng " + currentAddrRow);
          if (detailTrim.matches(".*[#@!$%^&*(){}\\[\\]<>?|\\\\=+\"'`~;].*"))
            throw new RuntimeException(
                    "Địa chỉ chi tiết chứa ký tự đặc biệt không hợp lệ tại dòng " + currentAddrRow);

          boolean isDefault = false;
          if (macDinhRaw != null && !macDinhRaw.isBlank()) {
            if (macDinhRaw.equalsIgnoreCase("P")) {
              isDefault = true;
              defaultCount++;
            } else {
              throw new RuntimeException(
                      "Cột mặc định chỉ được nhập 'P' hoặc để trống tại dòng " + currentAddrRow);
            }
          }

          DiaChi dc = new DiaChi();
          dc.setMaTinhThanh(String.valueOf(province.getCode()));
          dc.setTinhThanh(province.getName());
          dc.setMaPhuongXa(String.valueOf(ward.getCode()));
          dc.setPhuongXa(ward.getName());
          dc.setDiaChiChiTiet(detailTrim);
          dc.setDiaChiMacDinh(isDefault);
          diaChiList.add(dc);
        }

        if (diaChiList.isEmpty())
          throw new RuntimeException(
                  "Khách hàng phải có ít nhất 1 địa chỉ tại dòng " + currentMainRow);
        if (defaultCount > 1)
          throw new RuntimeException(
                  "Chỉ được phép có tối đa 1 địa chỉ mặc định tại dòng " + currentMainRow);

        // *** FIX: Nếu không có địa chỉ mặc định, tự động set cái đầu tiên ***
        if (defaultCount == 0 && !diaChiList.isEmpty()) {
          diaChiList.get(0).setDiaChiMacDinh(true);
        }

        // Tạo khách hàng
        KhachHang kh = new KhachHang();
        kh.setHoVaTen(hoTenNorm);
        kh.setNgaySinh(ngaySinh);
        kh.setGioiTinh(gioiTinh);
        kh.setEmail(emailNorm);
        kh.setSoDienThoai(sdtNorm);
        kh.setAnhKhachHang(Helper.DEFAULT_AVATAR_URL);
        kh.setTrangThai(EntityStatus.ACTIVE);
        adKhachHangRepository.save(kh);

        for (DiaChi dc : diaChiList) {
          dc.setKhachHang(kh);
        }
        adDiaChiRepository.saveAll(diaChiList);
      }

      if (!hasData) {
        throw new RuntimeException("File không chứa dữ liệu nào để import. Vui lòng kiểm tra lại.");
      }

    } catch (Exception e) {
      throw new RuntimeException("Lỗi import khách hàng: " + e.getMessage(), e);
    }
  }
}