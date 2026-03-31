package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class AdCreateDiscountMultiRequest {

    private List<String> productDetailIds;

    @NotBlank(message = "Vui long chon dot giam gia")
    private String discountId;

    private BigDecimal originalPrice;

    private BigDecimal salePrice;

    private String description;

    private Boolean applyToAllProducts = false;
}
