package udpm.hn.server.infrastructure.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class CloudinaryUploadImages {

  @Autowired private Cloudinary cloudinary;

  public String uploadImage(MultipartFile file) {
    try {
      Map uploadResult =
          cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", "chat_images"));
      return (String) uploadResult.get("url");
    } catch (Exception e) {
      e.printStackTrace();
      return "Upload failed";
    }
  }

  @Async
  // ===== Upload từ byte[] (dùng cho import Excel) =====
  public String uploadImage(byte[] imageBytes) {
    try {
      Map uploadResult =
          cloudinary.uploader().upload(imageBytes, ObjectUtils.asMap("folder", "nhan_vien"));
      return uploadResult.get("secure_url").toString();
    } catch (Exception e) {
      throw new RuntimeException("Upload ảnh thất bại", e);
    }
  }

  public String deleteImage(String publicId) {
    try {
      Map deleteResult = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
      if (deleteResult.containsKey("result") && deleteResult.get("result").equals("ok")) {
        return "Image deleted successfully";
      } else {
        return "Image deletion failed";
      }
    } catch (Exception e) {
      e.printStackTrace();
      return "Image deletion failed";
    }
  }
}
