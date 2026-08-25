package udpm.hn.server.core.customer.service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerCheckoutRequest;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutPreviewResponse;
import udpm.hn.server.core.customer.dto.response.CustomerCheckoutResponse;
import udpm.hn.server.entity.PhieuGiamGia;

public interface CustomerCheckoutService {
  ResponseObject<CustomerCheckoutResponse> checkout(
      CustomerCheckoutRequest request, HttpServletRequest servletRequest);

  /** Tính lại đơn hàng theo dữ liệu mới nhất mà không tạo hoá đơn, để đối chiếu trước khi đặt. */
  ResponseObject<CustomerCheckoutPreviewResponse> previewCheckout(CustomerCheckoutRequest request);

  ResponseObject<List<PhieuGiamGia>> getActiveVouchers();
}
