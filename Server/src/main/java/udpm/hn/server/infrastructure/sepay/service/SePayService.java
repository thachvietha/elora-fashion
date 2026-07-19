package udpm.hn.server.infrastructure.sepay.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import udpm.hn.server.infrastructure.sepay.dto.SePayWebhookRequest;
import udpm.hn.server.infrastructure.sepay.dto.SePayWebhookResponse;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class SePayService {

    private final SimpMessagingTemplate messagingTemplate;

    public SePayWebhookResponse handleWebhook(SePayWebhookRequest request) {
        log.info("Received SePay webhook: {}", request);
        
        // Extract HoaDon code from content (e.g. HD12345)
        String maHoaDon = extractMaHoaDon(request.getContent());
        if (maHoaDon != null) {
            // Broadcast the paid orderCode to frontend
            messagingTemplate.convertAndSend("/topic/sepay-sync", maHoaDon);
            return new SePayWebhookResponse(true, "Thành công");
        }

        return new SePayWebhookResponse(false, "Không tìm thấy mã hóa đơn");
    }

    private String extractMaHoaDon(String content) {
        if (content == null) return null;
        // Matches HD- followed by alphanumeric characters and hyphens (e.g. HD-ZJH-EEKVAC)
        Pattern pattern = Pattern.compile("HD-[a-zA-Z0-9\\-]+", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group().toUpperCase();
        }
        return null;
    }
}
