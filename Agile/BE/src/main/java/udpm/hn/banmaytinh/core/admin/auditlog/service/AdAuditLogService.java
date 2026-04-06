package udpm.hn.banmaytinh.core.admin.auditlog.service;

import udpm.hn.banmaytinh.core.admin.auditlog.model.request.AdAuditLogRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface AdAuditLogService {

    ResponseObject<?> getAll(AdAuditLogRequest request);
}
