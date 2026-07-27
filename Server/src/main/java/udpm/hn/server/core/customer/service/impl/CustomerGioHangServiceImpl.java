package udpm.hn.server.core.customer.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.GioHangValidateRequest;
import udpm.hn.server.core.customer.dto.response.GioHangValidateResponse;
import udpm.hn.server.core.customer.repository.CustomerGioHangRepository;
import udpm.hn.server.core.customer.service.CustomerGioHangService;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerGioHangServiceImpl implements CustomerGioHangService {

  CustomerGioHangRepository customerGioHangRepository;

  @Override
  public ResponseObject<GioHangValidateResponse> validateCart(GioHangValidateRequest request) {
    if (request.getItems() == null || request.getItems().isEmpty()) {
      return new ResponseObject<>(
          GioHangValidateResponse.builder()
              .valid(true)
              .items(List.of())
              .message("Giỏ hàng trống")
              .build(),
          HttpStatus.OK,
          "Giỏ hàng trống");
    }

    List<GioHangValidateResponse.GioHangItemValidated> validatedItems = new ArrayList<>();
    boolean allValid = true;

    for (GioHangValidateRequest.GioHangItem item : request.getItems()) {
      var stockOpt = customerGioHangRepository.getStockAndPriceByVariantId(item.getVariantId());

      if (stockOpt.isEmpty()) {
        validatedItems.add(
            GioHangValidateResponse.GioHangItemValidated.builder()
                .variantId(item.getVariantId())
                .valid(false)
                .message("Sản phẩm không còn tồn tại")
                .soLuongConLai(0L)
                .build());
        allValid = false;
        continue;
      }

      var stock = stockOpt.get();

      // Kiểm tra trạng thái sản phẩm
      if (stock.getVariantTrangThai() != null && stock.getVariantTrangThai() == 1) {
        validatedItems.add(
            GioHangValidateResponse.GioHangItemValidated.builder()
                .variantId(item.getVariantId())
                .valid(false)
                .message("Biến thể đã ngừng kinh doanh")
                .soLuongConLai(0L)
                .build());
        allValid = false;
        continue;
      }
      if (stock.getProductTrangThai() != null && stock.getProductTrangThai() == 1) {
        validatedItems.add(
            GioHangValidateResponse.GioHangItemValidated.builder()
                .variantId(item.getVariantId())
                .valid(false)
                .message("Sản phẩm đã ngừng kinh doanh")
                .soLuongConLai(0L)
                .build());
        allValid = false;
        continue;
      }

      long soLuong = stock.getSoLuong() != null ? stock.getSoLuong() : 0;
      boolean itemValid = soLuong >= item.getQuantity();

      if (!itemValid) allValid = false;

      validatedItems.add(
          GioHangValidateResponse.GioHangItemValidated.builder()
              .variantId(item.getVariantId())
              .valid(itemValid)
              .message(itemValid ? "OK" : "Chỉ còn " + soLuong + " sản phẩm trong kho")
              .soLuongConLai(soLuong)
              .giaBan(stock.getGiaBan())
              .giaBanSauGiam(stock.getGiaBanSauGiam())
              .build());
    }

    GioHangValidateResponse response =
        GioHangValidateResponse.builder()
            .valid(allValid)
            .message(allValid ? "Giỏ hàng hợp lệ" : "Một số sản phẩm không còn đủ số lượng")
            .items(validatedItems)
            .build();

    return new ResponseObject<>(response, HttpStatus.OK, response.getMessage());
  }

  @Override
  public ResponseObject<?> getVariantStock(String variantId) {
    var stockOpt = customerGioHangRepository.getStockAndPriceByVariantId(variantId);

    if (stockOpt.isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
    }

    var stock = stockOpt.get();
    Map<String, Object> result = new HashMap<>();
    result.put("variantId", variantId);
    result.put("soLuong", stock.getSoLuong());
    result.put("giaBan", stock.getGiaBan());
    result.put("giaBanSauGiam", stock.getGiaBanSauGiam());

    return new ResponseObject<>(result, HttpStatus.OK, "Lấy thông tin tồn kho thành công");
  }
}
