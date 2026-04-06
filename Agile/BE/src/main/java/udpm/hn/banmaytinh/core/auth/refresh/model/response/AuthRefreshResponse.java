package udpm.hn.banmaytinh.core.auth.refresh.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.core.auth.login.model.response.AuthCurrentUserResponse;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRefreshResponse {

    private String accessToken;

    private String refreshToken;

    private LocalDateTime accessExpiredAt;

    private LocalDateTime refreshExpiredAt;

    private AuthCurrentUserResponse user;
}
