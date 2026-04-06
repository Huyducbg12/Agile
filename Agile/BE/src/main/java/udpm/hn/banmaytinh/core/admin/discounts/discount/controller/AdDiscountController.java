package udpm.hn.banmaytinh.core.admin.discounts.discount.controller;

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
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.AdDiscountRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.AdDscountFilterRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.DiscountUpdateRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.DiscountValidateRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.service.AdDiscountService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_DISCOUNT_DISCOUNT)
@RequiredArgsConstructor
public class AdDiscountController {

    private final AdDiscountService discountService;

    @GetMapping
    public ResponseEntity<?> getAllDiscount(@ModelAttribute AdDiscountRequest request) {
        return Helper.createResponseEntity(discountService.getAllDiscounts(request));
    }

    @PostMapping("/addDiscount")
    public ResponseEntity<?> addDiscount(@Valid @RequestBody DiscountValidateRequest request) {
        return Helper.createResponseEntity(discountService.creatDiscount(request));
    }

    @PutMapping("/updateDiscount/{id}")
    public ResponseEntity<?> updateDiscount(@PathVariable String id, @Valid @RequestBody DiscountUpdateRequest request) {
        return Helper.createResponseEntity(discountService.updateDiscount(id, request));
    }

    @PutMapping("/end/{id}")
    public ResponseEntity<?> endDiscount(@PathVariable String id) {
        return Helper.createResponseEntity(discountService.endDiscount(id));
    }

    @PutMapping("/start/{id}")
    public ResponseEntity<?> startDiscount(@PathVariable String id) {
        return Helper.createResponseEntity(discountService.startDiscount(id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteDiscount(@PathVariable String id) {
        return Helper.createResponseEntity(discountService.deleteDiscount(id));
    }

    @PostMapping("/filter")
    public ResponseEntity<?> filterDiscount(@RequestBody AdDscountFilterRequest request) {
        return Helper.createResponseEntity(discountService.filterDiscounts(request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateDiscountStatus(@PathVariable String id) {
        return Helper.createResponseEntity(discountService.updateDiscountStatus(id));
    }
}
