package udpm.hn.banmaytinh.core.admin.voucher.voucher.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.admin.customer.repository.ADCustomerRepository;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request.AdVoucherCreateUpdateRequest;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.model.request.AdVoucherRequest;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.repository.AdVoucherRepository;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.service.AdVoucherService;
import udpm.hn.banmaytinh.core.admin.voucher.voucherudetail.repository.AdVoucherDetailRepository;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.entity.PhieuGiamGiaChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.TargetType;
import udpm.hn.banmaytinh.infrastructure.constant.TypeVoucher;
import udpm.hn.banmaytinh.infrastructure.notification.CampaignNotificationService;
import udpm.hn.banmaytinh.utils.Helper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class AdVoucherServiceImpl implements AdVoucherService {

    private final AdVoucherRepository voucherRepository;
    private final ADCustomerRepository customerRepository;
    private final AdVoucherDetailRepository voucherDetailRepository;
    private final CampaignNotificationService campaignNotificationService;

    @Override
    public ResponseObject<?> getVouchers(AdVoucherRequest request) {
        EntityStatus status = request.getStatus() == null
                ? null
                : request.getStatus() == 1 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE;

        return ResponseObject.successForward(
                PageableObject.of(voucherRepository.getVouchers(
                        Helper.createPageable(request, "createdDate"),
                        normalize(request.getQ()),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getTypeVoucher() == null ? null : request.getTypeVoucher().name(),
                        status,
                        request.getTargetType() == null ? null : request.getTargetType().name(),
                        normalize(request.getPeriod()),
                        request.getNow() == null ? LocalDateTime.now() : request.getNow()
                )),
                "Lay danh sach voucher thanh cong"
        );
    }

    @Override
    public ResponseObject<?> getVoucherById(String id) {
        return voucherRepository.getVoucherById(id)
                .map(res -> ResponseObject.successForward(res, "Lay chi tiet voucher thanh cong"))
                .orElse(ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND));
    }

    @Override
    public ResponseObject<?> changeStatusVoucherToStart(String id) {
        PhieuGiamGia voucher = voucherRepository.findById(id).orElse(null);
        if (voucher == null) {
            return ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND);
        }
        voucher.setNgayBatDau(LocalDateTime.now());
        voucher.setStatus(EntityStatus.ACTIVE);
        voucherRepository.save(voucher);
        return ResponseObject.successForward(null, "Kich hoat voucher thanh cong");
    }

    @Override
    public ResponseObject<?> changeStatusVoucherToEnd(String id) {
        PhieuGiamGia voucher = voucherRepository.findById(id).orElse(null);
        if (voucher == null) {
            return ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND);
        }
        voucher.setNgayKetThuc(LocalDateTime.now());
        voucherRepository.save(voucher);
        return ResponseObject.successForward(null, "Ket thuc voucher thanh cong");
    }

    @Override
    public ResponseObject<?> changeStatusVoucher(String id) {
        PhieuGiamGia voucher = voucherRepository.findById(id).orElse(null);
        if (voucher == null) {
            return ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND);
        }
        voucher.setStatus(voucher.getStatus() == EntityStatus.ACTIVE ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        voucherRepository.save(voucher);
        return ResponseObject.successForward(null, "Cap nhat trang thai voucher thanh cong");
    }

    @Override
    public ResponseObject<?> create(AdVoucherCreateUpdateRequest request) {
        ResponseObject<?> validation = validateVoucherRequest(request, null);
        if (!validation.isSuccess()) {
            return validation;
        }

        PhieuGiamGia voucher = new PhieuGiamGia();
        voucher.setMaPhieuGiamGia(generateVoucherCode());
        mapRequestToVoucher(request, voucher);
        voucher.setStatus(request.getStartDate().isAfter(LocalDateTime.now()) ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        voucher = voucherRepository.save(voucher);

        syncVoucherCustomers(voucher, request);
        campaignNotificationService.notifyVoucherCreated(voucher, request.getTargetType(), request.getCustomerIds());
        return ResponseObject.successForward(voucherRepository.getVoucherById(voucher.getId()).orElse(null), "Them moi voucher thanh cong");
    }

    @Override
    public ResponseObject<?> update(String id, AdVoucherCreateUpdateRequest request) {
        PhieuGiamGia voucher = voucherRepository.findById(id).orElse(null);
        if (voucher == null) {
            return ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND);
        }

        ResponseObject<?> validation = validateVoucherRequest(request, id);
        if (!validation.isSuccess()) {
            return validation;
        }

        mapRequestToVoucher(request, voucher);
        voucherRepository.save(voucher);
        syncVoucherCustomers(voucher, request);
        return ResponseObject.successForward(voucherRepository.getVoucherById(id).orElse(null), "Cap nhat voucher thanh cong");
    }

    @Override
    public ResponseObject<?> deleteById(String id) {
        PhieuGiamGia voucher = voucherRepository.findById(id).orElse(null);
        if (voucher == null) {
            return ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND);
        }
        voucher.setStatus(EntityStatus.INACTIVE);
        voucherRepository.save(voucher);
        return ResponseObject.successForward(null, "Xoa mem voucher thanh cong");
    }

    @Override
    public ResponseObject<?> deleteAllByIds(List<String> ids) {
        for (String id : ids) {
            PhieuGiamGia voucher = voucherRepository.findById(id).orElse(null);
            if (voucher != null) {
                voucher.setStatus(EntityStatus.INACTIVE);
                voucherRepository.save(voucher);
            }
        }
        return ResponseObject.successForward(null, "Xoa mem voucher thanh cong");
    }

    @Override
    public ResponseObject<?> getCustomersOfVoucher(String voucherId, boolean onlyUsed, Pageable pageable) {
        PhieuGiamGia voucher = voucherRepository.findById(voucherId).orElse(null);
        if (voucher == null) {
            return ResponseObject.errorForward("Khong tim thay voucher", HttpStatus.NOT_FOUND);
        }
        Page<?> page = onlyUsed
                ? voucherRepository.findUsedCustomersByVoucherCode(voucher.getMaPhieuGiamGia(), pageable)
                : voucherRepository.findAssignedCustomersByVoucherId(voucherId, pageable);
        return ResponseObject.successForward(PageableObject.of(page), "Lay danh sach khach hang thanh cong");
    }

    private ResponseObject<?> validateVoucherRequest(AdVoucherCreateUpdateRequest request, String currentId) {
        if (request.getStartDate().isAfter(request.getEndDate()) || request.getStartDate().isEqual(request.getEndDate())) {
            return ResponseObject.errorForward("Ngay bat dau phai nho hon ngay ket thuc", HttpStatus.BAD_REQUEST);
        }

        if (request.getTypeVoucher() == TypeVoucher.PERCENT
                && request.getDiscountValue().compareTo(BigDecimal.ZERO) > 0
                && request.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
            return ResponseObject.errorForward("Phan tram giam gia phai trong khoang 0-100", HttpStatus.BAD_REQUEST);
        }

        PhieuGiamGia existed = voucherRepository.findByTenPhieu(request.getName()).orElse(null);
        if (existed != null && (currentId == null || !existed.getId().equals(currentId))) {
            return ResponseObject.errorForward("Ten voucher da ton tai", HttpStatus.BAD_REQUEST);
        }

        if (request.getTargetType() == TargetType.INDIVIDUAL
                && (request.getCustomerIds() == null || request.getCustomerIds().isEmpty())) {
            return ResponseObject.errorForward("Danh sach khach hang ap dung khong duoc trong", HttpStatus.BAD_REQUEST);
        }

        return ResponseObject.successForward(Boolean.TRUE, "VALID");
    }

    private void mapRequestToVoucher(AdVoucherCreateUpdateRequest request, PhieuGiamGia voucher) {
        voucher.setTenPhieu(Helper.replaceManySpaceToOneSpace(request.getName()));
        voucher.setLoaiPhieu(request.getTypeVoucher().name());
        voucher.setPhanTramGiamGia(request.getTypeVoucher() == TypeVoucher.PERCENT ? request.getDiscountValue() : null);
        voucher.setSoTienGiam(request.getTypeVoucher() == TypeVoucher.FIXED_AMOUNT ? request.getDiscountValue() : null);
        voucher.setGiamToiDa(request.getMaxValue());
        voucher.setNgayBatDau(request.getStartDate());
        voucher.setNgayKetThuc(request.getEndDate());
        voucher.setGhiChu(request.getNote());
    }

    private void syncVoucherCustomers(PhieuGiamGia voucher, AdVoucherCreateUpdateRequest request) {
        if (request.getTargetType() == TargetType.ALL_CUSTOMERS) {
            voucherDetailRepository.deleteByPhieuGiamGia(voucher);
            return;
        }

        Set<String> customerIds = new LinkedHashSet<>(request.getCustomerIds());
        List<PhieuGiamGiaChiTiet> currentDetails = voucherDetailRepository.findAllByPhieuGiamGia(voucher);
        List<PhieuGiamGiaChiTiet> removedDetails = currentDetails.stream()
                .filter(detail -> detail.getKhachHang() != null && !customerIds.contains(detail.getKhachHang().getId()))
                .toList();
        if (!removedDetails.isEmpty()) {
            voucherDetailRepository.deleteAll(removedDetails);
        }

        List<PhieuGiamGiaChiTiet> newDetails = new ArrayList<>();
        for (String customerId : customerIds) {
            if (voucherDetailRepository.findByPhieuGiamGia_IdAndKhachHang_Id(voucher.getId(), customerId).isPresent()) {
                continue;
            }
            KhachHang customer = customerRepository.findById(customerId).orElse(null);
            if (customer == null) {
                continue;
            }
            PhieuGiamGiaChiTiet detail = new PhieuGiamGiaChiTiet();
            detail.setPhieuGiamGia(voucher);
            detail.setKhachHang(customer);
            detail.setMaPhieuGiamGiaChiTiet(generateVoucherDetailCode());
            detail.setSoLuotSuDung(0);
            detail.setGhiChu("Voucher cap cho khach hang " + customer.getMaKhachHang());
            detail.setStatus(EntityStatus.ACTIVE);
            newDetails.add(detail);
        }

        if (!newDetails.isEmpty()) {
            voucherDetailRepository.saveAll(newDetails);
        }
    }

    private String generateVoucherCode() {
        List<String> existingCodes = voucherRepository.findVoucherCodesByPattern("PGG_%");
        return Helper.generateSequentialCode(existingCodes, "PGG_", 4);
    }

    private String generateVoucherDetailCode() {
        List<String> existingCodes = voucherDetailRepository.findDetailCodesByPattern("PGGCT_%");
        return Helper.generateSequentialCode(existingCodes, "PGGCT_", 4);
    }

    private String normalize(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
