package udpm.hn.server.core.admin.kichco.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.kichco.dto.request.AddKichCoRequest;
import udpm.hn.server.core.admin.kichco.dto.request.SearchKichCoRequest;
import udpm.hn.server.core.admin.kichco.service.KichCoService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_KICH_CO)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KichCoController {

  KichCoService kichCoService;

  @GetMapping
  public ResponseEntity<?> getAllKichCo(SearchKichCoRequest request) {
    return Helper.createResponseEntity(kichCoService.getAllKichCo(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailKichCo(@PathVariable String id) {
    return Helper.createResponseEntity(kichCoService.getDetailKichCo(id));
  }

  @PostMapping
  public ResponseEntity<?> addKichCo(@RequestBody AddKichCoRequest request) {
    return Helper.createResponseEntity(kichCoService.addKichCo(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateKichCo(
      @PathVariable String id, @RequestBody AddKichCoRequest request) {
    return Helper.createResponseEntity(kichCoService.updateKichCo(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusKichCo(@PathVariable String id) {
    return Helper.createResponseEntity(kichCoService.changeStatusKichCo(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchKichCoRequest request) {
    var response = kichCoService.exportExcelKichCo(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_kich_co.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }
}
