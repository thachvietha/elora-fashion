package udpm.hn.server.core.customer.dto.response;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerFilterOptionsResponse {
  private List<AttributeOption> thuongHieu;
  private List<AttributeOption> kichCo;
  private List<AttributeOption> mauSac;
  private List<AttributeOption> chatLieu;
  private List<AttributeOption> coAo;
  private List<AttributeOption> tayAo;
  private List<AttributeOption> kieuDang;

  @Getter
  @Setter
  public static class AttributeOption {
    private String id;
    private String ma;
    private String ten;
    private String extra;

    public AttributeOption(String id, String ma, String ten) {
      this.id = id;
      this.ma = ma;
      this.ten = ten;
    }

    public AttributeOption(String id, String ma, String ten, String extra) {
      this.id = id;
      this.ma = ma;
      this.ten = ten;
      this.extra = extra;
    }
  }
}
