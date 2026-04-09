package udpm.hn.banmaytinh.core.admin.discounts.discount.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class AdDiscountRequest extends PageableRequest {

    private String discountName;

    private Integer discountStatus;
}
