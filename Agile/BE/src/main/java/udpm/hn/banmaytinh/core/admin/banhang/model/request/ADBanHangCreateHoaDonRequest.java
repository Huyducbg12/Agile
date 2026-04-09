package udpm.hn.banmaytinh.core.admin.banhang.model.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ADBanHangCreateHoaDonRequest {

    private String nhanVienId;

    private String loaiDon;

    private String ghiChu;
}
