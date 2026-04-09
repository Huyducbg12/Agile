package udpm.hn.banmaytinh.core.admin.discounts.discount.model.response;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AdDiscountResponse {

    String getId();

    String getDiscountName();

    String getDiscountCode();

    Long getCreatedDate();

    LocalDateTime getStartTime();

    LocalDateTime getEndTime();

    BigDecimal getPercentage();

    String getDescription();

    EntityStatus getStatus();

    Long getProductCount();

    String getScope();
}
