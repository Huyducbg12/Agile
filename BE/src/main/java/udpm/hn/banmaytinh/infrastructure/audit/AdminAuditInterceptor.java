package udpm.hn.banmaytinh.infrastructure.audit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.infrastructure.security.AuthContextHolder;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;

@Component
@RequiredArgsConstructor
public class AdminAuditInterceptor implements HandlerInterceptor {

    private final AuditLogWriterService auditLogWriterService;

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod)) {
            return;
        }

        String path = request.getRequestURI();
        if (!path.startsWith(MappingConstants.API_ADMIN_PREFIX)) {
            return;
        }

        AuthUserPrincipal principal = AuthContextHolder.get();
        if (principal == null) {
            return;
        }

        String query = request.getQueryString();
        String note = query == null || query.isBlank()
                ? (ex == null ? "Thao tac admin" : ex.getMessage())
                : "Query: " + query;

        auditLogWriterService.logAction(
                principal,
                resolveActionName(request),
                request.getMethod(),
                path,
                response.getStatus(),
                note,
                resolveClientIp(request)
        );
    }

    private String resolveActionName(HttpServletRequest request) {
        String uri = request.getRequestURI().toLowerCase();
        if (uri.contains("/delete/")) {
            return "DELETE";
        }
        if (uri.contains("/change-status/")) {
            return "CHANGE_STATUS";
        }
        if (uri.contains("/detail/")) {
            return "VIEW_DETAIL";
        }
        if (uri.contains("/add-update")) {
            return "CREATE_OR_UPDATE";
        }
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return "VIEW_LIST";
        }
        return request.getMethod();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
