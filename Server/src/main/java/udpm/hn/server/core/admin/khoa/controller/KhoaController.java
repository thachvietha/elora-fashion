package udpm.hn.server.core.admin.khoa.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.khoa.dto.request.AddKhoaRequest;
import udpm.hn.server.core.admin.khoa.dto.request.SearchKhoaRequest;
import udpm.hn.server.core.admin.khoa.service.KhoaService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_KHOA)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KhoaController {

  KhoaService khoaService;

  @GetMapping
  public ResponseEntity<?> getAllKhoa(SearchKhoaRequest request) {
    return Helper.createResponseEntity(khoaService.getAllKhoa(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailKhoa(@PathVariable String id) {
    return Helper.createResponseEntity(khoaService.getDetailKhoa(id));
  }

  @PostMapping
  public ResponseEntity<?> addKhoa(@RequestBody AddKhoaRequest request) {
    return Helper.createResponseEntity(khoaService.addKhoa(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateKhoa(
      @PathVariable String id, @RequestBody AddKhoaRequest request) {
    return Helper.createResponseEntity(khoaService.updateKhoa(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusKhoa(@PathVariable String id) {
    return Helper.createResponseEntity(khoaService.changeStatusKhoa(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchKhoaRequest request) {
    var response = khoaService.exportExcelKhoa(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_khoa.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }
}
