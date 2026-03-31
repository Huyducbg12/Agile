package udpm.hn.banmaytinh.core.admin.discounts.discountDetail.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request.AdCreateDiscountMultiRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.request.AdCreateDiscountRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdDiscountDetailRespone;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductDetailResponse;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.model.respone.AdProductRespone;
import udpm.hn.banmaytinh.core.admin.discounts.discount.repository.AdDiscountRepossitory;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository.AdProductApplyRepositoryProduct;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository.AdProductDetailRepository;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository.AdProductDiscountRepository;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository.AdProductNotApplyRepositoryProduct;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.repository.CRUDProductDiscountRepository;
import udpm.hn.banmaytinh.core.admin.discounts.discountDetail.service.AdDiscountDetailService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.DotGiamGia;
import udpm.hn.banmaytinh.entity.DotGiamGiaChiTietSanPham;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.utils.Helper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdDiscountDetailServiceImpl implements AdDiscountDetailService {

    private final CRUDProductDiscountRepository crudDiscountRepository;
    private final AdDiscountRepossitory discountRepository;
    private final AdProductDetailRepository productDetailRepository;
    private final AdProductApplyRepositoryProduct adProductApplyRepository;
    private final AdProductNotApplyRepositoryProduct adProductNotApplyRepository;
    private final AdProductDiscountRepository adProductRepository;
    private final AdProductDetailRepository adProductDetailRepository;

    @Override
    public ResponseObject<?> creatDiscount(AdCreateDiscountRequest request) {
        return createDiscountDetail(request.getDiscountId(), request.getProductDetailId(), request.getOriginalPrice(), request.getSalePrice(), request.getDescription());
    }

    @Override
    public ResponseObject<?> creatDiscountMulti(AdCreateDiscountMultiRequest request) {
        List<String> productDetailIds = Boolean.TRUE.equals(request.getApplyToAllProducts())
                ? adProductDetailRepository.findAllActiveProductDetailIds()
                : request.getProductDetailIds();

        if (productDetailIds == null || productDetailIds.isEmpty()) {
            return ResponseObject.errorForward("Danh sach san pham ap dung khong duoc trong", HttpStatus.BAD_REQUEST);
        }

        int successCount = 0;
        for (String productDetailId : productDetailIds) {
            ResponseObject<?> result = createDiscountDetail(
                    request.getDiscountId(),
                    productDetailId,
                    request.getOriginalPrice(),
                    request.getSalePrice(),
                    request.getDescription()
            );
            if (result.isSuccess()) {
                successCount++;
            }
        }

        return ResponseObject.successForward(null, "Ap dung giam gia thanh cong cho " + successCount + " san pham");
    }

    @Override
    public ResponseObject<?> updateStatus(String id) {
        DotGiamGiaChiTietSanPham discountDetail = crudDiscountRepository.findById(id).orElse(null);
        if (discountDetail == null) {
            return ResponseObject.errorForward("Khong tim thay ban ghi giam gia", HttpStatus.NOT_FOUND);
        }

        discountDetail.setStatus(discountDetail.getStatus() == EntityStatus.ACTIVE ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        crudDiscountRepository.save(discountDetail);

        return ResponseObject.successForward(null, "Cap nhat trang thai thanh cong");
    }

    @Override
    public ResponseObject<Page<AdDiscountDetailRespone>> getAppliedProductsByDiscountId(String discountId, Pageable pageable) {
        return new ResponseObject<>(
                adProductApplyRepository.getAllAppliedProductsByDiscount(discountId, pageable),
                HttpStatus.OK,
                "Lay danh sach san pham ap dung giam gia thanh cong"
        );
    }

    @Override
    public ResponseObject<Page<AdProductDetailResponse>> getNotAppliedProducts(String discountId, Pageable pageable) {
        return new ResponseObject<>(
                adProductNotApplyRepository.getAllNotAppliedProductsByDiscount(discountId, pageable),
                HttpStatus.OK,
                "Lay danh sach san pham chua ap dung giam gia thanh cong"
        );
    }

    @Override
    public ResponseObject<Page<AdProductRespone>> getAllProducts(Pageable pageable) {
        return new ResponseObject<>(
                adProductRepository.getAllProducts(pageable),
                HttpStatus.OK,
                "Lay danh sach san pham thanh cong"
        );
    }

    @Override
    public ResponseObject<List<AdProductDetailResponse>> getProductDetailsByProductId(String productId) {
        List<AdProductDetailResponse> details = adProductDetailRepository.findProductDetailsByProductId(productId);
        if (details.isEmpty()) {
            return ResponseObject.errorForward("Khong tim thay san pham chi tiet", HttpStatus.NOT_FOUND);
        }
        return ResponseObject.successForward(details, "Lay chi tiet san pham thanh cong");
    }

    private ResponseObject<?> createDiscountDetail(
            String discountId,
            String productDetailId,
            BigDecimal originalPriceRequest,
            BigDecimal salePriceRequest,
            String description
    ) {
        SanPhamChiTiet productDetail = productDetailRepository.findById(productDetailId).orElse(null);
        if (productDetail == null) {
            return ResponseObject.errorForward("Khong tim thay san pham", HttpStatus.BAD_REQUEST);
        }

        DotGiamGia discount = discountRepository.findById(discountId).orElse(null);
        if (discount == null) {
            return ResponseObject.errorForward("Khong tim thay dot giam gia", HttpStatus.BAD_REQUEST);
        }

        if (crudDiscountRepository.findByDotGiamGia_IdAndSanPhamChiTiet_Id(discountId, productDetailId).isPresent()) {
            return ResponseObject.errorForward("San pham da duoc ap dung dot giam gia nay", HttpStatus.BAD_REQUEST);
        }

        BigDecimal originalPrice = originalPriceRequest != null ? originalPriceRequest : productDetail.getGiaBan();
        BigDecimal salePrice = salePriceRequest != null ? salePriceRequest : calculateSalePrice(originalPrice, discount.getPhanTramGiamGia());
        if (salePrice.compareTo(BigDecimal.ZERO) < 0 || salePrice.compareTo(originalPrice) > 0) {
            return ResponseObject.errorForward("Gia sau giam khong hop le", HttpStatus.BAD_REQUEST);
        }

        DotGiamGiaChiTietSanPham discountDetail = new DotGiamGiaChiTietSanPham();
        discountDetail.setDotGiamGia(discount);
        discountDetail.setSanPhamChiTiet(productDetail);
        discountDetail.setMaDotGiamGiaChiTiet(generateDiscountDetailCode());
        discountDetail.setGiaTruocKhiGiam(originalPrice);
        discountDetail.setGiaSauKhiGiam(salePrice);
        discountDetail.setGhiChu(description);
        discountDetail.setStatus(EntityStatus.ACTIVE);
        crudDiscountRepository.save(discountDetail);

        return ResponseObject.successForward(discountDetail, "Ap dung giam gia thanh cong");
    }

    private BigDecimal calculateSalePrice(BigDecimal originalPrice, BigDecimal percentage) {
        if (originalPrice == null || percentage == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal discountValue = originalPrice.multiply(percentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return originalPrice.subtract(discountValue);
    }

    private String generateDiscountDetailCode() {
        List<String> existingCodes = crudDiscountRepository.findDetailCodesByPattern("CTDOT_%");
        return Helper.generateSequentialCode(existingCodes, "CTDOT_", 4);
    }
}
