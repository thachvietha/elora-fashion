package udpm.hn.server.core.auth.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ZaloService {

  // Token OA Zalo của bạn
  private static final String ACCESS_TOKEN = "YOUR_ZALO_ACCESS_TOKEN";

  public void sendOtp(String phone, String otp) {

    try {
      RestTemplate restTemplate = new RestTemplate();

      String url = "https://openapi.zalo.me/v3.0/oa/message/cs";

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.setBearerAuth(ACCESS_TOKEN);

      String json =
          """
                {
                  "recipient": {
                    "phone": "%s"
                  },
                  "message": {
                    "text": "Mã OTP của bạn là: %s"
                  }
                }
                """
              .formatted(phone, otp);

      HttpEntity<String> entity = new HttpEntity<>(json, headers);

      restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

    } catch (Exception e) {
      System.out.println("Không gửi được Zalo OTP: " + e.getMessage());
    }
  }
}
