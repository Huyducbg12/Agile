package udpm.hn.banmaytinh.core.admin.auditlog.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdAuditLogResponse {

    private String id;

    private String actorUsername;

    private String actorRole;

    private String actionName;

    private String httpMethod;

    private String endpoint;

    private Integer statusCode;

    private String note;

    private String ipAddress;

    private LocalDateTime actionAt;
}
