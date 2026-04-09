package udpm.hn.banmaytinh.core.admin.auditlog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.auditlog.model.request.AdAuditLogRequest;
import udpm.hn.banmaytinh.core.admin.auditlog.service.AdAuditLogService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_AUDIT_LOG)
public class AdAuditLogController {

    private final AdAuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<?> getAll(@ModelAttribute AdAuditLogRequest request) {
        return Helper.createResponseEntity(auditLogService.getAll(request));
    }
}
