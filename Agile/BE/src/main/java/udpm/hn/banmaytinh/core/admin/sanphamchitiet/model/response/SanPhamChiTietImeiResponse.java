package udpm.hn.banmaytinh.core.admin.sanphamchitiet.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SanPhamChiTietImeiResponse {

    private String id;

    private String ma;

    private String imei;

    private Integer status;

    private Long createdDate;
}
