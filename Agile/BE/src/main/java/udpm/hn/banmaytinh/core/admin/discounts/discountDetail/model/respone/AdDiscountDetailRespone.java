package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.math.BigDecimal;

public interface AdDiscountDetailRespone {

    String getId();

    String getDiscountId();

    String getDiscountCode();

    String getProductDetailId();

    String getProductDetailCode();

    String getProductName();

    BigDecimal getOriginalPrice();

    BigDecimal getSalePrice();

    String getDescription();

    EntityStatus getStatus();
}
