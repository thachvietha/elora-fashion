package udpm.hn.server.core.admin.hoatiet.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.hoatiet.dto.request.AddHoaTietRequest;
import udpm.hn.server.core.admin.hoatiet.dto.request.SearchHoaTietRequest;
import udpm.hn.server.core.admin.hoatiet.service.HoaTietService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_HOA_TIET)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HoaTietController {

  HoaTietService hoaTietService;

  @GetMapping
  public ResponseEntity<?> getAllHoaTiet(SearchHoaTietRequest request) {
    return Helper.createResponseEntity(hoaTietService.getAllHoaTiet(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailHoaTiet(@PathVariable String id) {
    return Helper.createResponseEntity(hoaTietService.getDetailHoaTiet(id));
  }

  @PostMapping
  public ResponseEntity<?> addHoaTiet(@RequestBody AddHoaTietRequest request) {
    return Helper.createResponseEntity(hoaTietService.addHoaTiet(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateHoaTiet(
      @PathVariable String id, @RequestBody AddHoaTietRequest request) {
    return Helper.createResponseEntity(hoaTietService.updateHoaTiet(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusHoaTiet(@PathVariable String id) {
    return Helper.createResponseEntity(hoaTietService.changeStatusHoaTiet(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchHoaTietRequest request) {
    var response = hoaTietService.exportExcelHoaTiet(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_hoa_tiet.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }
}
