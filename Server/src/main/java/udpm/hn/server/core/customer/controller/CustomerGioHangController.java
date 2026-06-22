package udpm.hn.server.core.customer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.customer.dto.request.GioHangValidateRequest;
import udpm.hn.server.core.customer.service.CustomerGioHangService;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customer/gio-hang")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerGioHangController {

    CustomerGioHangService customerGioHangService;

    @PostMapping("/validate")
    public ResponseEntity<?> validateCart(@RequestBody GioHangValidateRequest request) {
        return Helper.createResponseEntity(customerGioHangService.validateCart(request));
    }

    @GetMapping("/stock/{variantId}")
    public ResponseEntity<?> getVariantStock(@PathVariable String variantId) {
        return Helper.createResponseEntity(customerGioHangService.getVariantStock(variantId));
    }
}
