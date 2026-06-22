package udpm.hn.server.core.customer.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.GioHangValidateRequest;
import udpm.hn.server.core.customer.dto.response.GioHangValidateResponse;

public interface CustomerGioHangService {
    ResponseObject<GioHangValidateResponse> validateCart(GioHangValidateRequest request);
    ResponseObject<?> getVariantStock(String variantId);
}
