package udpm.hn.banmaytinh.core.admin.discounts.discount.service;

import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.AdDiscountRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.AdDscountFilterRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.DiscountUpdateRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.DiscountValidateRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface AdDiscountService {

    ResponseObject<?> getAllDiscounts(AdDiscountRequest request);

    ResponseObject<?> creatDiscount(DiscountValidateRequest request);

    ResponseObject<?> updateDiscount(String id, DiscountUpdateRequest request);

    ResponseObject<?> endDiscount(String id);

    ResponseObject<?> startDiscount(String id);

    ResponseObject<?> deleteDiscount(String id);

    ResponseObject<?> filterDiscounts(AdDscountFilterRequest request);

    ResponseObject<?> updateDiscountStatus(String id);
}
