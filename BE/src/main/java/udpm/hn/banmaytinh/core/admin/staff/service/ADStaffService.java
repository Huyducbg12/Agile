package udpm.hn.banmaytinh.core.admin.staff.service;

import udpm.hn.banmaytinh.core.admin.staff.model.request.ADCreateStaff;
import udpm.hn.banmaytinh.core.admin.staff.model.request.ADStaffRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface ADStaffService {

    ResponseObject<?> getAllStaff(ADStaffRequest request);

    ResponseObject<?> createStaff(ADCreateStaff request);

    ResponseObject<?> updateStaff(String id, ADCreateStaff request);

    ResponseObject<?> changeStatusStaff(String id);

    ResponseObject<?> getStaffById(String id);

    ResponseObject<?> resetPassword(String id);
}
