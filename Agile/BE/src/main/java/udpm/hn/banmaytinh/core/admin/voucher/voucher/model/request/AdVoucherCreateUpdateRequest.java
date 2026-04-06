package udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import udpm.hn.banmaytinh.infrastructure.constant.TargetType;
import udpm.hn.banmaytinh.infrastructure.constant.TypeVoucher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
public class AdVoucherCreateUpdateRequest {

    @NotBlank(message = "Ten voucher khong duoc de trong")
    @Size(max = 255, message = "Ten voucher khong duoc qua 255 ky tu")
    private String name;

    @NotNull(message = "Ngay bat dau khong duoc de trong")
    private LocalDateTime startDate;

    @NotNull(message = "Ngay ket thuc khong duoc de trong")
    private LocalDateTime endDate;

    @NotNull(message = "Loai voucher khong duoc de trong")
    private TypeVoucher typeVoucher;

    @NotNull(message = "Gia tri giam khong duoc de trong")
    @DecimalMin(value = "0.0", inclusive = false, message = "Gia tri giam phai lon hon 0")
    private BigDecimal discountValue;

    @DecimalMin(value = "0.0", inclusive = true, message = "Gia tri giam toi da khong hop le")
    private BigDecimal maxValue;

    @NotNull(message = "Pham vi ap dung khong duoc de trong")
    private TargetType targetType;

    private String note;

    private Set<String> customerIds;
}
