package udpm.hn.server.infrastructure.address.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.infrastructure.address.service.AddressService;
import udpm.hn.server.infrastructure.constant.MappingConstants;

@RestController
@RequestMapping(MappingConstants.API_ADDRESS_PREFIX)
@RequiredArgsConstructor
public class AddressController {

  private final AddressService addressService;

  // 🔥 Lấy danh sách tỉnh
  @GetMapping("/provinces")
  public ResponseEntity<?> getProvinces() {
    return ResponseEntity.ok(addressService.getProvinces());
  }

  // 🔥 Lấy danh sách phường theo province_code
  @GetMapping("/wards")
  public ResponseEntity<?> getWards(@RequestParam("province_code") String provinceCode) {

    return ResponseEntity.ok(addressService.getWards(provinceCode));
  }
}
