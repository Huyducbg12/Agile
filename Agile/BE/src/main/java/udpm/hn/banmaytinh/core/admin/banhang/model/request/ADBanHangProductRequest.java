package udpm.hn.banmaytinh.core.admin.banhang.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class ADBanHangProductRequest extends PageableRequest {

    private String keyword;

    private Boolean onlyAvailable = true;
}
