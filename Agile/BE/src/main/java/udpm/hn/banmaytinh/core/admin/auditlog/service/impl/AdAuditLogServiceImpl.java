package udpm.hn.banmaytinh.core.admin.auditlog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.auditlog.model.request.AdAuditLogRequest;
import udpm.hn.banmaytinh.core.admin.auditlog.model.response.AdAuditLogResponse;
import udpm.hn.banmaytinh.core.admin.auditlog.service.AdAuditLogService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.AuditLogRepository;
import udpm.hn.banmaytinh.utils.Helper;

@Service
@RequiredArgsConstructor
public class AdAuditLogServiceImpl implements AdAuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public ResponseObject<?> getAll(AdAuditLogRequest request) {
        return new ResponseObject<>(
                PageableObject.of(auditLogRepository.findAllForAdmin(
                        EntityStatus.ACTIVE,
                        normalize(request.getKeyword()),
                        normalize(request.getRoleCode()),
                        normalize(request.getHttpMethod()),
                        request.getStatusCode(),
                        request.getFromDate(),
                        request.getToDate(),
                        Helper.createPageable(request, "actionAt")
                ).map(log -> AdAuditLogResponse.builder()
                        .id(log.getId())
                        .actorUsername(log.getActorUsername())
                        .actorRole(log.getActorRole())
                        .actionName(log.getActionName())
                        .httpMethod(log.getHttpMethod())
                        .endpoint(log.getEndpoint())
                        .statusCode(log.getStatusCode())
                        .note(log.getNote())
                        .ipAddress(log.getIpAddress())
                        .actionAt(log.getActionAt())
                        .build())),
                HttpStatus.OK,
                "Lay danh sach audit log thanh cong"
        );
    }

    private String normalize(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
