package udpm.hn.banmaytinh.core.admin.banhang.model.request;

import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ADBanHangCheckoutRequest {

    private String khachHangId;

    private String phieuGiamGiaId;

    private String hinhThucVanChuyenId;

    private String loaiDon;

    @DecimalMin(value = "0.0", inclusive = true, message = "Phi van chuyen khong hop le")
    private BigDecimal phiVanChuyen;

    private String tenNguoiNhan;

    private String diaChiNguoiNhan;

    private String soDienThoaiNguoiNhan;

    private String ghiChu;
}
