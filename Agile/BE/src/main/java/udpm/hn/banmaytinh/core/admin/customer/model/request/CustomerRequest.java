package udpm.hn.banmaytinh.core.admin.customer.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class CustomerRequest extends PageableRequest {

    private String keyword;

    private Integer customerStatus;

    private String customerGender;
}
