package udpm.hn.banmaytinh.core.admin.inventory.model.request;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;
import udpm.hn.banmaytinh.infrastructure.constant.InventoryChangeType;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdInventoryHistoryRequest extends PageableRequest {

    private String productDetailId;

    private InventoryChangeType changeType;

    private String referenceCode;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fromDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime toDate;
}
