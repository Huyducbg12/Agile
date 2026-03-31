package udpm.hn.banmaytinh.core.admin.phieugiamgia.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PhieuGiamGiaRequest extends PageableRequest {

    private String maPhieuGiamGia;

    private String tenPhieu;

    private String loaiPhieu;

    private Integer status;
}
