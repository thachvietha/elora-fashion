package udpm.hn.server.core.customer.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.customer.dto.request.CustomerCheckoutRequest;
import udpm.hn.server.core.customer.service.CustomerCheckoutService;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customer/checkout")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerCheckoutController {

    CustomerCheckoutService customerCheckoutService;

    @PostMapping
    public ResponseEntity<?> checkout(@RequestBody CustomerCheckoutRequest request, HttpServletRequest servletRequest) {
        return Helper.createResponseEntity(customerCheckoutService.checkout(request, servletRequest));
    }

    @GetMapping("/vouchers")
    public ResponseEntity<?> getActiveVouchers() {
        return Helper.createResponseEntity(customerCheckoutService.getActiveVouchers());
    }
}
