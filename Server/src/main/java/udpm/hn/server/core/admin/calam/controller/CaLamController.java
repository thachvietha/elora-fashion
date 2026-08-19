package udpm.hn.server.core.admin.calam.controller;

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
import udpm.hn.server.core.admin.calam.dto.request.AddAndUpdateCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.request.QuickCreateDemoRequest;
import udpm.hn.server.core.admin.calam.dto.request.SearchCaLamRequest;
import udpm.hn.server.core.admin.calam.service.CaLamService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_CA_LAM)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CaLamController {
  CaLamService caLamService;

  @GetMapping()
  public ResponseEntity<?> getAllCaLam(SearchCaLamRequest request) {
    return Helper.createResponseEntity(caLamService.getAllCaLam(request));
  }

  @PostMapping()
  public ResponseEntity<?> addCaLam(@RequestBody AddAndUpdateCaLamRequest request) {
    return Helper.createResponseEntity(caLamService.addCaLam(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateCaLam(
      @RequestBody AddAndUpdateCaLamRequest request, @PathVariable String id) {
    return Helper.createResponseEntity(caLamService.updateCaLam(request, id));
  }

  @PatchMapping("/{id}")
  public ResponseEntity<?> changeStatusCaLam(@PathVariable String id) {
    return Helper.createResponseEntity(caLamService.changeStatusCaLam(id));
  }

  @PostMapping("/quick-create-demo")
  public ResponseEntity<?> quickCreateDemoCaLam(
      @RequestBody(required = false) QuickCreateDemoRequest request) {
    return Helper.createResponseEntity(caLamService.quickCreateDemoCaLam(request));
  }
}
