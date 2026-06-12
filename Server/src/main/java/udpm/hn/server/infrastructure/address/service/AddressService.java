package udpm.hn.server.infrastructure.address.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import udpm.hn.server.infrastructure.address.dto.response.ProvinceResponse;
import udpm.hn.server.infrastructure.address.dto.response.ProvinceWithWardsResponse;
import udpm.hn.server.infrastructure.address.dto.response.WardResponse;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {
  private final WebClient webClient;

  // GET /api/v2/  → danh sách tỉnh
  public List<ProvinceResponse> getProvinces() {
    return webClient
        .get()
        .uri("/") // ✅ thay /provinces → /
        .retrieve()
        .onStatus(
            HttpStatusCode::isError,
            response -> Mono.error(new RuntimeException("Không gọi được API tỉnh")))
        .bodyToFlux(ProvinceResponse.class)
        .collectList()
        .block();
  }

  // GET /api/v2/p/{provinceCode}?depth=2 → tỉnh kèm danh sách ward
  public List<WardResponse> getWards(String provinceCode) {
    if (provinceCode == null || provinceCode.isBlank()) {
      throw new IllegalArgumentException("Province code không được để trống");
    }

    // API v2 trả về object { code, name, wards: [...] }
    // cần extract mảng wards ra
    return webClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder
                    .path("/p/{code}") // ✅ thay /wards?province_code= → /p/{code}?depth=2
                    .queryParam("depth", 2)
                    .build(provinceCode))
        .retrieve()
        .onStatus(
            HttpStatusCode::is4xxClientError,
            response ->
                Mono.error(new RuntimeException("Sai province_code hoặc request không hợp lệ")))
        .onStatus(
            HttpStatusCode::is5xxServerError,
            response -> Mono.error(new RuntimeException("API tỉnh thành đang lỗi phía server")))
        .bodyToMono(ProvinceWithWardsResponse.class) // ✅ deserialize cả object
        .map(ProvinceWithWardsResponse::getWards) // ✅ lấy mảng wards
        .timeout(Duration.ofSeconds(5))
        .onErrorResume(
            ex -> {
              throw new RuntimeException("Không thể tải danh sách phường", ex);
            })
        .block();
  }
}
