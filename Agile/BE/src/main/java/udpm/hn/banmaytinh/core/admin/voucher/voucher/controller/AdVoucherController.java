package udpm.hn.banmaytinh.core.admin.voucher.voucher.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request.AdVoucherCreateUpdateRequest;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request.AdVoucherRequest;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.service.AdVoucherService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.List;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_DISCOUNT_VOUCHER)
@RequiredArgsConstructor
public class AdVoucherController {

    private final AdVoucherService voucherService;

    @GetMapping
    public ResponseEntity<?> getAllVouchers(@ModelAttribute AdVoucherRequest request) {
        return Helper.createResponseEntity(voucherService.getVouchers(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getVoucher(@PathVariable String id) {
        return Helper.createResponseEntity(voucherService.getVoucherById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable String id) {
        return Helper.createResponseEntity(voucherService.changeStatusVoucher(id));
    }

    @PostMapping
    public ResponseEntity<?> createVoucher(@Valid @RequestBody AdVoucherCreateUpdateRequest request) {
        return Helper.createResponseEntity(voucherService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateVoucher(@PathVariable String id, @Valid @RequestBody AdVoucherCreateUpdateRequest request) {
        return Helper.createResponseEntity(voucherService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOne(@PathVariable String id) {
        return Helper.createResponseEntity(voucherService.deleteById(id));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteMany(@RequestBody List<String> ids) {
        return Helper.createResponseEntity(voucherService.deleteAllByIds(ids));
    }

    @GetMapping("/{id}/customers")
    public ResponseEntity<?> customersByVoucher(
            @PathVariable String id,
            @RequestParam(defaultValue = "false") boolean onlyUsed,
            @ModelAttribute AdVoucherRequest pageReq
    ) {
        return Helper.createResponseEntity(
                voucherService.getCustomersOfVoucher(id, onlyUsed, Helper.createPageable(pageReq, "createdDate"))
        );
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<?> startVoucher(@PathVariable String id) {
        return Helper.createResponseEntity(voucherService.changeStatusVoucherToStart(id));
    }

    @PatchMapping("/{id}/end")
    public ResponseEntity<?> endVoucher(@PathVariable String id) {
        return Helper.createResponseEntity(voucherService.changeStatusVoucherToEnd(id));
    }
}
