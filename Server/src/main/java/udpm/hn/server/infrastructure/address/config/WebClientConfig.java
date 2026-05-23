package udpm.hn.server.infrastructure.address.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

  //    @Bean
  //    public WebClient webClient() {
  //        return WebClient.builder()
  //                .baseUrl("https://34tinhthanh.com/api")
  //                .build();
  //    }
  @Bean
  public WebClient webClient() {
    return WebClient.builder().baseUrl("https://provinces.open-api.vn/api/v2").build();
  }
}
