package udpm.hn.server.core.admin.giaoca.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.giaoca.model.request.KetCaRequest;
import udpm.hn.server.core.admin.giaoca.model.request.NhanCaRequest;
import udpm.hn.server.core.admin.giaoca.service.GiaoCaService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

import udpm.hn.server.core.admin.giaoca.model.request.ForceCloseRequest;
import udpm.hn.server.core.admin.giaoca.model.request.LichSuHoatDongRequest;
import udpm.hn.server.core.common.base.ResponseObject;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_GIAO_CA)
@RequiredArgsConstructor
public class GiaoCaController {

  private final GiaoCaService giaoCaService;

  @GetMapping("/current")
  public ResponseEntity<?> getCurrentGiaoCa() {
    return ResponseEntity.ok(giaoCaService.getCurrentGiaoCa(Helper.getIdUser()));
  }

  @PostMapping("/nhan-ca")
  public ResponseEntity<?> nhanCa(@Valid @RequestBody NhanCaRequest request) {
    return ResponseEntity.ok(giaoCaService.nhanCa(Helper.getIdUser(), request));
  }

  @PostMapping("/ket-ca")
  public ResponseEntity<?> ketCa(@Valid @RequestBody KetCaRequest request) {
    return ResponseEntity.ok(giaoCaService.ketCa(Helper.getIdUser(), request));
  }

  @PreAuthorize("hasAuthority('ADMIN')")
  @PostMapping("/force-close")
  public ResponseEntity<?> forceClose(
      @Valid
          @RequestBody
          ForceCloseRequest request) {
    return ResponseEntity.ok(giaoCaService.forceClose(request));
  }

  @PreAuthorize("hasAuthority('ADMIN')")
  @GetMapping("/lich-su")
  public ResponseEntity<?> getLichSuHoatDong(
      LichSuHoatDongRequest request) {
    return ResponseEntity.ok(
        ResponseObject.successForward(
            giaoCaService.getLichSuHoatDong(request),
            "Lấy danh sách lịch sử hoạt động thành công"));
  }

  @GetMapping("/chua-xem-ket-ca")
  public ResponseEntity<?> getChuaXemKetCa() {
    return ResponseEntity.ok(giaoCaService.getChuaXemKetCa(Helper.getIdUser()));
  }

  @PutMapping("/{id}/da-xem")
  public ResponseEntity<?> xacNhanDaXem(@PathVariable String id) {
    return ResponseEntity.ok(giaoCaService.xacNhanDaXemKetCa(id, Helper.getIdUser()));
  }
}
