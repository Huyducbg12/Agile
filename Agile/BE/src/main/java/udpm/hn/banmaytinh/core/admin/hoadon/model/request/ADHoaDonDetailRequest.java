package udpm.hn.banmaytinh.core.admin.hoadon.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class ADHoaDonDetailRequest extends PageableRequest {

    private String idHoaDon;

    private String maHoaDon;
}
