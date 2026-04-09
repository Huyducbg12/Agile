package udpm.hn.banmaytinh.core.admin.sanpham.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SanPhamDTO {

    private String id;

    private String ma;

    private String tenSanPham;

    private String manHinhId;

    private String thuongHieuId;

    private String pinId;

    private String congKetNoiId;

    private String heDieuHanhId;
}
