package udpm.hn.banmaytinh.core.auth.refresh.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.auth.login.model.response.AuthCurrentUserResponse;
import udpm.hn.banmaytinh.core.auth.refresh.model.request.AuthRefreshRequest;
import udpm.hn.banmaytinh.core.auth.refresh.model.response.AuthRefreshResponse;
import udpm.hn.banmaytinh.core.auth.refresh.service.AuthRefreshService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.AuthSession;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserResolver;
import udpm.hn.banmaytinh.repository.AuthSessionRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthRefreshServiceImpl implements AuthRefreshService {

    @Value("${auth.access-token-expiration-minutes:480}")
    private long accessTokenExpirationMinutes;

    @Value("${auth.refresh-token-expiration-days:30}")
    private long refreshTokenExpirationDays;

    private final AuthSessionRepository authSessionRepository;
    private final AuthUserResolver authUserResolver;

    @Override
    @Transactional
    public ResponseObject<?> refresh(AuthRefreshRequest request, HttpServletRequest servletRequest) {
        AuthSession authSession = authSessionRepository.findByRefreshTokenAndStatus(request.getRefreshToken(), EntityStatus.ACTIVE).orElse(null);
        if (authSession == null || authSession.getRevokedAt() != null) {
            return ResponseObject.errorForward("Refresh token khong hop le", HttpStatus.UNAUTHORIZED);
        }

        if (authSession.getRefreshExpiredAt() == null || authSession.getRefreshExpiredAt().isBefore(LocalDateTime.now())) {
            authSession.setStatus(EntityStatus.INACTIVE);
            authSession.setRevokedAt(LocalDateTime.now());
            authSessionRepository.save(authSession);
            return ResponseObject.errorForward("Refresh token da het han", HttpStatus.UNAUTHORIZED);
        }

        LocalDateTime now = LocalDateTime.now();
        authSession.setAccessToken(generateToken());
        authSession.setRefreshToken(generateToken());
        authSession.setAccessExpiredAt(now.plusMinutes(accessTokenExpirationMinutes));
        authSession.setRefreshExpiredAt(now.plusDays(refreshTokenExpirationDays));
        authSession.setLastAccessAt(now);
        authSession.setLoginIp(resolveClientIp(servletRequest));
        authSession.setUserAgent(servletRequest.getHeader("User-Agent"));
        authSessionRepository.save(authSession);

        AuthUserPrincipal principal = authUserResolver.buildPrincipal(authSession.getTaiKhoan(), authSession.getId());
        return ResponseObject.successForward(
                AuthRefreshResponse.builder()
                        .accessToken(authSession.getAccessToken())
                        .refreshToken(authSession.getRefreshToken())
                        .accessExpiredAt(authSession.getAccessExpiredAt())
                        .refreshExpiredAt(authSession.getRefreshExpiredAt())
                        .user(AuthCurrentUserResponse.of(principal))
                        .build(),
                "Refresh token thanh cong"
        );
    }

    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
