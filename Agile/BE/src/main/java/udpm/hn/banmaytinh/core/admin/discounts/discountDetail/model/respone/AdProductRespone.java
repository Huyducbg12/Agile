package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

public interface AdProductRespone {

    String getId();

    String getProductCode();

    String getProductName();

    String getBrandName();

    EntityStatus getStatus();
}
