package udpm.hn.banmaytinh.core.admin.banhang.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ADBanHangAddProductRequest {

    @NotBlank(message = "San pham chi tiet khong duoc de trong")
    private String sanPhamChiTietId;

    @NotNull(message = "So luong khong duoc de trong")
    @Min(value = 1, message = "So luong phai lon hon 0")
    private Integer soLuong;
}
