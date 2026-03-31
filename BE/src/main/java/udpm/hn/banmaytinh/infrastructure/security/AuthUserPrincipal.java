package udpm.hn.banmaytinh.infrastructure.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserPrincipal {

    private String sessionId;

    private String accountId;

    private String username;

    private String roleCode;

    private String roleName;

    private String actorType;

    private String profileId;

    private String displayName;

    private String email;

    private String avatar;
}
