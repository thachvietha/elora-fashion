package udpm.hn.server.core.customer.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.GoiYRequest;
import udpm.hn.server.core.customer.dto.response.GoiYQuestionResponse;
import udpm.hn.server.core.customer.dto.response.GoiYResponse;
import udpm.hn.server.core.customer.dto.response.GoiYResponse.SanPhamGoiY;
import udpm.hn.server.core.customer.repository.GoiYRepository;
import udpm.hn.server.core.customer.service.GoiYService;
import udpm.hn.server.repository.ChatLieuRepository;
import udpm.hn.server.repository.CoAoRepository;
import udpm.hn.server.repository.HoaTietRepository;
import udpm.hn.server.repository.KichCoRepository;
import udpm.hn.server.repository.MauSacRepository;
import udpm.hn.server.repository.OngTayAoRepository;

@Service
@Slf4j
public class GoiYServiceImpl implements GoiYService {

  private final GoiYRepository goiYRepository;
  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;
  private final ChatLieuRepository chatLieuRepository;
  private final CoAoRepository coAoRepository;
  private final OngTayAoRepository ongTayAoRepository;
  private final HoaTietRepository hoaTietRepository;
  private final MauSacRepository mauSacRepository;
  private final KichCoRepository kichCoRepository;

  @Value("${gemini.api.key}")
  private String apiKey;

  @Value("${gemini.api.model:gemini-2.5-flash}")
  private String model;

  @Autowired
  public GoiYServiceImpl(
      GoiYRepository goiYRepository,
      RestTemplate restTemplate,
      ObjectMapper objectMapper,
      ChatLieuRepository chatLieuRepository,
      CoAoRepository coAoRepository,
      OngTayAoRepository ongTayAoRepository,
      HoaTietRepository hoaTietRepository,
      MauSacRepository mauSacRepository,
      KichCoRepository kichCoRepository) {
    this.goiYRepository = goiYRepository;
    this.restTemplate = restTemplate;
    this.objectMapper = objectMapper;
    this.chatLieuRepository = chatLieuRepository;
    this.coAoRepository = coAoRepository;
    this.ongTayAoRepository = ongTayAoRepository;
    this.hoaTietRepository = hoaTietRepository;
    this.mauSacRepository = mauSacRepository;
    this.kichCoRepository = kichCoRepository;
  }

  static final String GEMINI_API_URL =
      "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

  @Override
  public ResponseObject<?> goiY(GoiYRequest request) {
    if (request.getImageBase64() != null && !request.getImageBase64().isBlank()) {
      return goiYWithImage(request);
    }
    if (request.getAnswers() == null || request.getAnswers().isEmpty()) {
      return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Vui lòng trả lời các câu hỏi");
    }
    return processGoiY(() -> callGeminiForFilter(request.getAnswers()), () -> request.getAnswers());
  }

  @Override
  public ResponseObject<?> questions() {
    List<GoiYQuestionResponse> questions = new ArrayList<>();
    addAttributeQuestion(
        questions, "kichCo", "Bạn mặc size áo nào?", kichCoRepository.findAll());
    addAttributeQuestion(questions, "chatLieu", "Chất liệu vải bạn ưa thích?", chatLieuRepository.findAll());
    addAttributeQuestion(questions, "mauSac", "Bạn thích tông màu nào?", mauSacRepository.findAll());
    questions.add(
        buildQuestion(
            "nganSach",
            "Ngân sách bạn dự kiến?",
            List.of(
                "Dưới 200.000₫",
                "200.000₫ - 500.000₫",
                "500.000₫ - 1.000.000₫",
                "1.000.000₫ - 2.000.000₫",
                "Trên 2.000.000₫")));
    addAttributeQuestion(questions, "coAo", "Bạn thích kiểu cổ áo nào?", coAoRepository.findAll());
    addAttributeQuestion(
        questions, "ongTayAo", "Bạn muốn tay áo như thế nào?", ongTayAoRepository.findAll());
    addAttributeQuestion(questions, "hoaTiet", "Bạn thích hoạ tiết ra sao?", hoaTietRepository.findAll());
    return new ResponseObject<>(questions, HttpStatus.OK, "Lấy danh sách câu hỏi gợi ý thành công");
  }

  private void addAttributeQuestion(
      List<GoiYQuestionResponse> questions, String key, String text, List<?> entities) {
    List<String> options =
        entities.stream()
            .map(this::extractName)
            .filter(n -> n != null && !n.isEmpty())
            .collect(Collectors.toList());
    if (!options.isEmpty()) {
      questions.add(buildQuestion(key, text, options));
    }
  }

  private GoiYQuestionResponse buildQuestion(String key, String question, List<String> options) {
    GoiYQuestionResponse q = new GoiYQuestionResponse();
    q.setKey(key);
    q.setQuestion(question);
    q.setOptions(options);
    return q;
  }

  private ResponseObject<?> goiYWithImage(GoiYRequest request) {
    try {
      String filterJson = callGeminiForImageAnalysis(request.getImageBase64());
      if (filterJson == null || filterJson.isBlank()) {
        return new ResponseObject<>(
            null,
            HttpStatus.OK,
            "Rất tiếc, không thể phân tích ảnh của bạn ngay lúc này. Vui lòng thử lại sau.");
      }

      JsonNode result = objectMapper.readTree(filterJson);
      if (result.has("error")) {
        String errorCode = result.get("error").asText();
        String message =
            result.has("message") ? result.get("message").asText() : "Ảnh không hợp lệ";
        return new ResponseObject<>(null, HttpStatus.UNPROCESSABLE_ENTITY, message);
      }

      return buildProductResponse(result, null);

    } catch (Exception e) {
      log.error("Error in goiY with image", e);
      return new ResponseObject<>(
          null, HttpStatus.INTERNAL_SERVER_ERROR, "Đã có lỗi xảy ra, vui lòng thử lại sau");
    }
  }

  private ResponseObject<?> processGoiY(
      java.util.function.Supplier<String> filterSupplier,
      java.util.function.Supplier<Map<String, String>> answerSupplier) {
    try {
      String filterJson = filterSupplier.get();
      if (filterJson == null || filterJson.isBlank()) {
        return new ResponseObject<>(
            null,
            HttpStatus.OK,
            "Rất tiếc, không thể phân tích sở thích của bạn ngay lúc này. Vui lòng thử lại sau.");
      }

      JsonNode filter = objectMapper.readTree(filterJson);
      return buildProductResponse(filter, answerSupplier.get());

    } catch (Exception e) {
      log.error("Error in goiY service", e);
      return new ResponseObject<>(
          null, HttpStatus.INTERNAL_SERVER_ERROR, "Đã có lỗi xảy ra, vui lòng thử lại sau");
    }
  }

  private ResponseObject<?> buildProductResponse(JsonNode filter, Map<String, String> answers) {
    String chatLieuIds = toCsv(resolveIds(filter, "chatLieu", chatLieuRepository));
    String coAoIds = toCsv(resolveIds(filter, "coAo", coAoRepository));
    String ongTayAoIds = toCsv(resolveIds(filter, "ongTayAo", ongTayAoRepository));
    String hoaTietIds = toCsv(resolveIds(filter, "hoaTiet", hoaTietRepository));
    String mauSacIds = toCsv(resolveIds(filter, "mauSac", mauSacRepository));
    String kichCoIds = toCsv(resolveIds(filter, "kichCo", kichCoRepository));

    BigDecimal giaMin = resolveGia(filter, "giaMin");
    BigDecimal giaMax = resolveGia(filter, "giaMax");

    List<Object[]> rows =
        goiYRepository.findRecommendedProducts(
            chatLieuIds, coAoIds, ongTayAoIds, hoaTietIds, mauSacIds, kichCoIds, giaMin, giaMax);

    // Nới lỏng dần và ghi lại mức độ: khớp đủ → bỏ thuộc tính nhưng giữ ngân sách → bỏ tất cả.
    String mucDoKhop = "KHOP_DU";
    if (rows.isEmpty()) {
      mucDoKhop = "GAN_DUNG";
      rows =
          goiYRepository.findRecommendedProducts(
              null, null, null, null, null, null, giaMin, giaMax);
    }

    if (rows.isEmpty()) {
      mucDoKhop = "THAM_KHAO";
      rows =
          goiYRepository.findRecommendedProducts(
              null, null, null, null, null, null, null, null);
    }

    List<SanPhamGoiY> products = rows.stream().map(this::mapRow).collect(Collectors.toList());

    String explanation;
    if (answers != null) {
      explanation = callGeminiForExplanation(answers, products, mucDoKhop);
    } else {
      explanation = callGeminiForExplanation(products, mucDoKhop);
    }

    GoiYResponse response = new GoiYResponse();
    response.setExplanation(explanation);
    response.setProducts(products);
    response.setMucDoKhop(mucDoKhop);

    return new ResponseObject<>(response, HttpStatus.OK, "Gợi ý sản phẩm thành công");
  }

  private String callGeminiForFilter(Map<String, String> answers) {
    if (apiKey == null || apiKey.trim().isEmpty()) return null;

    StringBuilder attributeContext = new StringBuilder();
    appendEnumValues(attributeContext, "chatLieu", chatLieuRepository.findAll());
    appendEnumValues(attributeContext, "coAo", coAoRepository.findAll());
    appendEnumValues(attributeContext, "ongTayAo", ongTayAoRepository.findAll());
    appendEnumValues(attributeContext, "hoaTiet", hoaTietRepository.findAll());
    appendEnumValues(attributeContext, "mauSac", mauSacRepository.findAll());
    appendEnumValues(attributeContext, "kichCo", kichCoRepository.findAll());

    String prompt =
        String.format(
            """
        Bạn là chuyên gia tư vấn thời trang. Dựa vào câu trả lời của khách hàng về sở thích, \
        hãy phân tích và trả về JSON chứa các tiêu chí lọc sản phẩm phù hợp nhất.

        Câu trả lời:
        %s

        Các giá trị thuộc tính hợp lệ trong hệ thống (chỉ dùng đúng nguyên văn các giá trị này):
        %s

        Yêu cầu:
        - Trả về JSON, không thêm text nào khác
        - Với mỗi thuộc tính, trả về MẢNG các tên giá trị phù hợp (có thể rỗng nếu không xác định)
        - Trường giaMin, giaMax là số (VND), để null nếu không xác định
        - Chỉ dùng đúng tên giá trị có trong danh sách hợp lệ bên trên

        Ví dụ format:
        {"chatLieu":["Cotton"],"coAo":["Co be"],\
        "ongTayAo":["Tay dai"],"hoaTiet":[],"mauSac":["Trang","Xam"],"kichCo":["Size M"],\
        "giaMin":200000,"giaMax":1000000}
        """,
            formatAnswers(answers), attributeContext.toString());

    try {
      String url = String.format(GEMINI_API_URL, model, apiKey);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      Map<String, Object> requestBody = new HashMap<>();
      Map<String, Object> content = new HashMap<>();
      Map<String, Object> part = new HashMap<>();
      part.put("text", prompt);
      content.put("parts", Collections.singletonList(part));
      requestBody.put("contents", Collections.singletonList(content));

      HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestBody, headers);
      ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);

      if (response.getStatusCode() == HttpStatus.OK) {
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode textNode =
            root.path("candidates").get(0).path("content").path("parts").get(0).path("text");
        if (textNode != null && !textNode.isMissingNode()) {
          String raw = textNode.asText().trim();
          raw = raw.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
          return raw;
        }
      }
    } catch (Exception e) {
      log.error("Error calling Gemini for filter", e);
    }
    return null;
  }

  private String callGeminiForImageAnalysis(String base64) {
    if (apiKey == null || apiKey.trim().isEmpty()) return null;

    String mimeType = detectMimeType(base64);
    if (mimeType == null) return null;

    String data = base64.contains(",") ? base64.substring(base64.indexOf(",") + 1) : base64;

    StringBuilder attributeContext = new StringBuilder();
    appendEnumValues(attributeContext, "chatLieu", chatLieuRepository.findAll());
    appendEnumValues(attributeContext, "coAo", coAoRepository.findAll());
    appendEnumValues(attributeContext, "ongTayAo", ongTayAoRepository.findAll());
    appendEnumValues(attributeContext, "hoaTiet", hoaTietRepository.findAll());
    appendEnumValues(attributeContext, "mauSac", mauSacRepository.findAll());
    appendEnumValues(attributeContext, "kichCo", kichCoRepository.findAll());

    String prompt =
        String.format(
            """
        Bạn là chuyên gia thời trang AI. Phân tích ảnh người dùng upload và thực hiện:

        1. KIỂM TRA ẢNH:
           - Ảnh có chứa người thật (người sống) không? Nếu không, trả về:
             {"error":"NOT_A_PERSON","message":"Vui lòng upload ảnh chụp người thật"}
           - Có bao nhiêu người trong ảnh? Nếu nhiều hơn 1, trả về:
             {"error":"MULTIPLE_PEOPLE","message":"Vui lòng upload ảnh chỉ có 1 người"}
           - Ảnh có đủ rõ ràng không? Nếu quá mờ, tối hoặc không nhìn thấy khuôn mặt/người, trả về:
             {"error":"UNCLEAR","message":"Ảnh không đủ rõ, vui lòng chụp lại ảnh khác"}

        2. Nếu hợp lệ, phân tích người trong ảnh và đưa ra gợi ý thời trang. Trả về JSON chứa các tiêu chí lọc sản phẩm:
           - chatLieu: mảng chất liệu phù hợp
           - coAo: mảng kiểu cổ áo phù hợp
           - ongTayAo: mảng kiểu tay áo
           - hoaTiet: mảng hoạ tiết
           - mauSac: mảng màu sắc phù hợp (dựa vào màu da, tóc, v.v.)
           - kichCo: mảng kích cỡ phù hợp (dựa vào dáng người, nếu không rõ thì để rỗng)
           - giaMin: số (VND), giaMax: số (VND) — khoảng giá phù hợp, để null nếu không chắc chắn

        Chỉ dùng đúng nguyên văn các tên giá trị hợp lệ sau:
        %s

        Ví dụ format đúng:
        {"chatLieu":["Cotton"],"coAo":["Co be"],"ongTayAo":["Tay dai"],"hoaTiet":["Tron"],"mauSac":["Xam","Den"],"kichCo":["Size L"],"giaMin":200000,"giaMax":null}

        Trả về JSON, không thêm text giải thích nào khác.
        """,
            attributeContext.toString());

    return executeGeminiRequest(prompt, data, mimeType);
  }

  private String executeGeminiRequest(String prompt, String imageBase64Data, String mimeType) {
    try {
      String url = String.format(GEMINI_API_URL, model, apiKey);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      Map<String, Object> requestBody = new HashMap<>();
      Map<String, Object> content = new HashMap<>();
      Map<String, Object> textPart = new HashMap<>();
      textPart.put("text", prompt);
      Map<String, Object> imagePart = new HashMap<>();
      Map<String, Object> inlineData = new HashMap<>();
      inlineData.put("mimeType", mimeType);
      inlineData.put("data", imageBase64Data);
      imagePart.put("inlineData", inlineData);
      content.put("parts", List.of(textPart, imagePart));
      requestBody.put("contents", Collections.singletonList(content));

      HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestBody, headers);
      ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);

      if (response.getStatusCode() == HttpStatus.OK) {
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode textNode =
            root.path("candidates").get(0).path("content").path("parts").get(0).path("text");
        if (textNode != null && !textNode.isMissingNode()) {
          String raw = textNode.asText().trim();
          raw = raw.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
          return raw;
        }
      }
    } catch (Exception e) {
      log.error("Error calling Gemini API", e);
    }
    return null;
  }

  private String detectMimeType(String base64) {
    if (base64 == null || base64.isBlank()) return null;
    String header = base64.substring(0, Math.min(base64.length(), 30)).toLowerCase();
    if (header.contains("image/jpeg") || header.contains("/9j/")) return "image/jpeg";
    if (header.contains("image/png") || header.contains("png")) return "image/png";
    if (header.contains("image/webp") || header.contains("webp")) return "image/webp";
    return null;
  }

  private String callGeminiForExplanation(
      Map<String, String> answers, List<SanPhamGoiY> products, String mucDoKhop) {
    if (apiKey == null || apiKey.trim().isEmpty()) return loiGioiThieuMacDinh(mucDoKhop);
    return callExplanation(
        getProductListString(products),
        "Sở thích khách hàng: " + formatAnswers(answers),
        mucDoKhop);
  }

  private String callGeminiForExplanation(List<SanPhamGoiY> products, String mucDoKhop) {
    if (apiKey == null || apiKey.trim().isEmpty()) return loiGioiThieuMacDinh(mucDoKhop);
    return callExplanation(
        getProductListString(products),
        "Khách hàng đã gửi ảnh và nhờ tư vấn thời trang",
        mucDoKhop);
  }

  /** Câu giới thiệu dùng khi không gọi được AI — phải trung thực theo đúng mức khớp. */
  private static String loiGioiThieuMacDinh(String mucDoKhop) {
    return switch (mucDoKhop) {
      case "GAN_DUNG" ->
          "Chưa có sản phẩm nào khớp trọn bộ tiêu chí bạn chọn — dưới đây là những món gần với"
              + " sở thích của bạn nhất trong tầm ngân sách.";
      case "THAM_KHAO" ->
          "Rất tiếc, chưa có sản phẩm nào thật sự khớp các tiêu chí bạn chọn. Dưới đây là một vài"
              + " món nổi bật của cửa hàng để bạn tham khảo thêm.";
      default -> "Đây là những gợi ý phù hợp với lựa chọn của bạn!";
    };
  }

  private String callExplanation(String productList, String context, String mucDoKhop) {
    String relaxedNote =
        switch (mucDoKhop) {
          case "GAN_DUNG" ->
              "\n\nLưu ý: KHÔNG có sản phẩm nào khớp đủ mọi thuộc tính khách chọn; danh sách dưới"
                  + " đây vẫn đúng tầm ngân sách nhưng chỉ là những món gần nhất. Hãy nói rõ điều"
                  + " đó một cách khéo léo, đừng khẳng định sản phẩm đúng mọi tiêu chí.";
          case "THAM_KHAO" ->
              "\n\nLưu ý: KHÔNG có sản phẩm nào khớp tiêu chí của khách, kể cả tầm ngân sách."
                  + " Danh sách dưới đây chỉ là hàng nổi bật của cửa hàng để tham khảo. Hãy nói rõ"
                  + " điều đó một cách nhẹ nhàng, tuyệt đối không khẳng định sản phẩm hợp tiêu chí"
                  + " hay tầm giá khách đã chọn.";
          default -> "";
        };
    String prompt =
        String.format(
            """
        Bạn là chuyên gia tư vấn thời trang thân thiện. Hãy viết 2-3 câu giới thiệu \
        ngắn gọn giải thích tại sao những sản phẩm dưới đây phù hợp với nhu cầu của khách hàng.

        Bối cảnh: %s%s

        Danh sách sản phẩm gợi ý:
        %s

        Viết bằng tiếng Việt, tự nhiên, thân thiện, không quá 3 câu.""",
            context, relaxedNote, productList);

    try {
      String url = String.format(GEMINI_API_URL, model, apiKey);
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      Map<String, Object> requestBody = new HashMap<>();
      Map<String, Object> content = new HashMap<>();
      Map<String, Object> part = new HashMap<>();
      part.put("text", prompt);
      content.put("parts", Collections.singletonList(part));
      requestBody.put("contents", Collections.singletonList(content));

      HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestBody, headers);
      ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);

      if (response.getStatusCode() == HttpStatus.OK) {
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode textNode =
            root.path("candidates").get(0).path("content").path("parts").get(0).path("text");
        if (textNode != null && !textNode.isMissingNode()) {
          return textNode.asText().trim();
        }
      }
    } catch (Exception e) {
      log.error("Error calling Gemini for explanation", e);
    }
    return loiGioiThieuMacDinh(mucDoKhop);
  }

  private String getProductListString(List<SanPhamGoiY> products) {
    return products.stream()
        .map(
            p ->
                "- "
                    + p.getTenSanPham()
                    + " ("
                    + (p.getMinGiaBan() != null ? p.getMinGiaBan().toString() : "?")
                    + " - "
                    + (p.getMaxGiaBan() != null ? p.getMaxGiaBan().toString() : "?")
                    + " VND)")
        .collect(Collectors.joining("\n"));
  }

  private List<String> resolveIds(
      JsonNode filter,
      String field,
      org.springframework.data.jpa.repository.JpaRepository<?, String> repo) {
    JsonNode values = filter.get(field);
    if (values == null || !values.isArray() || values.isEmpty()) return null;
    List<?> all = repo.findAll();
    List<String> ids = new ArrayList<>();
    for (JsonNode v : values) {
      String name = boDau(v.asText());
      if (name.isEmpty()) continue;
      all.forEach(
          entity -> {
            String entityName = boDau(extractName(entity));
            if (!entityName.isEmpty()
                && (entityName.contains(name) || name.contains(entityName))) {
              ids.add(extractId(entity));
            }
          });
    }
    return ids.isEmpty() ? null : ids;
  }

  /**
   * Chuẩn hoá để so khớp tên thuộc tính: bỏ dấu, thường hoá, cắt khoảng trắng.
   *
   * <p>DB lưu tên có dấu ("Trắng", "Cổ tròn") còn AI lúc trả có dấu lúc không — so sánh
   * nguyên văn sẽ rơi rụng tiêu chí một cách lặng lẽ và kết quả lọc chập chờn giữa các lần.
   */
  private static String boDau(String s) {
    if (s == null) return "";
    return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .replace('đ', 'd')
        .replace('Đ', 'D')
        .trim()
        .toLowerCase();
  }

  private String extractName(Object entity) {
    try {
      var m = entity.getClass().getMethod("getTen" + entity.getClass().getSimpleName());
      return (String) m.invoke(entity);
    } catch (Exception e) {
      return "";
    }
  }

  private String extractId(Object entity) {
    try {
      var m = entity.getClass().getMethod("getId");
      return (String) m.invoke(entity);
    } catch (Exception e) {
      return "";
    }
  }

  private BigDecimal resolveGia(JsonNode filter, String field) {
    JsonNode val = filter.get(field);
    if (val == null || val.isNull()) return null;
    try {
      return BigDecimal.valueOf(val.asLong());
    } catch (Exception e) {
      return null;
    }
  }

  private SanPhamGoiY mapRow(Object[] row) {
    SanPhamGoiY sp = new SanPhamGoiY();
    sp.setId((String) row[0]);
    sp.setMaSanPham((String) row[1]);
    sp.setTenSanPham((String) row[2]);
    sp.setMinGiaBan(row[3] != null ? BigDecimal.valueOf(((Number) row[3]).doubleValue()) : null);
    sp.setMaxGiaBan(row[4] != null ? BigDecimal.valueOf(((Number) row[4]).doubleValue()) : null);
    sp.setHinhAnh((String) row[5]);
    sp.setDiemTrungBinh(row[6] != null ? ((Number) row[6]).doubleValue() : 0.0);
    sp.setSoLuongDanhGia(row[7] != null ? ((Number) row[7]).intValue() : 0);
    sp.setTenThuongHieu((String) row[8]);
    sp.setTenChatLieu((String) row[9]);
    return sp;
  }

  private void appendEnumValues(StringBuilder sb, String fieldName, List<?> values) {
    sb.append("- ").append(fieldName).append(": ");
    sb.append(
        values.stream()
            .map(this::extractName)
            .filter(n -> n != null && !n.isEmpty())
            .collect(Collectors.joining(", ")));
    sb.append("\n");
  }

  private String formatAnswers(Map<String, String> answers) {
    return answers.entrySet().stream()
        .map(e -> "- " + e.getKey() + ": " + e.getValue())
        .collect(Collectors.joining("\n"));
  }

  private static String toCsv(List<String> ids) {
    if (ids == null || ids.isEmpty()) return null;
    return String.join(",", ids);
  }
}
