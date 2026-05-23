package udpm.hn.server.core.admin.khachhang.controller;

import jakarta.validation.Valid;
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
import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangExportExcelRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchLichSuKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.service.ADDiaChiService;
import udpm.hn.server.core.admin.khachhang.service.ADKhachHangService;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_KHACH_HANG)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KhachHangController {
  ADKhachHangService adKhachHangService;
  ADDiaChiService adDiaChiService;

  @GetMapping()
  public ResponseEntity<?> getAllKhachHang(@ModelAttribute ADSearchKhachHangRequest request) {
    return Helper.createResponseEntity(adKhachHangService.getAllKhachHang(request));
  }

  @GetMapping("/{id}/lich-su")
  public ResponseEntity<?> getAllLichSuKhachHang(
      @ModelAttribute ADSearchLichSuKhachHangRequest request, @PathVariable String id) {
    return Helper.createResponseEntity(adKhachHangService.getAllLichSuKhachHang(request, id));
  }

  @PostMapping("/export-excel")
  public ResponseEntity<byte[]> exportNhanVien(
      @ModelAttribute ADSearchKhachHangExportExcelRequest request) {

    ResponseObject<byte[]> response = adKhachHangService.xuatExcelKhachHang(request);

    if (!response.isSuccess()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Danh_sach_khach_hang.xlsx")
        .contentType(
            MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(response.getData());
  }

  //    @PostMapping(
  //            value = "/add-khach-hang",
  //            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  //    )
  //    public ResponseEntity<?> addKhachHang(
  //             @ModelAttribute ADAddAndUpdateKhachHangRequest request
  //    ) {
  //        return Helper.createResponseEntity(
  //                adKhachHangService.addKhachHang(request)
  //        );
  //    }
  //
  //    @PutMapping(
  //            value = "/update-khach-hang/{id}",
  //            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  //    )
  //    public ResponseEntity<?> updateKhachHang(
  //            @PathVariable String id,
  //            @ModelAttribute ADAddAndUpdateKhachHangRequest request
  //    ) {
  //        return Helper.createResponseEntity(
  //                adKhachHangService.updateKhachHang(request, id)
  //        );
  //    }
  @PostMapping("/add-khach-hang")
  public ResponseEntity<?> addKhachHang(
      @Valid @RequestBody ADAddAndUpdateKhachHangRequest request) {
    return Helper.createResponseEntity(adKhachHangService.addKhachHang(request));
  }

  @PutMapping("/update-khach-hang/{id}")
  public ResponseEntity<?> updateKhachHang(
      @PathVariable String id, @Valid @RequestBody ADAddAndUpdateKhachHangRequest request) {
    return Helper.createResponseEntity(adKhachHangService.updateKhachHang(request, id));
  }

  @PutMapping("/change-status-khach-hang/{id}")
  public ResponseEntity<?> changeStatusKhachHang(@PathVariable("id") String id) {
    return Helper.createResponseEntity(adKhachHangService.changeStatusKhachHang(id));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailKhachHang(
      @PathVariable String id, @ModelAttribute ADSearchDiaChiKhachHangRequest request) {
    return Helper.createResponseEntity(adKhachHangService.detailKhachHang(id, request));
  }

  @GetMapping("/dia-chi-khach-hang")
  public ResponseEntity<?> getAllDiaChiKhachHang(
      @ModelAttribute ADSearchDiaChiKhachHangRequest request) {
    return Helper.createResponseEntity(adDiaChiService.getAllDiaChiKhachHang(request));
  }

  @PostMapping("/add-dia-chi-khach-hang")
  public ResponseEntity<?> addDiaChiKhachHang(
      @Valid @RequestBody ADAddAndUpdateDiaChiKhachHangRequest request) {
    return Helper.createResponseEntity(adDiaChiService.addDiaChiKhachHang(request));
  }

  @PutMapping("/update-dia-chi-khach-hang/{id}")
  public ResponseEntity<?> updateDiaChiKhachHang(
      @Valid @RequestBody ADAddAndUpdateDiaChiKhachHangRequest request, @PathVariable String id) {
    return Helper.createResponseEntity(adDiaChiService.updateDiaChiKhachHang(request, id));
  }

  @PutMapping("/change-status-dia-chi-khach-hang/{id}")
  public ResponseEntity<?> changeStatusDiaChiKhachHang(@PathVariable String id) {
    return Helper.createResponseEntity(adDiaChiService.changeStatusDiaChiKhachHang(id));
  }

  @GetMapping("/download-template")
  public ResponseEntity<Resource> downloadTemplate() {

    ByteArrayResource resource = adKhachHangService.dowloadTemplateKhachHang();

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_khach_hang.xlsx")
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(resource);
  }

  @PostMapping("/import")
  public ResponseEntity<?> importKhachHang(@RequestParam("file") MultipartFile file) {

    if (file.isEmpty()) {
      return ResponseEntity.badRequest().body("File không được để trống");
    }

    try {
      adKhachHangService.importKhachHang(file);
      return ResponseEntity.ok("Import thành công");
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("Import thất bại: " + e.getMessage());
    }
  }
}
