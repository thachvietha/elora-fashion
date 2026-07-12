package udpm.hn.server.core.admin.kichco.service.impl;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.kichco.dto.request.AddKichCoRequest;
import udpm.hn.server.core.admin.kichco.dto.request.SearchKichCoRequest;
import udpm.hn.server.core.admin.kichco.dto.response.KichCoResponse;
import udpm.hn.server.core.admin.kichco.repository.ADKichCoRepository;
import udpm.hn.server.core.admin.kichco.service.KichCoService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.KichCo;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KichCoServiceImpl implements KichCoService {

  private static final Set<String> STANDARD_SIZES = Set.of("XS", "S", "M", "L", "XL", "XXL");

  ADKichCoRepository kichCoRepository;

  @Override
  public ResponseObject<?> getAllKichCo(SearchKichCoRequest request) {
    if (request.getPage() <= 0) request.setPage(1);
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(kichCoRepository.getAllKichCo(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách kích cỡ thành công");
  }

  @Override
  public ResponseObject<?> getDetailKichCo(String id) {
    return kichCoRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết kích cỡ thành công"))
        .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Kích cỡ không tồn tại"));
  }

  @Override
  public ResponseObject<?> addKichCo(AddKichCoRequest request) {
    String tenKichCo = normalizeSize(request.getTenKichCo());
    Optional<String> validationError = validateStandardSize(tenKichCo);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (kichCoRepository.existsByTenKichCoIgnoreCase(tenKichCo)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên kích cỡ đã tồn tại");
    }
    KichCo kichCo = new KichCo();
    kichCo.setMaKichCo(generateMaKichCo());
    kichCo.setTenKichCo(tenKichCo.toUpperCase());
    kichCoRepository.save(kichCo);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo kích cỡ thành công");
  }

  @Override
  public ResponseObject<?> updateKichCo(String id, AddKichCoRequest request) {
    Optional<KichCo> kichCoOptional = kichCoRepository.findById(id);
    if (kichCoOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Kích cỡ không tồn tại");
    }
    String tenKichCo = normalizeSize(request.getTenKichCo());
    Optional<String> validationError = validateStandardSize(tenKichCo);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    KichCo kichCo = kichCoOptional.get();
    if (kichCoRepository.existsByTenKichCoIgnoreCaseAndIdNot(tenKichCo, kichCo.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên kích cỡ đã tồn tại");
    }
    kichCo.setTenKichCo(tenKichCo.toUpperCase());
    kichCoRepository.save(kichCo);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật kích cỡ thành công");
  }

  @Override
  public ResponseObject<?> changeStatusKichCo(String id) {
    Optional<KichCo> kichCoOptional = kichCoRepository.findById(id);
    if (kichCoOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Kích cỡ không tồn tại");
    }
    KichCo kichCo = kichCoOptional.get();
    kichCo.setTrangThai(
        EntityStatus.ACTIVE.equals(kichCo.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    kichCoRepository.save(kichCo);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái kích cỡ thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelKichCo(SearchKichCoRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Kich co");
      Row header = sheet.createRow(0);
      String[] headers = {
        "STT", "Mã kích cỡ", "Tên kích cỡ", "Trạng thái", "Ngày tạo", "Người tạo"
      };
      for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
      List<KichCoResponse> data = kichCoRepository.getAllKichCoForExport(request);
      for (int i = 0; i < data.size(); i++) {
        KichCoResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaKichCo());
        row.createCell(2).setCellValue(item.getTenKichCo());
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

  private String generateMaKichCo() {
    int sequence = Optional.ofNullable(kichCoRepository.getNextMaKichCoSequence()).orElse(1);
    String maKichCo = "KC" + sequence;
    while (kichCoRepository.existsByMaKichCo(maKichCo)) {
      sequence++;
      maKichCo = "KC" + sequence;
    }
    return maKichCo;
  }

  private Optional<String> validateStandardSize(String size) {
    if (size == null || !STANDARD_SIZES.contains(size.toUpperCase())) {
      return Optional.of("Kích cỡ chỉ chấp nhận một trong các giá trị: XS, S, M, L, XL, XXL");
    }
    return Optional.empty();
  }

  private String normalizeSize(String size) {
    return size == null ? null : size.trim().toUpperCase();
  }
}
