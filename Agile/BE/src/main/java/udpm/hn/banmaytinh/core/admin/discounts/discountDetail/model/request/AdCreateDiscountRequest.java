package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AdCreateDiscountRequest {

    @NotBlank(message = "Vui long chon san pham chi tiet")
    private String productDetailId;

    @NotBlank(message = "Vui long chon dot giam gia")
    private String discountId;

    private BigDecimal originalPrice;

    private BigDecimal salePrice;

    private String description;
}
