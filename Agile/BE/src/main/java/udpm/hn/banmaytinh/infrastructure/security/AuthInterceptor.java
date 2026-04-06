package udpm.hn.banmaytinh.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import udpm.hn.banmaytinh.entity.AuthSession;
import udpm.hn.banmaytinh.exception.AppException;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.infrastructure.constant.RoleConstant;
import udpm.hn.banmaytinh.repository.AuthSessionRepository;

import java.time.LocalDateTime;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final Set<String> ADMIN_ROLES = Set.of(RoleConstant.QUAN_LY.name(), RoleConstant.NHAN_VIEN.name());
    private static final Set<String> CUSTOMER_ROLES = Set.of(RoleConstant.KHACH_HANG.name());

    private final AuthSessionRepository authSessionRepository;
    private final AuthUserResolver authUserResolver;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String path = request.getRequestURI();
        if (isPublicPath(path)) {
            return true;
        }

        String accessToken = extractBearerToken(request);
        AuthSession authSession = authSessionRepository.findByAccessTokenAndStatus(accessToken, EntityStatus.ACTIVE)
                .orElseThrow(() -> new AppException("Phien dang nhap khong hop le", HttpStatus.UNAUTHORIZED));

        if (authSession.getRevokedAt() != null || authSession.getAccessExpiredAt() == null || authSession.getAccessExpiredAt().isBefore(LocalDateTime.now())) {
            throw new AppException("Phien dang nhap da het han", HttpStatus.UNAUTHORIZED);
        }

        AuthUserPrincipal principal = authUserResolver.buildPrincipal(authSession.getTaiKhoan(), authSession.getId());
        authorizePath(path, principal);

        AuthContextHolder.set(principal);
        request.setAttribute("currentUser", principal);
        request.setAttribute("currentSessionId", authSession.getId());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContextHolder.clear();
    }

    private String extractBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || authorization.isBlank() || !authorization.startsWith("Bearer ")) {
            throw new AppException("Thieu access token", HttpStatus.UNAUTHORIZED);
        }
        return authorization.substring(7).trim();
    }

    private boolean isPublicPath(String path) {
        return MappingConstants.API_LOGIN.equals(path)
                || MappingConstants.API_AUTH_REFRESH.equals(path)
                || "/error".equals(path);
    }

    private void authorizePath(String path, AuthUserPrincipal principal) {
        if (path.startsWith(MappingConstants.API_ADMIN_PREFIX) && !ADMIN_ROLES.contains(principal.getRoleCode())) {
            throw new AppException("Ban khong co quyen truy cap chuc nang admin", HttpStatus.FORBIDDEN);
        }

        if (path.startsWith(MappingConstants.API_STAFF_PREFIX) && !ADMIN_ROLES.contains(principal.getRoleCode())) {
            throw new AppException("Ban khong co quyen truy cap chuc nang nhan vien", HttpStatus.FORBIDDEN);
        }

        if (path.startsWith(MappingConstants.API_CUSTOMER_PREFIX) && !CUSTOMER_ROLES.contains(principal.getRoleCode())) {
            throw new AppException("Ban khong co quyen truy cap chuc nang khach hang", HttpStatus.FORBIDDEN);
        }
    }
}
