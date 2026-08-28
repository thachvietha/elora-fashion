package udpm.hn.server.core.customer.controller;

import java.security.Principal;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.customer.dto.request.CustomerDiaChiRequest;
import udpm.hn.server.core.customer.service.CustomerDiaChiService;
import udpm.hn.server.infrastructure.security.user.UserPrincipal;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customer/dia-chi")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerDiaChiController {

  CustomerDiaChiService customerDiaChiService;

  private UserPrincipal getUserPrincipal(Principal principal) {
    return (UserPrincipal) ((Authentication) principal).getPrincipal();
  }

  @GetMapping
  public ResponseEntity<?> getAllDiaChi(Principal principal) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    UserPrincipal up = getUserPrincipal(principal);
    return Helper.createResponseEntity(customerDiaChiService.getAllDiaChi(up.getEmail()));
  }

  @PostMapping
  public ResponseEntity<?> createDiaChi(
      Principal principal, @RequestBody CustomerDiaChiRequest request) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    UserPrincipal up = getUserPrincipal(principal);
    return Helper.createResponseEntity(customerDiaChiService.createDiaChi(up.getEmail(), request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateDiaChi(
      Principal principal, @PathVariable String id, @RequestBody CustomerDiaChiRequest request) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    UserPrincipal up = getUserPrincipal(principal);
    return Helper.createResponseEntity(customerDiaChiService.updateDiaChi(up.getEmail(), id, request));
  }

  @PutMapping("/set-mac-dinh/{id}")
  public ResponseEntity<?> setDiaChiMacDinh(Principal principal, @PathVariable String id) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    UserPrincipal up = getUserPrincipal(principal);
    return Helper.createResponseEntity(customerDiaChiService.setDiaChiMacDinh(up.getEmail(), id));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteDiaChi(Principal principal, @PathVariable String id) {
    if (principal == null) {
      return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
          .body("Chưa đăng nhập");
    }
    UserPrincipal up = getUserPrincipal(principal);
    return Helper.createResponseEntity(customerDiaChiService.deleteDiaChi(up.getEmail(), id));
  }
}
