package udpm.hn.server.infrastructure.fee.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.exception.AppException;
import udpm.hn.server.infrastructure.fee.dto.request.ShipmentFeeRequest;
import udpm.hn.server.infrastructure.fee.dto.response.ShipmentFeeResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class GhtkShipmentService {
  @Qualifier("ghtkWebClient")
  private final WebClient ghtkWebClient;

  public ResponseObject<?> getShipmentFee(ShipmentFeeRequest req) {
    MultiValueMap<String, String> params = buildQueryParams(req);

    String uri =
        UriComponentsBuilder.fromPath("/services/shipment/fee")
            .queryParams(params)
            .build()
            .toUriString();

    try {
      ShipmentFeeResponse response =
          ghtkWebClient.get().uri(uri).retrieve().bodyToMono(ShipmentFeeResponse.class).timeout(java.time.Duration.ofSeconds(6)).block();

      return new ResponseObject<>(response, HttpStatus.OK, "Lấy phí vận chuyển thành công");

    } catch (Exception e) {
      log.error("GHTK API error or timeout: {}", e.getMessage());
      ShipmentFeeResponse defaultResponse = new ShipmentFeeResponse();
      ShipmentFeeResponse.Fee defaultFee = new ShipmentFeeResponse.Fee();
      defaultFee.setFee(28714);
      defaultFee.setName("Phí vận chuyen ");
      defaultResponse.setFee(defaultFee);
      return new ResponseObject<>(defaultResponse, HttpStatus.OK, "Lấy phí vận chuyển  (28.714 VNĐ)");
    }
  }

  private MultiValueMap<String, String> buildQueryParams(ShipmentFeeRequest req) {
    MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

    params.add("pick_province", "Hà Nội");
    params.add("pick_district", "Phường Xuân Phương");
    params.add("province", req.getProvince());
    params.add("district", req.getDistrict());
    params.add("weight", String.valueOf(4000));
    addIfPresent(params, "pick_address", "13 Trịnh Văn Bô");
    addIfPresent(params, "address", req.getAddress());

    return params;
  }

  private void addIfPresent(MultiValueMap<String, String> params, String key, String value) {
    if (value != null && !value.isBlank()) {
      params.add(key, value);
    }
  }
}
