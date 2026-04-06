package udpm.hn.banmaytinh.core.admin.auditlog.model.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdAuditLogRequest extends PageableRequest {

    private String keyword;

    private String roleCode;

    private String httpMethod;

    private Integer statusCode;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fromDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime toDate;
}
