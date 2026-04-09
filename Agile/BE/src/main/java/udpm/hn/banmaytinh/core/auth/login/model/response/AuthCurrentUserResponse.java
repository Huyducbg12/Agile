package udpm.hn.banmaytinh.core.auth.login.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthCurrentUserResponse {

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

    public static AuthCurrentUserResponse of(AuthUserPrincipal principal) {
        return AuthCurrentUserResponse.builder()
                .sessionId(principal.getSessionId())
                .accountId(principal.getAccountId())
                .username(principal.getUsername())
                .roleCode(principal.getRoleCode())
                .roleName(principal.getRoleName())
                .actorType(principal.getActorType())
                .profileId(principal.getProfileId())
                .displayName(principal.getDisplayName())
                .email(principal.getEmail())
                .avatar(principal.getAvatar())
                .build();
    }
}
