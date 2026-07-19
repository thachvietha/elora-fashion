package udpm.hn.server.infrastructure.sepay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SePayWebhookResponse {
    private boolean success;
    private String message;
}
