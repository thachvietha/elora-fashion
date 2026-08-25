package udpm.hn.server.core.auth.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class UpdateNhanVienProfileRequestValidationTest {

  private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void rejectsPhoneNumberContainingSpaces() {
    UpdateNhanVienProfileRequest request = validRequest();
    request.setSoDienThoai("097 1292 389");

    assertThat(validator.validate(request))
        .anySatisfy(
            violation -> {
              assertThat(violation.getPropertyPath().toString()).isEqualTo("soDienThoai");
              assertThat(violation.getMessage()).isEqualTo("Số điện thoại không hợp lệ");
            });
  }

  @Test
  void acceptsValidVietnameseMobilePhoneNumber() {
    UpdateNhanVienProfileRequest request = validRequest();
    request.setSoDienThoai("0971292389");

    assertThat(validator.validate(request)).isEmpty();
  }

  private UpdateNhanVienProfileRequest validRequest() {
    UpdateNhanVienProfileRequest request = new UpdateNhanVienProfileRequest();
    request.setHoVaTen("Nguyen Van A");
    return request;
  }
}
