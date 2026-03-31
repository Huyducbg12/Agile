package udpm.hn.banmaytinh.core.admin.hoadon.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
public class ADHoaDonSearchRequest extends PageableRequest {

    private String keyword;

    private String loaiDon;

    private Integer trangThai;
}
