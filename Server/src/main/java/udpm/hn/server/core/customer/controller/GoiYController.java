package udpm.hn.server.core.customer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.customer.dto.request.GoiYRequest;
import udpm.hn.server.core.customer.service.GoiYService;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/public/goi-y")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GoiYController {

  GoiYService goiYService;

  @PostMapping
  public ResponseEntity<?> goiY(@RequestBody GoiYRequest request) {
    return Helper.createResponseEntity(goiYService.goiY(request));
  }

  @GetMapping("/questions")
  public ResponseEntity<?> questions() {
    return Helper.createResponseEntity(goiYService.questions());
  }
}
