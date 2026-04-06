package udpm.hn.banmaytinh.infrastructure.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.entity.AuditLog;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;
import udpm.hn.banmaytinh.repository.AuditLogRepository;
import udpm.hn.banmaytinh.repository.TaiKhoanRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogWriterService {

    private final AuditLogRepository auditLogRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public void logAction(AuthUserPrincipal principal, String actionName, String httpMethod, String endpoint, Integer statusCode, String note, String ipAddress) {
        TaiKhoan taiKhoan = principal == null ? null : taiKhoanRepository.findById(principal.getAccountId()).orElse(null);
        saveAuditLog(
                taiKhoan,
                principal == null ? null : principal.getUsername(),
                principal == null ? null : principal.getRoleCode(),
                actionName,
                httpMethod,
                endpoint,
                statusCode,
                note,
                ipAddress
        );
    }

    public void logLoginSuccess(TaiKhoan taiKhoan, String ipAddress) {
        saveAuditLog(
                taiKhoan,
                taiKhoan == null ? null : taiKhoan.getTenTaiKhoan(),
                taiKhoan != null && taiKhoan.getPhanQuyen() != null ? taiKhoan.getPhanQuyen().getMaPhanQuyen() : null,
                "LOGIN_SUCCESS",
                "POST",
                "/api/v1/login",
                200,
                "Dang nhap thanh cong",
                ipAddress
        );
    }

    public void logLoginFailure(String username, String note, String ipAddress) {
        saveAuditLog(
                null,
                username,
                null,
                "LOGIN_FAILURE",
                "POST",
                "/api/v1/login",
                401,
                note,
                ipAddress
        );
    }

    private void saveAuditLog(
            TaiKhoan taiKhoan,
            String actorUsername,
            String actorRole,
            String actionName,
            String httpMethod,
            String endpoint,
            Integer statusCode,
            String note,
            String ipAddress
    ) {
        AuditLog auditLog = new AuditLog();
        auditLog.setTaiKhoan(taiKhoan);
        auditLog.setActorUsername(trimValue(actorUsername, 255));
        auditLog.setActorRole(trimValue(actorRole, 255));
        auditLog.setActionName(trimValue(actionName, 255));
        auditLog.setHttpMethod(trimValue(httpMethod, 20));
        auditLog.setEndpoint(trimValue(endpoint, 2000));
        auditLog.setStatusCode(statusCode);
        auditLog.setNote(trimValue(note, 5000));
        auditLog.setIpAddress(trimValue(ipAddress, 255));
        auditLog.setActionAt(LocalDateTime.now());
        auditLog.setStatus(EntityStatus.ACTIVE);
        auditLogRepository.save(auditLog);
    }

    private String trimValue(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.length() <= maxLength ? normalized : normalized.substring(0, maxLength);
    }
}
