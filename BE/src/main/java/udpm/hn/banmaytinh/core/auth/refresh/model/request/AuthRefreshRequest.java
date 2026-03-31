package udpm.hn.banmaytinh.core.auth.refresh.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthRefreshRequest {

    @NotBlank(message = "Refresh token khong duoc de trong")
    private String refreshToken;
}
