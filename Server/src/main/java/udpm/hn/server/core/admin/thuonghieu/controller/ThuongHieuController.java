package udpm.hn.server.core.admin.thuonghieu.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.thuonghieu.dto.request.AddThuongHieuRequest;
import udpm.hn.server.core.admin.thuonghieu.dto.request.SearchThuongHieuRequest;
import udpm.hn.server.core.admin.thuonghieu.service.ThuongHieuService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_THUONG_HIEU)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ThuongHieuController {

  ThuongHieuService thuongHieuService;

  @GetMapping
  public ResponseEntity<?> getAllThuongHieu(SearchThuongHieuRequest request) {
    return Helper.createResponseEntity(thuongHieuService.getAllThuongHieu(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailThuongHieu(@PathVariable String id) {
    return Helper.createResponseEntity(thuongHieuService.getDetailThuongHieu(id));
  }

  @PostMapping
  public ResponseEntity<?> addThuongHieu(@RequestBody AddThuongHieuRequest request) {
    return Helper.createResponseEntity(thuongHieuService.addThuongHieu(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateThuongHieu(
      @PathVariable String id, @RequestBody AddThuongHieuRequest request) {
    return Helper.createResponseEntity(thuongHieuService.updateThuongHieu(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusThuongHieu(@PathVariable String id) {
    return Helper.createResponseEntity(thuongHieuService.changeStatusThuongHieu(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchThuongHieuRequest request) {
    var response = thuongHieuService.exportExcelThuongHieu(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_thuong_hieu.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }
}
