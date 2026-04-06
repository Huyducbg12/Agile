package udpm.hn.banmaytinh.core.admin.customer.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.admin.customer.model.request.CustomerCreateUpdateRequest;
import udpm.hn.banmaytinh.core.admin.customer.model.request.CustomerRequest;
import udpm.hn.banmaytinh.core.admin.customer.repository.ADCustomerRepository;
import udpm.hn.banmaytinh.core.admin.customer.service.ADCustomerService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.entity.PhanQuyen;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.RoleConstant;
import udpm.hn.banmaytinh.infrastructure.email.EmailService;
import udpm.hn.banmaytinh.infrastructure.security.PasswordUtils;
import udpm.hn.banmaytinh.infrastructure.sms.SmsService;
import udpm.hn.banmaytinh.repository.AuthSessionRepository;
import udpm.hn.banmaytinh.repository.PhanQuyenRepository;
import udpm.hn.banmaytinh.repository.TaiKhoanRepository;
import udpm.hn.banmaytinh.utils.Helper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ADCustomerServiceImpl implements ADCustomerService {

    private static final Object CUSTOMER_CREATE_LOCK = new Object();

    private final ADCustomerRepository customerRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final PhanQuyenRepository phanQuyenRepository;
    private final AuthSessionRepository authSessionRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    @Override
    public ResponseObject<?> getAllCustomers(CustomerRequest request) {
        normalizeRequest(request);
        EntityStatus status = null;
        if (request.getCustomerStatus() != null) {
            status = request.getCustomerStatus() == 1 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE;
        }
        Page<KhachHang> customerPage = customerRepository.getAllCustomers(
                Helper.createPageableWithoutSort(request),
                request.getKeyword(),
                status,
                request.getCustomerGender()
        );

        List<Map<String, Object>> responseData = new ArrayList<>();
        customerPage.getContent().forEach(customer -> responseData.add(buildCustomerResponse(customer)));

        Page<Map<String, Object>> serializedPage = new PageImpl<>(
                responseData,
                customerPage.getPageable(),
                customerPage.getTotalElements()
        );

        return new ResponseObject<>(
                PageableObject.of(serializedPage),
                HttpStatus.OK,
                "Lay thanh cong danh sach khach hang"
        );
    }

    @Override
    @Transactional
    public ResponseObject<?> createCustomer(CustomerCreateUpdateRequest request) {
        synchronized (CUSTOMER_CREATE_LOCK) {
            normalizeRequest(request);

            List<KhachHang> customersByPhone = customerRepository.findByExactPhone(request.getCustomerPhone());
            if (!customersByPhone.isEmpty()) {
                return ResponseObject.errorForward("So dien thoai da ton tai", HttpStatus.BAD_REQUEST);
            }

            if (request.getCustomerEmail() != null && !request.getCustomerEmail().isBlank()) {
                List<KhachHang> customersByEmail = customerRepository.findByEmail(request.getCustomerEmail());
                if (!customersByEmail.isEmpty()) {
                    return ResponseObject.errorForward("Email da ton tai", HttpStatus.BAD_REQUEST);
                }
            }

            AccountCreationResult accountCreationResult = resolveOrCreateAccount(request);
            if (accountCreationResult == null || accountCreationResult.account() == null) {
                return ResponseObject.errorForward("Khong the tao tai khoan khach hang", HttpStatus.BAD_REQUEST);
            }

            KhachHang khachHang = new KhachHang();
            khachHang.setTaiKhoan(accountCreationResult.account());
            khachHang.setMaKhachHang(generateUniqueCustomerCode());
            mapRequestToCustomer(request, khachHang);
            khachHang.setStatus(EntityStatus.ACTIVE);

            customerRepository.save(khachHang);

            sendNewCustomerNotificationsSafely(khachHang, accountCreationResult.rawPassword());

            Map<String, Object> responseData = buildCustomerResponse(khachHang);
            return ResponseObject.successForward(responseData, "Them khach hang thanh cong");
        }
    }

    @Override
    @Transactional
    public ResponseObject<?> updateCustomer(String id, CustomerCreateUpdateRequest request) {
        KhachHang khachHang = customerRepository.findById(id).orElse(null);
        if (khachHang == null) {
            return ResponseObject.errorForward("Khong tim thay khach hang", HttpStatus.NOT_FOUND);
        }

        normalizeRequest(request);

        List<KhachHang> customersByPhone = customerRepository.findByExactPhone(request.getCustomerPhone());
        if (!customersByPhone.isEmpty() && customersByPhone.stream().anyMatch(item -> !item.getId().equals(id))) {
            return ResponseObject.errorForward("So dien thoai da ton tai", HttpStatus.BAD_REQUEST);
        }

        if (request.getCustomerEmail() != null && !request.getCustomerEmail().isBlank()) {
            List<KhachHang> customersByEmail = customerRepository.findByEmail(request.getCustomerEmail());
            if (!customersByEmail.isEmpty() && customersByEmail.stream().anyMatch(item -> !item.getId().equals(id))) {
                return ResponseObject.errorForward("Email da ton tai", HttpStatus.BAD_REQUEST);
            }
        }

        if (request.getCustomerIdAccount() != null && !request.getCustomerIdAccount().isBlank()) {
            TaiKhoan taiKhoan = taiKhoanRepository.findById(request.getCustomerIdAccount()).orElse(null);
            if (taiKhoan == null) {
                return ResponseObject.errorForward("Tai khoan khong ton tai", HttpStatus.BAD_REQUEST);
            }
            khachHang.setTaiKhoan(taiKhoan);
        }

        mapRequestToCustomer(request, khachHang);
        if (request.getCustomerStatus() != null) {
            khachHang.setStatus(request.getCustomerStatus() == 1 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE);
        }

        customerRepository.save(khachHang);
        return ResponseObject.successForward(buildCustomerResponse(khachHang), "Cap nhat khach hang thanh cong");
    }

    @Override
    public ResponseObject<?> deleteCustomer(String id) {
        KhachHang khachHang = customerRepository.findById(id).orElse(null);
        if (khachHang == null) {
            return ResponseObject.errorForward("Khong tim thay khach hang", HttpStatus.NOT_FOUND);
        }

        khachHang.setStatus(EntityStatus.INACTIVE);
        customerRepository.save(khachHang);
        return ResponseObject.successForward(null, "Xoa mem khach hang thanh cong");
    }

    @Override
    public ResponseObject<?> getCustomerById(String id) {
        return customerRepository.findById(id)
                .map(customer -> ResponseObject.successForward(buildCustomerResponse(customer), "Lay thong tin khach hang thanh cong"))
                .orElse(ResponseObject.errorForward("Khong tim thay khach hang", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public ResponseObject<?> resetPassword(String id) {
        KhachHang khachHang = customerRepository.findById(id).orElse(null);
        if (khachHang == null || khachHang.getTaiKhoan() == null) {
            return ResponseObject.errorForward("Khong tim thay tai khoan khach hang", HttpStatus.NOT_FOUND);
        }

        String rawPassword = Helper.generateRandomPassword(8);
        khachHang.getTaiKhoan().setMatKhau(PasswordUtils.hashPassword(rawPassword));
        taiKhoanRepository.save(khachHang.getTaiKhoan());

        revokeSessions(khachHang.getTaiKhoan().getId());

        sendResetPasswordNotificationsSafely(khachHang, rawPassword);

        Map<String, Object> response = new HashMap<>();
        response.put("customerId", khachHang.getId());
        response.put("username", khachHang.getTaiKhoan().getTenTaiKhoan());
        response.put("temporaryPassword", rawPassword);
        return ResponseObject.successForward(response, "Dat lai mat khau khach hang thanh cong");
    }

    private AccountCreationResult resolveOrCreateAccount(CustomerCreateUpdateRequest request) {
        if (request.getCustomerIdAccount() != null && !request.getCustomerIdAccount().isBlank()) {
            TaiKhoan taiKhoan = taiKhoanRepository.findById(request.getCustomerIdAccount()).orElse(null);
            return taiKhoan == null ? null : new AccountCreationResult(taiKhoan, null);
        }

        String username = request.getCustomerPhone();
        Optional<TaiKhoan> optionalTaiKhoan = taiKhoanRepository.findByTenTaiKhoan(username);
        if (optionalTaiKhoan.isPresent()) {
            return new AccountCreationResult(optionalTaiKhoan.get(), null);
        }

        PhanQuyen phanQuyen = phanQuyenRepository.findByMaPhanQuyen(RoleConstant.KHACH_HANG.name()).orElse(null);
        if (phanQuyen == null) {
            return null;
        }

        String rawPassword = Helper.generateRandomPassword(8);
        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setMaTaiKhoan(generateUniqueAccountCode());
        taiKhoan.setTenTaiKhoan(username);
        taiKhoan.setMatKhau(PasswordUtils.hashPassword(rawPassword));
        taiKhoan.setPhanQuyen(phanQuyen);
        taiKhoan.setStatus(EntityStatus.ACTIVE);
        return new AccountCreationResult(taiKhoanRepository.save(taiKhoan), rawPassword);
    }

    private void mapRequestToCustomer(CustomerCreateUpdateRequest request, KhachHang khachHang) {
        khachHang.setTenKhachHang(request.getCustomerName());
        khachHang.setSdt(request.getCustomerPhone());
        khachHang.setEmail(request.getCustomerEmail());
        khachHang.setHinhAnh(request.getCustomerAvatar());
        khachHang.setNgaySinh(request.getCustomerBirthday());
        khachHang.setGioiTinh(request.getCustomerGender());
        khachHang.setGhiChu(request.getCustomerDescription());
    }

    private Map<String, Object> buildCustomerResponse(KhachHang khachHang) {
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("id", khachHang.getId());
        responseData.put("customerCode", khachHang.getMaKhachHang());
        responseData.put("customerName", khachHang.getTenKhachHang());
        responseData.put("customerPhone", khachHang.getSdt());
        responseData.put("customerEmail", khachHang.getEmail());
        responseData.put("customerGender", khachHang.getGioiTinh());
        responseData.put("customerBirthday", khachHang.getNgaySinh());
        responseData.put("customerAvatar", khachHang.getHinhAnh());
        responseData.put("customerDescription", khachHang.getGhiChu());
        responseData.put("customerStatus", khachHang.getStatus() == EntityStatus.ACTIVE ? 1 : 0);
        responseData.put("customerCreatedDate", khachHang.getCreatedDate());
        return responseData;
    }

    private void sendNewCustomerNotificationsSafely(KhachHang khachHang, String rawPassword) {
        if (khachHang.getTaiKhoan() == null || rawPassword == null) {
            return;
        }

        try {
            if (khachHang.getEmail() != null && !khachHang.getEmail().isBlank()) {
                emailService.sendNewCustomerEmail(
                        khachHang.getEmail(),
                        khachHang.getTenKhachHang(),
                        khachHang.getMaKhachHang(),
                        khachHang.getTaiKhoan().getTenTaiKhoan(),
                        rawPassword
                );
            }
        } catch (Exception exception) {
            log.warn("Khong the gui email tao moi khach hang {}: {}", khachHang.getId(), exception.getMessage());
        }

        try {
            if (khachHang.getSdt() != null && !khachHang.getSdt().isBlank()) {
                smsService.sendNewCustomerSms(
                        khachHang.getSdt(),
                        khachHang.getTenKhachHang(),
                        khachHang.getTaiKhoan().getTenTaiKhoan(),
                        rawPassword
                );
            }
        } catch (Exception exception) {
            log.warn("Khong the gui SMS tao moi khach hang {}: {}", khachHang.getId(), exception.getMessage());
        }
    }

    private void sendResetPasswordNotificationsSafely(KhachHang khachHang, String rawPassword) {
        try {
            if (khachHang.getEmail() != null && !khachHang.getEmail().isBlank()) {
                emailService.sendResetPasswordEmail(
                        khachHang.getEmail(),
                        khachHang.getTenKhachHang(),
                        khachHang.getTaiKhoan().getTenTaiKhoan(),
                        rawPassword
                );
            }
        } catch (Exception exception) {
            log.warn("Khong the gui email dat lai mat khau cho khach hang {}: {}", khachHang.getId(), exception.getMessage());
        }

        try {
            if (khachHang.getSdt() != null && !khachHang.getSdt().isBlank()) {
                smsService.sendResetPasswordSms(
                        khachHang.getSdt(),
                        khachHang.getTenKhachHang(),
                        khachHang.getTaiKhoan().getTenTaiKhoan(),
                        rawPassword
                );
            }
        } catch (Exception exception) {
            log.warn("Khong the gui SMS dat lai mat khau cho khach hang {}: {}", khachHang.getId(), exception.getMessage());
        }
    }

    private String generateCustomerCode() {
        List<String> existingCodes = customerRepository.findCustomerCodesByPattern("KH_%");
        return Helper.generateSequentialCode(existingCodes, "KH_", 4);
    }

    private String generateUniqueCustomerCode() {
        String candidate = generateCustomerCode();
        while (customerRepository.findByMaKhachHang(candidate).isPresent()) {
            candidate = incrementCode(candidate);
        }
        return candidate;
    }

    private String generateAccountCode() {
        List<String> existingCodes = taiKhoanRepository.findAll().stream()
                .map(TaiKhoan::getMaTaiKhoan)
                .toList();
        return Helper.generateSequentialCode(existingCodes, "TK_", 4);
    }

    private String generateUniqueAccountCode() {
        String candidate = generateAccountCode();
        while (taiKhoanRepository.findByMaTaiKhoan(candidate).isPresent()) {
            candidate = incrementCode(candidate);
        }
        return candidate;
    }

    private void normalizeRequest(CustomerCreateUpdateRequest request) {
        if (request == null) {
            return;
        }
        request.setCustomerName(normalizeHumanText(request.getCustomerName()));
        request.setCustomerPhone(normalizeDigits(request.getCustomerPhone()));
        request.setCustomerEmail(normalizeEmail(request.getCustomerEmail()));
        request.setCustomerAvatar(normalizeNullableText(request.getCustomerAvatar()));
        request.setCustomerDescription(normalizeNullableText(request.getCustomerDescription()));
        request.setCustomerIdAccount(normalizeNullableText(request.getCustomerIdAccount()));
        request.setCustomerGender(normalizeNullableText(request.getCustomerGender()));
    }

    private void normalizeRequest(CustomerRequest request) {
        if (request == null) {
            return;
        }
        request.setKeyword(normalizeNullableText(request.getKeyword()));
        request.setCustomerGender(normalizeNullableText(request.getCustomerGender()));
    }

    private String normalizeHumanText(String value) {
        return isBlank(value) ? "" : Helper.replaceManySpaceToOneSpace(value);
    }

    private String normalizeNullableText(String value) {
        return isBlank(value) ? null : Helper.replaceManySpaceToOneSpace(value);
    }

    private String normalizeEmail(String value) {
        return isBlank(value) ? null : value.trim().toLowerCase();
    }

    private String normalizeDigits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private String incrementCode(String code) {
        if (isBlank(code)) {
            return code;
        }
        int splitIndex = code.length() - 1;
        while (splitIndex >= 0 && Character.isDigit(code.charAt(splitIndex))) {
            splitIndex--;
        }
        String prefix = code.substring(0, splitIndex + 1);
        String suffix = code.substring(splitIndex + 1);
        if (suffix.isEmpty()) {
            return code + "1";
        }
        int nextNumber = Integer.parseInt(suffix) + 1;
        return prefix + String.format("%0" + suffix.length() + "d", nextNumber);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void revokeSessions(String accountId) {
        LocalDateTime now = LocalDateTime.now();
        authSessionRepository.findAllByTaiKhoan_IdAndStatus(accountId, EntityStatus.ACTIVE).forEach(session -> {
            session.setRevokedAt(now);
            session.setStatus(EntityStatus.INACTIVE);
            authSessionRepository.save(session);
        });
    }

    private static final class AccountCreationResult {

        private final TaiKhoan account;

        private final String rawPassword;

        private AccountCreationResult(TaiKhoan account, String rawPassword) {
            this.account = account;
            this.rawPassword = rawPassword;
        }

        private TaiKhoan account() {
            return account;
        }

        private String rawPassword() {
            return rawPassword;
        }
    }
}
