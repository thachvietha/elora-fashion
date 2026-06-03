package udpm.hn.server.infrastructure.fee.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration("ghtkWebClientConfig")  // 👈 thêm tên bean riêng
public class WebClientConfig {

    @Bean("ghtkWebClient")  // 👈 thêm tên bean riêng
    public WebClient ghtkWebClient(GhtkProperties props) {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .defaultHeader("Token", props.getApiToken());

        if (props.getPartnerCode() != null && !props.getPartnerCode().isBlank()) {
            builder.defaultHeader("X-Client-Source", props.getPartnerCode());
        }

        return builder.build();
    }
}