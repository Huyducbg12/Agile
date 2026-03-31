package udpm.hn.banmaytinh.core.admin.voucher.voucher.model.response;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AdVoucherResponse {

    String getId();

    String getCode();

    String getName();

    String getTypeVoucher();

    BigDecimal getDiscountValue();

    BigDecimal getMaxValue();

    String getTargetType();

    Long getAssignedCustomerCount();

    Long getUsedCustomerCount();

    LocalDateTime getStartDate();

    LocalDateTime getEndDate();

    String getNote();

    EntityStatus getStatus();

    Long getCreatedDate();
}
