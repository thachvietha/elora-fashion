package udpm.hn.server.core.nhantin.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.entity.PhienChat;
import udpm.hn.server.repository.PhienChatRepository;

@RestController
public class DebugController {
  private final PhienChatRepository repo;

  public DebugController(PhienChatRepository repo) {
    this.repo = repo;
  }

  @GetMapping("/api/debug/phien-chat")
  public List<PhienChat> get() {
    return repo.findAll();
  }
}
