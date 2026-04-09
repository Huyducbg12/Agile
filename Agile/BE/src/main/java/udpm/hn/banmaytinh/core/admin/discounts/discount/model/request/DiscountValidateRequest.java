package udpm.hn.banmaytinh.core.admin.discounts.discount.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class DiscountValidateRequest {

    @NotBlank(message = "Ten dot giam gia khong duoc de trong")
    private String discountName;

    @NotBlank(message = "Ma dot giam gia khong duoc de trong")
    private String discountCode;

    @NotNull(message = "Phan tram giam gia khong duoc de trong")
    @DecimalMin(value = "0.0", inclusive = false, message = "Phan tram giam gia phai lon hon 0")
    private BigDecimal percentage;

    @NotNull(message = "Thoi gian bat dau khong duoc de trong")
    private LocalDateTime startDate;

    @NotNull(message = "Thoi gian ket thuc khong duoc de trong")
    private LocalDateTime endDate;

    private String description;
}
