package udpm.hn.banmaytinh.core.admin.banhang.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ADBanHangAssignCustomerRequest {

    @NotBlank(message = "Khach hang khong duoc de trong")
    private String khachHangId;
}
