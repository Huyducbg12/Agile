package udpm.hn.banmaytinh.core.admin.banhang.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangAddProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangApplyVoucherRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangAssignCustomerRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCancelRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCheckoutRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCreateHoaDonRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangUpdateProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.service.ADBanHangService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_BAN_HANG)
public class ADBanHangController {

    private final ADBanHangService banHangService;

    @GetMapping("/invoices")
    public ResponseEntity<?> getDraftInvoices() {
        return Helper.createResponseEntity(banHangService.getDraftInvoices());
    }

    @PostMapping("/invoices")
    public ResponseEntity<?> createHoaDon(@RequestBody(required = false) ADBanHangCreateHoaDonRequest request) {
        return Helper.createResponseEntity(banHangService.createHoaDon(request == null ? new ADBanHangCreateHoaDonRequest() : request));
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<?> getInvoiceDetail(@PathVariable String id) {
        return Helper.createResponseEntity(banHangService.getInvoiceDetail(id));
    }

    @GetMapping("/products")
    public ResponseEntity<?> getProducts(@ModelAttribute ADBanHangProductRequest request) {
        return Helper.createResponseEntity(banHangService.getProducts(request));
    }

    @PostMapping("/invoices/{id}/items")
    public ResponseEntity<?> addProduct(
            @PathVariable String id,
            @Valid @RequestBody ADBanHangAddProductRequest request
    ) {
        return Helper.createResponseEntity(banHangService.addProduct(id, request));
    }

    @PatchMapping("/items/{itemId}")
    public ResponseEntity<?> updateProductQuantity(
            @PathVariable String itemId,
            @Valid @RequestBody ADBanHangUpdateProductRequest request
    ) {
        return Helper.createResponseEntity(banHangService.updateProductQuantity(itemId, request));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> removeProduct(@PathVariable String itemId) {
        return Helper.createResponseEntity(banHangService.removeProduct(itemId));
    }

    @PatchMapping("/invoices/{id}/customer")
    public ResponseEntity<?> assignCustomer(
            @PathVariable String id,
            @Valid @RequestBody ADBanHangAssignCustomerRequest request
    ) {
        return Helper.createResponseEntity(banHangService.assignCustomer(id, request));
    }

    @DeleteMapping("/invoices/{id}/customer")
    public ResponseEntity<?> clearCustomer(@PathVariable String id) {
        return Helper.createResponseEntity(banHangService.clearCustomer(id));
    }

    @GetMapping("/invoices/{id}/vouchers")
    public ResponseEntity<?> getApplicableVouchers(@PathVariable String id) {
        return Helper.createResponseEntity(banHangService.getApplicableVouchers(id));
    }

    @PatchMapping("/invoices/{id}/voucher")
    public ResponseEntity<?> applyVoucher(
            @PathVariable String id,
            @Valid @RequestBody ADBanHangApplyVoucherRequest request
    ) {
        return Helper.createResponseEntity(banHangService.applyVoucher(id, request));
    }

    @DeleteMapping("/invoices/{id}/voucher")
    public ResponseEntity<?> clearVoucher(@PathVariable String id) {
        return Helper.createResponseEntity(banHangService.clearVoucher(id));
    }

    @PostMapping("/invoices/{id}/checkout")
    public ResponseEntity<?> checkout(
            @PathVariable String id,
            @Valid @RequestBody(required = false) ADBanHangCheckoutRequest request
    ) {
        return Helper.createResponseEntity(banHangService.checkout(id, request == null ? new ADBanHangCheckoutRequest() : request));
    }

    @PostMapping("/invoices/{id}/cancel")
    public ResponseEntity<?> cancel(
            @PathVariable String id,
            @RequestBody(required = false) ADBanHangCancelRequest request
    ) {
        return Helper.createResponseEntity(banHangService.cancel(id, request == null ? new ADBanHangCancelRequest() : request));
    }
}
