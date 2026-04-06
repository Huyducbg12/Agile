package udpm.hn.banmaytinh.core.admin.discounts.discount.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.AdDiscountRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.AdDscountFilterRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.DiscountUpdateRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.model.request.DiscountValidateRequest;
import udpm.hn.banmaytinh.core.admin.discounts.discount.repository.AdDiscountRepossitory;
import udpm.hn.banmaytinh.core.admin.discounts.discount.repository.AdDiscountSearchRepository;
import udpm.hn.banmaytinh.core.admin.discounts.discount.service.AdDiscountService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.DotGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.notification.CampaignNotificationService;
import udpm.hn.banmaytinh.utils.Helper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdDiscountServiceImpl implements AdDiscountService {

    private final AdDiscountRepossitory discountRepository;
    private final AdDiscountSearchRepository discountSearchRepository;
    private final CampaignNotificationService campaignNotificationService;

    @Override
    public ResponseObject<?> getAllDiscounts(AdDiscountRequest request) {
        EntityStatus status = request.getDiscountStatus() == null
                ? null
                : request.getDiscountStatus() == 1 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE;
        return new ResponseObject<>(
                PageableObject.of(discountRepository.getAllDiscount(
                        Helper.createPageable(request, "createdDate"),
                        normalize(request.getDiscountName()),
                        status
                )),
                HttpStatus.OK,
                "Lay thanh cong danh sach dot giam gia"
        );
    }

    @Override
    public ResponseObject<?> creatDiscount(DiscountValidateRequest request) {
        ResponseObject<?> validation = validateDiscountInput(request, null, false);
        if (!validation.isSuccess()) {
            return validation;
        }

        DotGiamGia discount = new DotGiamGia();
        discount.setTenDotGiamGia(Helper.replaceManySpaceToOneSpace(request.getDiscountName()));
        discount.setMaDotGiamGia(request.getDiscountCode().trim().toUpperCase());
        discount.setNgayBatDau(request.getStartDate());
        discount.setNgayKetThuc(request.getEndDate());
        discount.setPhanTramGiamGia(request.getPercentage());
        discount.setGhiChu(request.getDescription());
        discount.setStatus(EntityStatus.ACTIVE);
        discount = discountRepository.save(discount);
        campaignNotificationService.notifyPromotionCreated(discount);

        return ResponseObject.successForward(discount, "Them dot giam gia thanh cong");
    }

    @Override
    public ResponseObject<?> updateDiscount(String id, DiscountUpdateRequest request) {
        DotGiamGia discount = discountRepository.findById(id).orElse(null);
        if (discount == null) {
            return ResponseObject.errorForward("Dot giam gia khong ton tai", HttpStatus.BAD_REQUEST);
        }

        ResponseObject<?> validation = validateDiscountInput(request, id, true);
        if (!validation.isSuccess()) {
            return validation;
        }

        long now = System.currentTimeMillis();
        if (discount.getNgayKetThuc() != null && toMillis(discount.getNgayKetThuc()) <= now) {
            return ResponseObject.errorForward("Dot giam gia da ket thuc, khong the cap nhat", HttpStatus.BAD_REQUEST);
        }
        if (discount.getNgayBatDau() != null && toMillis(discount.getNgayBatDau()) <= now) {
            return ResponseObject.errorForward("Dot giam gia dang dien ra, khong the cap nhat", HttpStatus.BAD_REQUEST);
        }

        discount.setTenDotGiamGia(Helper.replaceManySpaceToOneSpace(request.getDiscountName()));
        discount.setMaDotGiamGia(request.getDiscountCode().trim().toUpperCase());
        discount.setNgayBatDau(request.getStartDate());
        discount.setNgayKetThuc(request.getEndDate());
        discount.setPhanTramGiamGia(request.getPercentage());
        discount.setGhiChu(request.getDescription());
        discountRepository.save(discount);

        return ResponseObject.successForward(discount, "Cap nhat dot giam gia thanh cong");
    }

    @Override
    public ResponseObject<?> endDiscount(String id) {
        DotGiamGia discount = discountRepository.findById(id).orElse(null);
        if (discount == null || EntityStatus.INACTIVE.equals(discount.getStatus())) {
            return ResponseObject.errorForward("Dot giam gia khong ton tai", HttpStatus.NOT_FOUND);
        }

        long now = System.currentTimeMillis();
        if (discount.getNgayKetThuc() != null && toMillis(discount.getNgayKetThuc()) <= now) {
            return ResponseObject.errorForward("Dot giam gia da ket thuc", HttpStatus.BAD_REQUEST);
        }
        if (discount.getNgayBatDau() != null && toMillis(discount.getNgayBatDau()) > now) {
            return ResponseObject.errorForward("Dot giam gia chua dien ra, khong the ket thuc", HttpStatus.BAD_REQUEST);
        }

        discount.setNgayKetThuc(LocalDateTime.now());
        discountRepository.save(discount);
        return ResponseObject.successForward(discount, "Dot giam gia da duoc ket thuc som");
    }

    @Override
    public ResponseObject<?> startDiscount(String id) {
        DotGiamGia discount = discountRepository.findById(id).orElse(null);
        if (discount == null || EntityStatus.INACTIVE.equals(discount.getStatus())) {
            return ResponseObject.errorForward("Dot giam gia khong ton tai", HttpStatus.NOT_FOUND);
        }

        long now = System.currentTimeMillis();
        if (discount.getNgayKetThuc() != null && toMillis(discount.getNgayKetThuc()) <= now) {
            return ResponseObject.errorForward("Dot giam gia da ket thuc", HttpStatus.BAD_REQUEST);
        }
        if (discount.getNgayBatDau() != null
                && toMillis(discount.getNgayBatDau()) < now
                && discount.getNgayKetThuc() != null
                && toMillis(discount.getNgayKetThuc()) > now) {
            return ResponseObject.errorForward("Dot giam gia dang dien ra", HttpStatus.BAD_REQUEST);
        }

        discount.setNgayBatDau(LocalDateTime.now());
        discountRepository.save(discount);
        return ResponseObject.successForward(discount, "Dot giam gia da duoc bat dau som");
    }

    @Override
    public ResponseObject<?> deleteDiscount(String id) {
        DotGiamGia discount = discountRepository.findById(id).orElse(null);
        if (discount == null) {
            return ResponseObject.errorForward("Dot giam gia khong ton tai", HttpStatus.BAD_REQUEST);
        }

        long now = System.currentTimeMillis();
        if (discount.getNgayBatDau() != null && toMillis(discount.getNgayBatDau()) <= now) {
            return ResponseObject.errorForward("Dot giam gia da bat dau hoac da ket thuc, khong the xoa", HttpStatus.BAD_REQUEST);
        }

        discount.setStatus(EntityStatus.INACTIVE);
        discountRepository.save(discount);
        return ResponseObject.successForward(null, "Xoa mem dot giam gia thanh cong");
    }

    @Override
    public ResponseObject<?> filterDiscounts(AdDscountFilterRequest request) {
        EntityStatus status = request.getDiscountStatus() == null
                ? null
                : request.getDiscountStatus() == 1 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE;
        return ResponseObject.successForward(
                discountSearchRepository.filterDiscounts(
                        normalize(request.getDiscountName()),
                        status,
                        request.getStartDate(),
                        request.getEndDate()
                ),
                "Loc dot giam gia thanh cong"
        );
    }

    @Override
    public ResponseObject<?> updateDiscountStatus(String id) {
        DotGiamGia discount = discountRepository.findById(id).orElse(null);
        if (discount == null) {
            return ResponseObject.errorForward("Dot giam gia khong ton tai", HttpStatus.NOT_FOUND);
        }
        discount.setStatus(discount.getStatus() == EntityStatus.ACTIVE ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        discountRepository.save(discount);
        return ResponseObject.successForward(null, "Cap nhat trang thai dot giam gia thanh cong");
    }

    private ResponseObject<?> validateDiscountInput(DiscountValidateRequest request, String currentId, boolean isUpdate) {
        if (!isUpdate && discountRepository.findByMaDotGiamGia(request.getDiscountCode().trim().toUpperCase()).isPresent()) {
            return ResponseObject.errorForward("Ma dot giam gia da ton tai", HttpStatus.BAD_REQUEST);
        }
        if (isUpdate && !discountRepository.findAllByMaDotGiamGiaAndIdNot(request.getDiscountCode().trim().toUpperCase(), currentId).isEmpty()) {
            return ResponseObject.errorForward("Ma dot giam gia da ton tai", HttpStatus.BAD_REQUEST);
        }

        String normalizedName = Helper.replaceManySpaceToOneSpace(request.getDiscountName());
        if (!isUpdate && discountRepository.findByTenDotGiamGia(normalizedName).isPresent()) {
            return ResponseObject.errorForward("Ten dot giam gia da ton tai", HttpStatus.BAD_REQUEST);
        }
        if (isUpdate && !discountRepository.findAllByTenDotGiamGiaAndIdNot(normalizedName, currentId).isEmpty()) {
            return ResponseObject.errorForward("Ten dot giam gia da ton tai", HttpStatus.BAD_REQUEST);
        }

        if (request.getStartDate() == null || request.getEndDate() == null || !request.getStartDate().isBefore(request.getEndDate())) {
            return ResponseObject.errorForward("Thoi gian bat dau phai nho hon thoi gian ket thuc", HttpStatus.BAD_REQUEST);
        }

        if (!isUpdate && !request.getStartDate().isAfter(LocalDateTime.now())) {
            return ResponseObject.errorForward("Thoi gian bat dau phai lon hon thoi gian hien tai", HttpStatus.BAD_REQUEST);
        }

        if (request.getPercentage() == null
                || request.getPercentage().compareTo(BigDecimal.ZERO) <= 0
                || request.getPercentage().compareTo(BigDecimal.valueOf(100)) > 0) {
            return ResponseObject.errorForward("Phan tram giam gia phai trong khoang 0-100", HttpStatus.BAD_REQUEST);
        }

        return ResponseObject.successForward(Boolean.TRUE, "VALID");
    }

    private String normalize(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private long toMillis(LocalDateTime value) {
        return value.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}
