package udpm.hn.server.core.admin.xuatxu.controller;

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
import udpm.hn.server.core.admin.xuatxu.dto.request.AddXuatXuRequest;
import udpm.hn.server.core.admin.xuatxu.dto.request.SearchXuatXuRequest;
import udpm.hn.server.core.admin.xuatxu.service.XuatXuService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_XUAT_XU)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class XuatXuController {

  XuatXuService xuatXuService;

  @GetMapping
  public ResponseEntity<?> getAllXuatXu(SearchXuatXuRequest request) {
    return Helper.createResponseEntity(xuatXuService.getAllXuatXu(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailXuatXu(@PathVariable String id) {
    return Helper.createResponseEntity(xuatXuService.getDetailXuatXu(id));
  }

  @PostMapping
  public ResponseEntity<?> addXuatXu(@RequestBody AddXuatXuRequest request) {
    return Helper.createResponseEntity(xuatXuService.addXuatXu(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateXuatXu(
      @PathVariable String id, @RequestBody AddXuatXuRequest request) {
    return Helper.createResponseEntity(xuatXuService.updateXuatXu(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusXuatXu(@PathVariable String id) {
    return Helper.createResponseEntity(xuatXuService.changeStatusXuatXu(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportExcel(SearchXuatXuRequest request) {
    var response = xuatXuService.exportExcelXuatXu(request);
    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_xuat_xu.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }
}
