package udpm.hn.banmaytinh.infrastructure.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.entity.DotGiamGia;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.TargetType;
import udpm.hn.banmaytinh.infrastructure.email.EmailService;
import udpm.hn.banmaytinh.infrastructure.sms.SmsService;
import udpm.hn.banmaytinh.repository.KhachHangRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class CampaignNotificationService {

    private final KhachHangRepository khachHangRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    public void notifyVoucherCreated(PhieuGiamGia voucher, TargetType targetType, Set<String> customerIds) {
        List<KhachHang> customers = resolveCustomers(targetType, customerIds);
        for (KhachHang customer : customers) {
            if (customer == null || customer.getStatus() != EntityStatus.ACTIVE) {
                continue;
            }
            emailService.sendVoucherCreatedEmail(
                    customer.getEmail(),
                    customer.getTenKhachHang(),
                    voucher.getMaPhieuGiamGia(),
                    voucher.getTenPhieu(),
                    voucher.getNgayBatDau(),
                    voucher.getNgayKetThuc()
            );
            smsService.sendVoucherSms(
                    customer.getSdt(),
                    customer.getTenKhachHang(),
                    voucher.getMaPhieuGiamGia(),
                    voucher.getTenPhieu(),
                    voucher.getNgayKetThuc()
            );
        }
        log.info("Da xu ly thong bao voucher {} cho {} khach hang", voucher.getMaPhieuGiamGia(), customers.size());
    }

    public void notifyPromotionCreated(DotGiamGia discount) {
        List<KhachHang> customers = khachHangRepository.findAllByStatus(EntityStatus.ACTIVE);
        for (KhachHang customer : customers) {
            emailService.sendPromotionCreatedEmail(
                    customer.getEmail(),
                    customer.getTenKhachHang(),
                    discount.getMaDotGiamGia(),
                    discount.getTenDotGiamGia(),
                    discount.getNgayBatDau(),
                    discount.getNgayKetThuc()
            );
            smsService.sendPromotionSms(
                    customer.getSdt(),
                    customer.getTenKhachHang(),
                    discount.getTenDotGiamGia(),
                    discount.getNgayBatDau(),
                    discount.getNgayKetThuc()
            );
        }
        log.info("Da xu ly thong bao dot giam gia {} cho {} khach hang", discount.getMaDotGiamGia(), customers.size());
    }

    private List<KhachHang> resolveCustomers(TargetType targetType, Set<String> customerIds) {
        if (targetType == TargetType.ALL_CUSTOMERS) {
            return khachHangRepository.findAllByStatus(EntityStatus.ACTIVE);
        }

        if (customerIds == null || customerIds.isEmpty()) {
            return List.of();
        }

        Set<String> uniqueIds = new LinkedHashSet<>(customerIds);
        return khachHangRepository.findAllById(uniqueIds).stream()
                .filter(customer -> customer.getStatus() == EntityStatus.ACTIVE)
                .toList();
    }
}
