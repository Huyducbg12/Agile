package udpm.hn.banmaytinh.core.admin.inventory.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdInventoryTransactionRequest {

    @NotBlank(message = "San pham chi tiet khong duoc de trong")
    private String productDetailId;

    @NotNull(message = "So luong ton hien tai khong duoc de trong")
    @Min(value = 0, message = "So luong ton hien tai khong hop le")
    private Integer expectedCurrentQuantity;

    @NotNull(message = "So luong thay doi khong duoc de trong")
    private Integer quantity;

    @NotBlank(message = "Ly do khong duoc de trong")
    private String reason;

    private String referenceCode;

    private String note;
}
