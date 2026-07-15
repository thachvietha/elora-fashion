package udpm.hn.server.core.admin.khoa.service.impl;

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
import udpm.hn.server.core.admin.khoa.dto.request.AddKhoaRequest;
import udpm.hn.server.core.admin.khoa.dto.request.SearchKhoaRequest;
import udpm.hn.server.core.admin.khoa.dto.response.KhoaResponse;
import udpm.hn.server.core.admin.khoa.repository.ADKhoaRepository;
import udpm.hn.server.core.admin.khoa.service.KhoaService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.Khoa;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KhoaServiceImpl implements KhoaService {

  ADKhoaRepository khoaRepository;

  @Override
  public ResponseObject<?> getAllKhoa(SearchKhoaRequest request) {
    if (request.getPage() <= 0) request.setPage(1);
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(khoaRepository.getAllKhoa(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách khoá thành công");
  }

  @Override
  public ResponseObject<?> getDetailKhoa(String id) {
    return khoaRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết khoá thành công"))
        .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khoá không tồn tại"));
  }

  @Override
  public ResponseObject<?> addKhoa(AddKhoaRequest request) {
    String tenKhoa = ProductValidationUtils.normalizeName(request.getTenKhoa());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenKhoa, "Tên khoá", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (khoaRepository.existsByTenKhoaIgnoreCase(tenKhoa)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên khoá đã tồn tại");
    }
    Khoa khoa = new Khoa();
    khoa.setMaKhoa(generateMaKhoa());
    khoa.setTenKhoa(tenKhoa);
    khoaRepository.save(khoa);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo khoá thành công");
  }

  @Override
  public ResponseObject<?> updateKhoa(String id, AddKhoaRequest request) {
    Optional<Khoa> khoaOptional = khoaRepository.findById(id);
    if (khoaOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khoá không tồn tại");
    }
    String tenKhoa = ProductValidationUtils.normalizeName(request.getTenKhoa());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenKhoa, "Tên khoá", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    Khoa khoa = khoaOptional.get();
    if (khoaRepository.existsByTenKhoaIgnoreCaseAndIdNot(tenKhoa, khoa.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên khoá đã tồn tại");
    }
    khoa.setTenKhoa(tenKhoa);
    khoaRepository.save(khoa);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật khoá thành công");
  }

  @Override
  public ResponseObject<?> changeStatusKhoa(String id) {
    Optional<Khoa> khoaOptional = khoaRepository.findById(id);
    if (khoaOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Khoá không tồn tại");
    }
    Khoa khoa = khoaOptional.get();
    khoa.setTrangThai(
        EntityStatus.ACTIVE.equals(khoa.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    khoaRepository.save(khoa);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái khoá thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelKhoa(SearchKhoaRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Khoa");
      Row header = sheet.createRow(0);
      String[] headers = {"STT", "Mã khoá", "Tên khoá", "Trạng thái", "Ngày tạo", "Người tạo"};
      for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
      List<KhoaResponse> data = khoaRepository.getAllKhoaForExport(request);
      for (int i = 0; i < data.size(); i++) {
        KhoaResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaKhoa());
        row.createCell(2).setCellValue(item.getTenKhoa());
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
      for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
      workbook.write(out);
      return ResponseObject.successForward(out.toByteArray(), "Xuất Excel thành công");
    } catch (Exception e) {
      return ResponseObject.errorForward("Xuất Excel thất bại", HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  private String generateMaKhoa() {
    int sequence = Optional.ofNullable(khoaRepository.getNextMaKhoaSequence()).orElse(1);
    String maKhoa = "KH" + sequence;
    while (khoaRepository.existsByMaKhoa(maKhoa)) {
      sequence++;
      maKhoa = "KH" + sequence;
    }
    return maKhoa;
  }
}
