package udpm.hn.banmaytinh.core.admin.staff.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class ADStaffRequest extends PageableRequest {

    private String name;

    private String key;

    private Integer status;

    private String role;
}
