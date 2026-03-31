package udpm.hn.banmaytinh.core.auth.login.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.auth.login.model.request.AuthChangePasswordRequest;
import udpm.hn.banmaytinh.core.auth.login.model.request.AuthLoginRequest;
import udpm.hn.banmaytinh.core.auth.login.model.response.AuthCurrentUserResponse;
import udpm.hn.banmaytinh.core.auth.login.model.response.AuthLoginResponse;
import udpm.hn.banmaytinh.core.auth.login.service.AuthLoginService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.AuthSession;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.audit.AuditLogWriterService;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.infrastructure.security.AuthContextHolder;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserResolver;
import udpm.hn.banmaytinh.infrastructure.security.PasswordUtils;
import udpm.hn.banmaytinh.repository.AuthSessionRepository;
import udpm.hn.banmaytinh.repository.TaiKhoanRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthLoginServiceImpl implements AuthLoginService {

    @Value("${auth.access-token-expiration-minutes:480}")
    private long accessTokenExpirationMinutes;

    @Value("${auth.refresh-token-expiration-days:30}")
    private long refreshTokenExpirationDays;

    private final TaiKhoanRepository taiKhoanRepository;
    private final AuthSessionRepository authSessionRepository;
    private final AuthUserResolver authUserResolver;
    private final AuditLogWriterService auditLogWriterService;

    @Override
    @Transactional
    public ResponseObject<?> login(AuthLoginRequest request, HttpServletRequest servletRequest) {
        TaiKhoan taiKhoan = taiKhoanRepository.findByTenTaiKhoanIgnoreCase(request.getUsername().trim()).orElse(null);
        if (taiKhoan == null || !PasswordUtils.matches(request.getPassword(), taiKhoan.getMatKhau())) {
            auditLogWriterService.logLoginFailure(request.getUsername(), "Sai ten dang nhap hoac mat khau", resolveClientIp(servletRequest));
            return ResponseObject.errorForward("Ten dang nhap hoac mat khau khong dung", HttpStatus.UNAUTHORIZED);
        }

        AuthUserPrincipal principal = authUserResolver.buildPrincipal(taiKhoan, null);
        AuthSession authSession = createSession(taiKhoan, servletRequest);
        principal.setSessionId(authSession.getId());
        auditLogWriterService.logLoginSuccess(taiKhoan, resolveClientIp(servletRequest));

        return ResponseObject.successForward(
                buildLoginResponse(authSession, principal),
                "Dang nhap thanh cong"
        );
    }

    @Override
    public ResponseObject<?> getCurrentUser() {
        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        return ResponseObject.successForward(AuthCurrentUserResponse.of(principal), "Lay thong tin nguoi dung thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> logout() {
        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        AuthSession authSession = authSessionRepository.findById(principal.getSessionId()).orElse(null);
        if (authSession != null) {
            authSession.setRevokedAt(LocalDateTime.now());
            authSession.setStatus(EntityStatus.INACTIVE);
            authSessionRepository.save(authSession);
        }

        auditLogWriterService.logAction(
                principal,
                "LOGOUT",
                "POST",
                MappingConstants.API_AUTH_LOGOUT,
                200,
                "Dang xuat thanh cong",
                null
        );

        return ResponseObject.successForward(null, "Dang xuat thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> changePassword(AuthChangePasswordRequest request) {
        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        TaiKhoan taiKhoan = taiKhoanRepository.findById(principal.getAccountId()).orElse(null);
        if (taiKhoan == null) {
            return ResponseObject.errorForward("Khong tim thay tai khoan", HttpStatus.NOT_FOUND);
        }

        if (!PasswordUtils.matches(request.getCurrentPassword(), taiKhoan.getMatKhau())) {
            return ResponseObject.errorForward("Mat khau hien tai khong dung", HttpStatus.BAD_REQUEST);
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseObject.errorForward("Xac nhan mat khau khong khop", HttpStatus.BAD_REQUEST);
        }

        if (PasswordUtils.matches(request.getNewPassword(), taiKhoan.getMatKhau())) {
            return ResponseObject.errorForward("Mat khau moi phai khac mat khau hien tai", HttpStatus.BAD_REQUEST);
        }

        taiKhoan.setMatKhau(PasswordUtils.hashPassword(request.getNewPassword()));
        taiKhoanRepository.save(taiKhoan);

        List<AuthSession> sessions = authSessionRepository.findAllByTaiKhoan_IdAndStatus(taiKhoan.getId(), EntityStatus.ACTIVE);
        LocalDateTime now = LocalDateTime.now();
        for (AuthSession session : sessions) {
            session.setRevokedAt(now);
            session.setStatus(EntityStatus.INACTIVE);
        }
        authSessionRepository.saveAll(sessions);

        auditLogWriterService.logAction(
                principal,
                "CHANGE_PASSWORD",
                "POST",
                MappingConstants.API_AUTH_CHANGE_PASSWORD,
                200,
                "Doi mat khau va thu hoi toan bo session",
                null
        );

        return ResponseObject.successForward(null, "Doi mat khau thanh cong. Vui long dang nhap lai");
    }

    private AuthSession createSession(TaiKhoan taiKhoan, HttpServletRequest servletRequest) {
        LocalDateTime now = LocalDateTime.now();
        AuthSession authSession = new AuthSession();
        authSession.setTaiKhoan(taiKhoan);
        authSession.setAccessToken(generateToken());
        authSession.setRefreshToken(generateToken());
        authSession.setAccessExpiredAt(now.plusMinutes(accessTokenExpirationMinutes));
        authSession.setRefreshExpiredAt(now.plusDays(refreshTokenExpirationDays));
        authSession.setLastAccessAt(now);
        authSession.setLoginIp(resolveClientIp(servletRequest));
        authSession.setUserAgent(resolveUserAgent(servletRequest));
        authSession.setStatus(EntityStatus.ACTIVE);
        return authSessionRepository.save(authSession);
    }

    private AuthLoginResponse buildLoginResponse(AuthSession authSession, AuthUserPrincipal principal) {
        return AuthLoginResponse.builder()
                .accessToken(authSession.getAccessToken())
                .refreshToken(authSession.getRefreshToken())
                .accessExpiredAt(authSession.getAccessExpiredAt())
                .refreshExpiredAt(authSession.getRefreshExpiredAt())
                .user(AuthCurrentUserResponse.of(principal))
                .build();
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

    private String resolveUserAgent(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }
}
