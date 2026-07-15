package udpm.hn.server.core.admin.hoatiet.service.impl;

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
import udpm.hn.server.core.admin.hoatiet.dto.request.AddHoaTietRequest;
import udpm.hn.server.core.admin.hoatiet.dto.request.SearchHoaTietRequest;
import udpm.hn.server.core.admin.hoatiet.dto.response.HoaTietResponse;
import udpm.hn.server.core.admin.hoatiet.repository.ADHoaTietRepository;
import udpm.hn.server.core.admin.hoatiet.service.HoaTietService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.HoaTiet;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.ProductValidationUtils;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HoaTietServiceImpl implements HoaTietService {

  ADHoaTietRepository hoaTietRepository;

  @Override
  public ResponseObject<?> getAllHoaTiet(SearchHoaTietRequest request) {
    if (request.getPage() <= 0) request.setPage(1);
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(hoaTietRepository.getAllHoaTiet(request, pageable)),
        HttpStatus.OK,
        "Lấy danh sách hoạ tiết thành công");
  }

  @Override
  public ResponseObject<?> getDetailHoaTiet(String id) {
    return hoaTietRepository
        .getDetailById(id)
        .map(data -> new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết hoạ tiết thành công"))
        .orElseGet(
            () -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hoạ tiết không tồn tại"));
  }

  @Override
  public ResponseObject<?> addHoaTiet(AddHoaTietRequest request) {
    String tenHoaTiet = ProductValidationUtils.normalizeName(request.getTenHoaTiet());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenHoaTiet, "Tên hoạ tiết", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    if (hoaTietRepository.existsByTenHoaTietIgnoreCase(tenHoaTiet)) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên hoạ tiết đã tồn tại");
    }
    HoaTiet hoaTiet = new HoaTiet();
    hoaTiet.setMaHoaTiet(generateMaHoaTiet());
    hoaTiet.setTenHoaTiet(tenHoaTiet);
    hoaTietRepository.save(hoaTiet);
    return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo hoạ tiết thành công");
  }

  @Override
  public ResponseObject<?> updateHoaTiet(String id, AddHoaTietRequest request) {
    Optional<HoaTiet> hoaTietOptional = hoaTietRepository.findById(id);
    if (hoaTietOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hoạ tiết không tồn tại");
    }
    String tenHoaTiet = ProductValidationUtils.normalizeName(request.getTenHoaTiet());
    Optional<String> validationError =
        ProductValidationUtils.validateName(tenHoaTiet, "Tên hoạ tiết", 2, 100, false);
    if (validationError.isPresent()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, validationError.get());
    }
    HoaTiet hoaTiet = hoaTietOptional.get();
    if (hoaTietRepository.existsByTenHoaTietIgnoreCaseAndIdNot(tenHoaTiet, hoaTiet.getId())) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên hoạ tiết đã tồn tại");
    }
    hoaTiet.setTenHoaTiet(tenHoaTiet);
    hoaTietRepository.save(hoaTiet);
    return new ResponseObject<>(null, HttpStatus.OK, "Cập nhật hoạ tiết thành công");
  }

  @Override
  public ResponseObject<?> changeStatusHoaTiet(String id) {
    Optional<HoaTiet> hoaTietOptional = hoaTietRepository.findById(id);
    if (hoaTietOptional.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Hoạ tiết không tồn tại");
    }
    HoaTiet hoaTiet = hoaTietOptional.get();
    hoaTiet.setTrangThai(
        EntityStatus.ACTIVE.equals(hoaTiet.getTrangThai())
            ? EntityStatus.INACTIVE
            : EntityStatus.ACTIVE);
    hoaTietRepository.save(hoaTiet);
    return new ResponseObject<>(null, HttpStatus.OK, "Đổi trạng thái hoạ tiết thành công");
  }

  @Override
  public ResponseObject<byte[]> exportExcelHoaTiet(SearchHoaTietRequest request) {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Hoa tiet");
      Row header = sheet.createRow(0);
      String[] headers = {
        "STT", "Mã hoạ tiết", "Tên hoạ tiết", "Trạng thái", "Ngày tạo", "Người tạo"
      };
      for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
      List<HoaTietResponse> data = hoaTietRepository.getAllHoaTietForExport(request);
      for (int i = 0; i < data.size(); i++) {
        HoaTietResponse item = data.get(i);
        Row row = sheet.createRow(i + 1);
        row.createCell(0).setCellValue(i + 1);
        row.createCell(1).setCellValue(item.getMaHoaTiet());
        row.createCell(2).setCellValue(item.getTenHoaTiet());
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

  private String generateMaHoaTiet() {
    int sequence = Optional.ofNullable(hoaTietRepository.getNextMaHoaTietSequence()).orElse(1);
    String maHoaTiet = "HT" + sequence;
    while (hoaTietRepository.existsByMaHoaTiet(maHoaTiet)) {
      sequence++;
      maHoaTiet = "HT" + sequence;
    }
    return maHoaTiet;
  }
}
