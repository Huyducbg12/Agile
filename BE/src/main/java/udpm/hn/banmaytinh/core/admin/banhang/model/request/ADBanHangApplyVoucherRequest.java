package udpm.hn.banmaytinh.core.admin.banhang.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ADBanHangApplyVoucherRequest {

    @NotBlank(message = "Voucher khong duoc de trong")
    private String phieuGiamGiaId;
}
