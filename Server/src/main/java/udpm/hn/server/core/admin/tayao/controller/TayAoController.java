package udpm.hn.server.core.admin.tayao.controller;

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
import udpm.hn.server.core.admin.tayao.dto.request.AddTayAoRequest;
import udpm.hn.server.core.admin.tayao.dto.request.SearchTayAoRequest;
import udpm.hn.server.core.admin.tayao.service.TayAoService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_TAY_AO)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TayAoController {

  TayAoService tayAoService;

  @GetMapping
  public ResponseEntity<?> getAllTayAo(SearchTayAoRequest request) {
    return Helper.createResponseEntity(tayAoService.getAllTayAo(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailTayAo(@PathVariable String id) {
    return Helper.createResponseEntity(tayAoService.getDetailTayAo(id));
  }

  @PostMapping
  public ResponseEntity<?> addTayAo(@RequestBody AddTayAoRequest request) {
    return Helper.createResponseEntity(tayAoService.addTayAo(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateTayAo(
      @PathVariable String id, @RequestBody AddTayAoRequest request) {
    return Helper.createResponseEntity(tayAoService.updateTayAo(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusTayAo(@PathVariable String id) {
    return Helper.createResponseEntity(tayAoService.changeStatusTayAo(id));
  }
}
