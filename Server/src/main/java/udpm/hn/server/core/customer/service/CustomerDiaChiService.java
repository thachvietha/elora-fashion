package udpm.hn.server.core.customer.service;

import java.util.List;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerDiaChiRequest;
import udpm.hn.server.entity.DiaChi;

public interface CustomerDiaChiService {
  ResponseObject<List<DiaChi>> getAllDiaChi(String customerId);

  ResponseObject<DiaChi> createDiaChi(String customerId, CustomerDiaChiRequest request);

  ResponseObject<DiaChi> updateDiaChi(
      String customerId, String diaChiId, CustomerDiaChiRequest request);

  ResponseObject<Void> setDiaChiMacDinh(String customerId, String diaChiId);

  ResponseObject<Void> deleteDiaChi(String customerId, String diaChiId);
}
