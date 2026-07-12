package udpm.hn.server.core.admin.mausac.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.mausac.dto.request.AddMauSacRequest;
import udpm.hn.server.core.admin.mausac.dto.request.SearchMauSacRequest;
import udpm.hn.server.core.admin.mausac.service.MauSacService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_MAU_SAC)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MauSacController {

  MauSacService mauSacService;

  @GetMapping
  public ResponseEntity<?> getAllMauSac(SearchMauSacRequest request) {
    return Helper.createResponseEntity(mauSacService.getAllMauSac(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailMauSac(@PathVariable String id) {
    return Helper.createResponseEntity(mauSacService.getDetailMauSac(id));
  }

  @PostMapping
  public ResponseEntity<?> addMauSac(@RequestBody AddMauSacRequest request) {
    return Helper.createResponseEntity(mauSacService.addMauSac(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateMauSac(
      @PathVariable String id, @RequestBody AddMauSacRequest request) {
    return Helper.createResponseEntity(mauSacService.updateMauSac(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusMauSac(@PathVariable String id) {
    return Helper.createResponseEntity(mauSacService.changeStatusMauSac(id));
  }
}
