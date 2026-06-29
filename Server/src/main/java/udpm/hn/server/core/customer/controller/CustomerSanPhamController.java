package udpm.hn.server.core.customer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamFilterRequest;
import udpm.hn.server.core.customer.service.CustomerSanPhamService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_CUSTOMER_PREFIX + "/san-pham")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerSanPhamController {

    CustomerSanPhamService customerSanPhamService;

    @GetMapping
    public ResponseEntity<?> getAllSanPham(SearchSanPhamFilterRequest request) {
        return Helper.createResponseEntity(customerSanPhamService.getAllSanPham(request));
    }

    @GetMapping("/bo-loc")
    public ResponseEntity<?> getFilterOptions() {
        return Helper.createResponseEntity(customerSanPhamService.getFilterOptions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSanPhamDetail(@PathVariable String id) {
        return Helper.createResponseEntity(customerSanPhamService.getSanPhamDetail(id));
    }

    @GetMapping("/ban-chay")
    public ResponseEntity<?> getSanPhamBanChay(@RequestParam(defaultValue = "8") int limit) {
        return Helper.createResponseEntity(customerSanPhamService.getSanPhamBanChay(limit));
    }

    @GetMapping("/giam-gia")
    public ResponseEntity<?> getSanPhamDangGiamGia(@RequestParam(defaultValue = "20") int limit) {
        return Helper.createResponseEntity(customerSanPhamService.getSanPhamDangGiamGia(limit));
    }

    @GetMapping("/chi-tiet")
    public ResponseEntity<?> getSanPhamChiTietTheoGia(
            @RequestParam(required = false) BigDecimal minGia,
            @RequestParam(required = false) BigDecimal maxGia,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return Helper.createResponseEntity(customerSanPhamService.getSanPhamChiTietTheoGia(minGia, maxGia, limit));
    }

    @GetMapping("/dot-giam-gia")
    public ResponseEntity<?> getActiveDotGiamGia() {
        return Helper.createResponseEntity(customerSanPhamService.getActiveDotGiamGia());
    }
}
