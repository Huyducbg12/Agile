package udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SanPhamChiTietRequest extends PageableRequest {

    private String ma;

    private String sanPhamId;

    private Integer status;
}
