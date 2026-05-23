package udpm.hn.server.infrastructure.cloudinary.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceOk {

  private final Cloudinary cloudinary;

  public String uploadImage(MultipartFile file) {
    try {
      Map uploadResult =
          cloudinary
              .uploader()
              .upload(
                  file.getBytes(), // ✅ dùng byte[]
                  ObjectUtils.emptyMap());

      return uploadResult.get("secure_url").toString();

    } catch (Exception e) {
      throw new RuntimeException("Upload ảnh thất bại", e);
    }
  }
}
