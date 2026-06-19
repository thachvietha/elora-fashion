package udpm.hn.server.core.customer.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamBanHangOnlineRequest;
import udpm.hn.server.core.customer.repository.CustomerBanHangRepository;
import udpm.hn.server.core.customer.service.CustomerBanHangService;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class CustomerBanHangServiceImpl implements CustomerBanHangService {

    CustomerBanHangRepository customerBanHangRepository;

    @Override
    public ResponseObject<?> getAllSanPham(SearchSanPhamBanHangOnlineRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");
        return new ResponseObject<>(
                PageableObject.of(customerBanHangRepository.getAllSanPhamOnline(pageable, request)),
                HttpStatus.OK,
                "Lấy thành công danh sách  sanr pham thành công");
    }
}
