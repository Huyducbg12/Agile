package udpm.hn.banmaytinh.core.admin.sanpham.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SanPhamRequest extends PageableRequest {

    private String ma;

    private String tenSanPham;

    private String thuongHieuId;

    private Integer status;
}
