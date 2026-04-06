package udpm.hn.banmaytinh.core.admin.customer.service;

import udpm.hn.banmaytinh.core.admin.customer.model.request.CustomerCreateUpdateRequest;
import udpm.hn.banmaytinh.core.admin.customer.model.request.CustomerRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface ADCustomerService {

    ResponseObject<?> getAllCustomers(CustomerRequest request);

    ResponseObject<?> createCustomer(CustomerCreateUpdateRequest request);

    ResponseObject<?> updateCustomer(String id, CustomerCreateUpdateRequest request);

    ResponseObject<?> deleteCustomer(String id);

    ResponseObject<?> getCustomerById(String id);

    ResponseObject<?> resetPassword(String id);
}
