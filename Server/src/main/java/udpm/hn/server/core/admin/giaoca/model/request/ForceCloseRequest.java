package udpm.hn.server.core.admin.giaoca.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForceCloseRequest {
    
    @NotBlank(message = "giaoCaId không được để trống")
    private String giaoCaId;
    
    private String lyDo;
}
