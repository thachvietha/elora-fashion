package udpm.hn.server.infrastructure.cloudinary.controller;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.infrastructure.cloudinary.service.CloudinaryServiceOk;
import udpm.hn.server.infrastructure.constant.MappingConstants;

@RestController
@RequestMapping(MappingConstants.API_CLOUD_PREFIX)
@RequiredArgsConstructor
public class UploadController {

  private final CloudinaryServiceOk cloudinaryServiceOk;

  @PostMapping("/upload")
  public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {

    if (file.isEmpty()) {
      return ResponseEntity.badRequest().body("File không được để trống");
    }

    String imageUrl = cloudinaryServiceOk.uploadImage(file);

    return ResponseEntity.ok(Map.of("url", imageUrl));
  }
}
