package udpm.hn.server.core.admin.thuonghieu.service.impl;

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
import udpm.hn.server.core.admin.thuonghieu.dto.request.AddThuongHieuRequest;
import udpm.hn.server.core.admin.thuonghieu.dto.request.SearchThuongHieuRequest;
import udpm.hn.server.core.admin.thuonghieu.dto.response.ThuongHieuResponse;
import udpm.hn.server.core.admin.thuonghieu.repository.ADThuongHieuRepository;
import udpm.hn.server.core.admin.thuonghieu.service.ThuongHieuService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.ThuongHieu;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ThuongHieuServiceImpl implements ThuongHieuService {

  ADThuongHieuRepository thuongHieuRepository;

  @Override
  public ResponseObject<?> getAllThuongHieu(SearchThuongHieuRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(thuongHieuRepository.getAllThuongHieu(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách thương hiệu thành công");
  }

  @Override
  public ResponseObject<?> getDetailThuongHieu(String id) {
    return thuongHieuRepository
        .getDetailById(id)
        .map(
            data ->
                new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết thương hiệu thành công"))
        .orElseGet(
            () -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Thương hiệu không tồn tại"));
  }

  @Override
  public ResponseObject<?> addThuongHieu(AddThuongHieuRequest request) {
    String tenThuongHieu = ProductValidationUtils.normalizeName(request.getTenThuongHieu());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenThuongHieu, "Tên thương hiệu", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (thuongHieuRepository.existsByTenThuongHieuIgnoreCase(tenThuongHieu)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên thương hiệu đã tồn tại");
    }
    ThuongHieu thuongHieu = new ThuongHieu();
    thuongHieu.setMaThuongHieu(generateMaThuongHieu());
    thuongHieu.setTenThuongHieu(tenThuongHieu);
    thuongHieuRepository.save(thuongHieu);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo thương hiệu thành công");
  }

  @Override
  public ResponseObject<?> updateThuongHieu(String id, AddThuongHieuRequest request) {
    Optional<ThuongHieu> thuongHieuOptional = thuongHieuRepository.findById(id);
    if (thuongHieuOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Thương hiệu không tồn tại");
    }
    String tenThuongHieu = ProductValidationUtils.normalizeName(request.getTenThuongHieu());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenThuongHieu, "Tên thương hiệu", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    ThuongHieu thuongHieu = thuongHieuOptional.get();
    if (thuongHieuRepository.existsByTenThuongHieuIgnoreCaseAndIdNot(
        tenThuongHieu, thuongHieu.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên thương hiệu đã tồn tại");
    }
    thuongHieu.setTenThuongHieu(tenThuongHieu);
    thuongHieuRepository.save(thuongHieu);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật thương hiệu thành công");
  }

  @Override
  public ResponseObject<?> changeStatusThuongHieu(String id) {
    Optional<ThuongHieu> thuongHieuOptional = thuongHieuRepository.findById(id);
    if (thuongHieuOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Thương hiệu không tồn tại");
    }
    ThuongHieu thuongHieu = thuongHieuOptional.get();
    thuongHieu.setTrangThai(
        EntityStatus.ACTIVE.equals(thuongHieu.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    thuongHieuRepository.save(thuongHieu);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái thương hiệu thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelThuongHieu(SearchThuongHieuRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Thuong hieu");
      Row header = sheet.createRow(0);
      String[] headers = {
        "STT", "Mã thương hiệu", "Tên thương hiệu", "Trạng thái", "Ngày tạo", "Người tạo"
      };
      for (int i = 0; i < headers.length; i++) {
        header.createCell(i).setCellValue(headers[i]);
      }
      List<ThuongHieuResponse> data = thuongHieuRepository.getAllThuongHieuForExport(request);
      for (int i = 0; i < data.size(); i++) {
        ThuongHieuResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaThuongHieu());
        row.createCell(2).setCellValue(item.getTenThuongHieu());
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

  private String generateMaThuongHieu() {
    int sequence =
        Optional.ofNullable(thuongHieuRepository.getNextMaThuongHieuSequence()).orElse(1);
    String maThuongHieu = "TH" + sequence;
    while (thuongHieuRepository.existsByMaThuongHieu(maThuongHieu)) {
      sequence++;
      maThuongHieu = "TH" + sequence;
    }
    return maThuongHieu;
  }
}
