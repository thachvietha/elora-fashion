package udpm.hn.server.core.admin.nhanvien.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienExportExcelRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.AddAndUpdateNhanVienRequest;
import udpm.hn.server.core.admin.nhanvien.service.ADNhanVienService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_NHAN_VIEN)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NhanVienController {
  ADNhanVienService adNhanVienService;

  @GetMapping()
  public ResponseEntity<?> getNhanVien(@ModelAttribute ADSearchNhanVienRequest request) {
    return Helper.createResponseEntity(adNhanVienService.getAllNhanVien(request));
  }

  @GetMapping("/vai-tro")
  public ResponseEntity<?> getDataVaiTroCombobox() {
    return Helper.createResponseEntity(adNhanVienService.getDataVaiTroCombobox());
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> detailNhanVien(@PathVariable("id") String id) {
    return Helper.createResponseEntity(adNhanVienService.detailNhanVien(id));
  }

  //    @PostMapping(
  //            value = "/add-nhan-vien",
  //            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  //    )
  //    public ResponseEntity<?> addNhanVien(
  //            @ModelAttribute AddAndUpdateNhanVienRequest request
  //    ) {
  //        return Helper.createResponseEntity(
  //                adNhanVienService.addNhanVien(request)
  //        );
  //    }
  //
  //    @PutMapping(
  //            value = "/update-nhan-vien/{id}",
  //            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  //    )
  //    public ResponseEntity<?> updateNhanVien(
  //            @PathVariable String id,
  //            @ModelAttribute AddAndUpdateNhanVienRequest request
  //    ) {
  //        return Helper.createResponseEntity(
  //                adNhanVienService.updateNhanVien(request, id)
  //        );
  //    }
  //

  @PostMapping("/add-nhan-vien")
  public ResponseEntity<?> addNhanVien(@RequestBody AddAndUpdateNhanVienRequest request) {
    return Helper.createResponseEntity(adNhanVienService.addNhanVien(request));
  }

  @PutMapping("/update-nhan-vien/{id}")
  public ResponseEntity<?> updateNhanVien(
      @PathVariable String id, @RequestBody AddAndUpdateNhanVienRequest request) {
    return Helper.createResponseEntity(adNhanVienService.updateNhanVien(request, id));
  }

  @PutMapping("/change-status-nhan-vien/{id}")
  public ResponseEntity<?> changeStatusNhanVien(@PathVariable("id") String id) {
    return Helper.createResponseEntity(adNhanVienService.changeStatusNhanVien(id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportNhanVien(
      @ModelAttribute ADSearchNhanVienExportExcelRequest request) {

    ResponseObject<byte[]> response = adNhanVienService.xuatExcelNhanVien(request);

    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_nhan_vien.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }

  @GetMapping("/download-template")
  public ResponseEntity<Resource> downloadTemplate() {

    ByteArrayResource resource = adNhanVienService.dowloadTemplateNhanVien();

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_nhan_vien.xlsx")
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(resource);
  }

  @PostMapping("/import")
  public ResponseEntity<?> importNhanVien(@RequestParam("file") MultipartFile file) {

    if (file.isEmpty()) {
      return ResponseEntity.badRequest().body("File không được để trống");
    }

    try {
      adNhanVienService.importNhanVien(file);
      return ResponseEntity.ok("Import thành công");
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("Import thất bại: " + e.getMessage());
    }
  }
}
