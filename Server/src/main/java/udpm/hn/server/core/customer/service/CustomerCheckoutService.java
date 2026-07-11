package udpm.hn.server.core.customer.service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerCheckoutRequest;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutResponse;
import udpm.hn.server.entity.PhieuGiamGia;

public interface CustomerCheckoutService {
  ResponseObject<CustomerCheckoutResponse> checkout(
      CustomerCheckoutRequest request, HttpServletRequest servletRequest);

  ResponseObject<List<PhieuGiamGia>> getActiveVouchers();
}
