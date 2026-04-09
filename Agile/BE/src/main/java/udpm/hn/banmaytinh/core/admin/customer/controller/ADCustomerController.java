package udpm.hn.banmaytinh.core.admin.customer.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.customer.model.request.CustomerCreateUpdateRequest;
import udpm.hn.banmaytinh.core.admin.customer.model.request.CustomerRequest;
import udpm.hn.banmaytinh.core.admin.customer.service.ADCustomerService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_CUSTOMERS)
public class ADCustomerController {

    private final ADCustomerService customerService;

    @GetMapping
    public ResponseEntity<?> getAllCustomers(@ModelAttribute CustomerRequest request) {
        return Helper.createResponseEntity(customerService.getAllCustomers(request));
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(@Valid @RequestBody CustomerCreateUpdateRequest request) {
        return Helper.createResponseEntity(customerService.createCustomer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable String id, @Valid @RequestBody CustomerCreateUpdateRequest request) {
        return Helper.createResponseEntity(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {
        return Helper.createResponseEntity(customerService.deleteCustomer(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable String id) {
        return Helper.createResponseEntity(customerService.getCustomerById(id));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable String id) {
        return Helper.createResponseEntity(customerService.resetPassword(id));
    }
}
