package udpm.hn.banmaytinh.core.admin.customer.model.response;

import java.time.LocalDate;

public interface CustomerResponse {

    String getId();

    String getCustomerCode();

    String getCustomerName();

    String getCustomerPhone();

    String getCustomerEmail();

    String getCustomerAvatar();

    String getCustomerDescription();

    String getCustomerGender();

    Integer getCustomerStatus();

    LocalDate getCustomerBirthday();

    Long getCustomerCreatedDate();
}
