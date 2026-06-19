package udpm.hn.server.core.customer.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamBanHangOnlineRequest;
import udpm.hn.server.core.customer.service.CustomerBanHangService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_CUSTOMER_TRANG_CHU)
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class CustomerBanHangController {
    CustomerBanHangService customerBanHangService;

    @GetMapping
    public ResponseEntity<?>getAllSanPhamOnline(SearchSanPhamBanHangOnlineRequest request){
        return Helper.createResponseEntity(customerBanHangService.getAllSanPham(request));
    }
}
