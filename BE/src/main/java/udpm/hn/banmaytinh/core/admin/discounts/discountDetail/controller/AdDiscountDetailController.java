package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request.AdCreateDiscountMultiRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request.AdCreateDiscountRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductDetailResponse;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductRespone;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.service.AdDiscountDetailService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.List;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_DISCOUNT_DETAIL)
@RequiredArgsConstructor
public class AdDiscountDetailController {

    private final AdDiscountDetailService discountDetailService;

    @GetMapping
    public ResponseObject<Page<AdProductRespone>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return discountDetailService.getAllProducts(PageRequest.of(page, size));
    }

    @GetMapping("/applied-products")
    public ResponseEntity<?> getAppliedProductsByDiscount(
            @RequestParam String discountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return Helper.createResponseEntity(
                discountDetailService.getAppliedProductsByDiscountId(discountId, pageable)
        );
    }

    @GetMapping("/not-applied-products")
    public ResponseEntity<?> getNotAppliedProducts(
            @RequestParam String discountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return Helper.createResponseEntity(
                discountDetailService.getNotAppliedProducts(discountId, pageable)
        );
    }

    @PostMapping("/applyProduct")
    public ResponseEntity<?> applyProduct(@Valid @RequestBody AdCreateDiscountRequest request) {
        return Helper.createResponseEntity(discountDetailService.creatDiscount(request));
    }

    @PostMapping("/applyProducts")
    public ResponseEntity<?> applyProducts(@Valid @RequestBody AdCreateDiscountMultiRequest request) {
        return Helper.createResponseEntity(discountDetailService.creatDiscountMulti(request));
    }

    @PutMapping("/updateStatus/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable String id) {
        return Helper.createResponseEntity(discountDetailService.updateStatus(id));
    }

    @GetMapping("/{productId}")
    public ResponseObject<List<AdProductDetailResponse>> getProductDetails(@PathVariable String productId) {
        return discountDetailService.getProductDetailsByProductId(productId);
    }
}
