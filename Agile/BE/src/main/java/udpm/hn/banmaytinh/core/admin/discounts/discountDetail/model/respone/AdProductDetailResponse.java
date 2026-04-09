package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.math.BigDecimal;

public interface AdProductDetailResponse {

    String getId();

    String getProductId();

    String getProductDetailCode();

    String getProductName();

    String getColorName();

    String getRamName();

    String getStorageName();

    BigDecimal getCurrentPrice();

    Integer getQuantity();

    EntityStatus getStatus();
}
