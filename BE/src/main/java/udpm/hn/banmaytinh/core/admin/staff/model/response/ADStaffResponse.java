package udpm.hn.banmaytinh.core.admin.staff.model.response;

import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.time.LocalDate;

public interface ADStaffResponse {

    String getId();

    String getCode();

    String getFullName();

    String getRole();

    String getGender();

    String getEmail();

    String getPhone();

    EntityStatus getStatus();

    String getHometown();

    String getAvatarUrl();

    LocalDate getBirthday();

    String getCitizenIdentifyCard();

    String getProvinceCity();

    String getWard();

    String getDetailAddress();

    Long getLastModifiedDate();
}
