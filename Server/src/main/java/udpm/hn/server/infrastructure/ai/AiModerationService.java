package udpm.hn.server.infrastructure.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * AI Moderation Service - Powered by Google Gemini (FREE!)
 *
 * <p>Thay thế Claude bằng Gemini để tiết kiệm chi phí API Key đã có sẵn từ ai-service
 */
@Service
@Slf4j
public class AiModerationService {

  @Value("${gemini.api.key}")
  private String apiKey;

  @Value("${gemini.api.model:gemini-2.5-flash}")
  private String model;

  @Value("${ai.moderation.enabled:true}")
  private boolean enabled;

  @Value("${ai.moderation.timeout:5000}")
  private int timeout;

  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;

  private static final String GEMINI_API_URL =
      "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

  private static final String MODERATION_PROMPT =
      """
        Bạn là hệ thống kiểm duyệt nội dung đánh giá sản phẩm thời trang.

        Phân loại đánh giá sau thành 1 trong 3 loại:
        - OK: Nội dung tích cực hoặc trung lập, đánh giá hợp lệ về sản phẩm
        - BAD: Nội dung tiêu cực thô tục, xúc phạm, từ ngữ không phù hợp, chửi bậy
        - SPAM: Quảng cáo, link bên ngoài, spam, nội dung không liên quan đến sản phẩm

        Trả về JSON với format:
        {
          "classification": "OK" hoặc "BAD" hoặc "SPAM",
          "reason": "Lý do ngắn gọn bằng tiếng Việt"
        }

        Đánh giá cần phân loại:
        "%s"

        Chỉ trả về JSON, không giải thích thêm.
        """;

  public AiModerationService(RestTemplate restTemplate, ObjectMapper objectMapper) {
    this.restTemplate = restTemplate;
    this.objectMapper = objectMapper;
  }

  /** Kiểm duyệt nội dung đánh giá bằng Gemini AI */
  public ModerationResult moderate(String content) {
    if (!enabled) {
      log.info("AI moderation disabled, returning default OK");
      return new ModerationResult("OK", "AI moderation disabled");
    }

    if (apiKey == null || apiKey.trim().isEmpty()) {
      log.warn("Gemini API key not configured, returning CHO_DUYET");
      return null; // Will trigger CHO_DUYET status
    }

    try {
      log.info("Calling Gemini moderation API...");

      // Build request
      String url = String.format(GEMINI_API_URL, model, apiKey);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      Map<String, Object> requestBody = buildRequestBody(content);
      HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

      // Call API with timeout
      ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

      if (response.getStatusCode() == HttpStatus.OK) {
        return parseResponse(response.getBody());
      } else {
        log.error(
            "Gemini API error: status={}, body={}", response.getStatusCode(), response.getBody());
        return null; // Fallback to CHO_DUYET
      }

    } catch (Exception e) {
      log.error("Error calling Gemini moderation API: {}", e.getMessage(), e);
      return null; // Fallback to CHO_DUYET
    }
  }

  /** Build Gemini API request body */
  private Map<String, Object> buildRequestBody(String content) {
    // Escape content
    String escapedContent = content.replace("\"", "\\\"").replace("\n", " ");
    String prompt = String.format(MODERATION_PROMPT, escapedContent);

    // Build parts
    Map<String, Object> part = Map.of("text", prompt);
    Map<String, Object> contentItem = Map.of("role", "user", "parts", List.of(part));

    return Map.of("contents", List.of(contentItem));
  }

  /** Parse Gemini API response */
  private ModerationResult parseResponse(String responseBody) {
    try {
      JsonNode root = objectMapper.readTree(responseBody);
      JsonNode candidates = root.path("candidates");

      if (candidates.isArray() && candidates.size() > 0) {
        JsonNode firstCandidate = candidates.get(0);
        JsonNode content = firstCandidate.path("content");
        JsonNode parts = content.path("parts");

        if (parts.isArray() && parts.size() > 0) {
          String text = parts.get(0).path("text").asText();

          // Parse JSON from response
          return parseJsonResponse(text);
        }
      }

      log.warn("Unexpected Gemini response format: {}", responseBody);
      return null;

    } catch (Exception e) {
      log.error("Error parsing Gemini response: {}", e.getMessage(), e);
      return null;
    }
  }

  /** Parse JSON classification from Gemini text response */
  private ModerationResult parseJsonResponse(String text) {
    try {
      // Clean up markdown code blocks if present
      String cleanText = text.trim();
      if (cleanText.startsWith("```json")) {
        cleanText = cleanText.substring(7);
      }
      if (cleanText.startsWith("```")) {
        cleanText = cleanText.substring(3);
      }
      if (cleanText.endsWith("```")) {
        cleanText = cleanText.substring(0, cleanText.length() - 3);
      }
      cleanText = cleanText.trim();

      // Parse JSON
      JsonNode json = objectMapper.readTree(cleanText);
      String classification = json.path("classification").asText();
      String reason = json.path("reason").asText();

      if (classification.isEmpty()) {
        log.warn("No classification in response: {}", cleanText);
        return null;
      }

      log.info("Gemini result: classification={}, reason={}", classification, reason);
      return new ModerationResult(classification, reason);

    } catch (Exception e) {
      log.error("Error parsing JSON from Gemini text: {}", text, e);
      return null;
    }
  }
}
