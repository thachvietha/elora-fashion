package udpm.hn.server.core.nhantin.socket;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.nhantin.request.SendMessageRequest;
import udpm.hn.server.core.nhantin.response.TinNhanResponse;
import udpm.hn.server.core.nhantin.service.NhanTinService;

@Controller
@RequiredArgsConstructor
public class NhanTinSocket {

  private final SimpMessagingTemplate messagingTemplate;
  private final NhanTinService nhanTinService;

  @MessageMapping("/chat.sendMessage")
  public void sendMessage(@Payload SendMessageRequest request) {
    try {
      ResponseObject<TinNhanResponse> responseObject = nhanTinService.sendMessage(request);
      if (!responseObject.isSuccess()) {
        String user = request.getNguoiGuiId();
        if (user != null) {
          messagingTemplate.convertAndSendToUser(
              user, "/queue/errors", responseObject.getMessage());
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @MessageMapping("/admin.activeInvoice")
  public void broadcastActiveInvoice(@Payload java.util.Map<String, String> payload) {
    messagingTemplate.convertAndSend("/topic/active-invoice", payload.get("invoiceId"));
  }

  @MessageMapping("/app.requestActiveInvoice")
  public void requestActiveInvoice() {
    messagingTemplate.convertAndSend("/topic/request-active-invoice", "request");
  }
}
