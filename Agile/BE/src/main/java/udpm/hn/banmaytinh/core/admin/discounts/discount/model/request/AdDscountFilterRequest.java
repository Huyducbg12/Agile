package udpm.hn.banmaytinh.core.admin.discounts.discount.model.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdDscountFilterRequest {

    private String discountName;

    private Integer discountStatus;

    private LocalDateTime startDate;

    private LocalDateTime endDate;
}
