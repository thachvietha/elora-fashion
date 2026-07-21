package udpm.hn.server.infrastructure.sepay.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.infrastructure.sepay.dto.SePayWebhookRequest;
import udpm.hn.server.infrastructure.sepay.service.SePayService;

@RestController
@RequestMapping("/api/public/sepay")
@RequiredArgsConstructor
public class SePayWebhookController {
    
    private final SePayService sePayService;

    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(@RequestBody SePayWebhookRequest request) {
        sePayService.handleWebhook(request);
        return ResponseEntity.ok(java.util.Map.of("success", true));
    }
}
