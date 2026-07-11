package udpm.hn.server.core.admin.xuatxu.service.impl;

import java.io.ByteArrayOutputStream;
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
import udpm.hn.server.core.admin.xuatxu.dto.request.AddXuatXuRequest;
import udpm.hn.server.core.admin.xuatxu.dto.request.SearchXuatXuRequest;
import udpm.hn.server.core.admin.xuatxu.dto.response.XuatXuResponse;
import udpm.hn.server.core.admin.xuatxu.repository.ADXuatXuRepository;
import udpm.hn.server.core.admin.xuatxu.service.XuatXuService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.XuatXu;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class XuatXuServiceImpl implements XuatXuService {

  ADXuatXuRepository xuatXuRepository;

  @Override
  public ResponseObject<?> getAllXuatXu(SearchXuatXuRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }

    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(xuatXuRepository.getAllXuatXu(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách xuất xứ thành công");
  }

  @Override
  public ResponseObject<?> getDetailXuatXu(String id) {
    return xuatXuRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết xuất xứ thành công"))
        .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Xuất xứ không tồn tại"));
  }

  @Override
  public ResponseObject<?> addXuatXu(AddXuatXuRequest request) {
    String tenXuatXu = ProductValidationUtils.normalizeName(request.getTenXuatXu());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenXuatXu, "Tên xuất xứ", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }

    if (xuatXuRepository.existsByTenXuatXuIgnoreCase(tenXuatXu)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên xuất xứ đã tồn tại");
    }

    XuatXu xuatXu = new XuatXu();
    xuatXu.setMaXuatXu(generateMaXuatXu());
    xuatXu.setTenXuatXu(tenXuatXu);
    xuatXuRepository.save(xuatXu);

    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo xuất xứ thành công");
  }

  @Override
  public ResponseObject<?> updateXuatXu(String id, AddXuatXuRequest request) {
    Optional<XuatXu> xuatXuOptional = xuatXuRepository.findById(id);
    if (xuatXuOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Xuất xứ không tồn tại");
    }

    String tenXuatXu = ProductValidationUtils.normalizeName(request.getTenXuatXu());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenXuatXu, "Tên xuất xứ", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }

    XuatXu xuatXu = xuatXuOptional.get();
    if (xuatXuRepository.existsByTenXuatXuIgnoreCaseAndIdNot(tenXuatXu, xuatXu.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên xuất xứ đã tồn tại");
    }

    xuatXu.setTenXuatXu(tenXuatXu);
    xuatXuRepository.save(xuatXu);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật xuất xứ thành công");
  }

  @Override
  public ResponseObject<?> changeStatusXuatXu(String id) {
    Optional<XuatXu> xuatXuOptional = xuatXuRepository.findById(id);
    if (xuatXuOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Xuất xứ không tồn tại");
    }

    XuatXu xuatXu = xuatXuOptional.get();
    xuatXu.setTrangThai(
        EntityStatus.ACTIVE.equals(xuatXu.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    xuatXuRepository.save(xuatXu);

    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái xuất xứ thành công");
  }

  private String generateMaXuatXu() {
    int sequence = Optional.ofNullable(xuatXuRepository.getNextMaXuatXuSequence()).orElse(1);
    String maXuatXu = "XX" + sequence;
    while (xuatXuRepository.existsByMaXuatXu(maXuatXu)) {
      sequence++;
      maXuatXu = "XX" + sequence;
    }
    return maXuatXu;
  }

  @Override
  public ResponseObject<byte[]> exportExcelXuatXu(SearchXuatXuRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Xuat xu");
      Row header = sheet.createRow(0);
      String[] headers = {
        "STT", "Mã xuất xứ", "Tên xuất xứ", "Trạng thái", "Ngày tạo", "Người tạo"
      };
      for (int i = 0; i < headers.length; i++) {
        header.createCell(i).setCellValue(headers[i]);
      }

      List<XuatXuResponse> data = xuatXuRepository.getAllXuatXuForExport(request);
      for (int i = 0; i < data.size(); i++) {
        XuatXuResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaXuatXu());
        row.createCell(2).setCellValue(item.getTenXuatXu());
        row.createCell(3)
            .setCellValue(
                EntityStatus.ACTIVE.ordinal() == item.getTrangThai()
                    ? "Hoạt động"
                    : "Ngừng hoạt động");
        row.createCell(4)
            .setCellValue(
                item.getNgayTao() == null
                    ? ""
                    : Helper.formatDate(
                        java.time.Instant.ofEpochMilli(item.getNgayTao())
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate(),
                        "dd/MM/yyyy"));
        row.createCell(5).setCellValue(item.getNguoiTao() == null ? "" : item.getNguoiTao());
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
}
