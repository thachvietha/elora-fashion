package udpm.hn.server.core.customer.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.GoiYRequest;

public interface GoiYService {

  ResponseObject<?> goiY(GoiYRequest request);

  ResponseObject<?> questions();
}
