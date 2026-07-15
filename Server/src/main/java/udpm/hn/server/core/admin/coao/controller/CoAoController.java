package udpm.hn.server.core.admin.coao.controller;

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
import udpm.hn.server.core.admin.coao.dto.request.AddCoAoRequest;
import udpm.hn.server.core.admin.coao.dto.request.SearchCoAoRequest;
import udpm.hn.server.core.admin.coao.service.CoAoService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_CO_AO)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CoAoController {

  CoAoService coAoService;

  @GetMapping
  public ResponseEntity<?> getAllCoAo(SearchCoAoRequest request) {
    return Helper.createResponseEntity(coAoService.getAllCoAo(request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getDetailCoAo(@PathVariable String id) {
    return Helper.createResponseEntity(coAoService.getDetailCoAo(id));
  }

  @PostMapping
  public ResponseEntity<?> addCoAo(@RequestBody AddCoAoRequest request) {
    return Helper.createResponseEntity(coAoService.addCoAo(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateCoAo(
      @PathVariable String id, @RequestBody AddCoAoRequest request) {
    return Helper.createResponseEntity(coAoService.updateCoAo(id, request));
  }

  @PatchMapping("/{id}/trang-thai")
  public ResponseEntity<?> changeStatusCoAo(@PathVariable String id) {
    return Helper.createResponseEntity(coAoService.changeStatusCoAo(id));
  }
}
