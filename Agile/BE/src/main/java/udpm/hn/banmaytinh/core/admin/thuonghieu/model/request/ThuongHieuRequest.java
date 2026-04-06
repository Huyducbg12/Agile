package udpm.hn.banmaytinh.core.admin.thuonghieu.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ThuongHieuRequest extends PageableRequest {

    private String maThuongHieu;

    private String tenThuongHieu;

    private Integer status;
}
