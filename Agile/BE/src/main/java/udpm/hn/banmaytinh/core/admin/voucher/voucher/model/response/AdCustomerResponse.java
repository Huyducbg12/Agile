package udpm.hn.banmaytinh.core.admin.voucher.voucher.model.response;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

public interface AdCustomerResponse {

    String getId();

    String getCustomerCode();

    String getCustomerName();

    String getCustomerPhone();

    String getCustomerEmail();

    EntityStatus getCustomerStatus();
}
