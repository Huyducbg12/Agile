package udpm.hn.banmaytinh.core.auth.login.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthLoginResponse {

    private String accessToken;

    private String refreshToken;

    private LocalDateTime accessExpiredAt;

    private LocalDateTime refreshExpiredAt;

    private AuthCurrentUserResponse user;
}
