package udpm.hn.server.infrastructure.fee.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ghtk")
public class GhtkProperties {
    private String apiToken;
    private String partnerCode;
    private String baseUrl = "https://services.giaohangtietkiem.vn";
}