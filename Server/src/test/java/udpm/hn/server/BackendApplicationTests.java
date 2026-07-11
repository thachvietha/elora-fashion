package udpm.hn.server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
      "spring.security.oauth2.client.registration.google.client-id=test-client-id",
      "spring.security.oauth2.client.registration.google.client-secret=test-client-secret"
    })
class BackendApplicationTests {

  @Test
  void contextLoads() {}
}
