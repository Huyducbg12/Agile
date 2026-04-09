package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request.AdCreateDiscountMultiRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request.AdCreateDiscountRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdDiscountDetailRespone;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductDetailResponse;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductRespone;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

import java.util.List;

public interface AdDiscountDetailService {

    ResponseObject<?> creatDiscount(AdCreateDiscountRequest request);

    ResponseObject<?> creatDiscountMulti(AdCreateDiscountMultiRequest request);

    ResponseObject<?> updateStatus(String id);

    ResponseObject<Page<AdDiscountDetailRespone>> getAppliedProductsByDiscountId(String discountId, Pageable pageable);

    ResponseObject<Page<AdProductDetailResponse>> getNotAppliedProducts(String discountId, Pageable pageable);

    ResponseObject<Page<AdProductRespone>> getAllProducts(Pageable pageable);

    ResponseObject<List<AdProductDetailResponse>> getProductDetailsByProductId(String productId);
}
