package udpm.hn.banmaytinh.core.admin.staff.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import udpm.hn.banmaytinh.core.admin.staff.model.request.ADCreateStaff;
import udpm.hn.banmaytinh.core.admin.staff.model.request.ADStaffRequest;
import udpm.hn.banmaytinh.core.admin.staff.repository.ADStaffRepository;
import udpm.hn.banmaytinh.core.admin.staff.service.ADStaffService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.DiaChi;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.entity.PhanQuyen;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.RoleConstant;
import udpm.hn.banmaytinh.infrastructure.email.EmailService;
import udpm.hn.banmaytinh.infrastructure.security.PasswordUtils;
import udpm.hn.banmaytinh.infrastructure.sms.SmsService;
import udpm.hn.banmaytinh.repository.AuthSessionRepository;
import udpm.hn.banmaytinh.repository.DiaChiRepository;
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
public class ADStaffServiceImpl implements ADStaffService {

    private static final Object STAFF_CREATE_LOCK = new Object();

    private final ADStaffRepository staffRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final PhanQuyenRepository phanQuyenRepository;
    private final DiaChiRepository diaChiRepository;
    private final AuthSessionRepository authSessionRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    @Override
    public ResponseObject<?> getAllStaff(ADStaffRequest request) {
        EntityStatus status = null;
        if (request.getStatus() != null) {
            status = request.getStatus() == 1 ? EntityStatus.ACTIVE : EntityStatus.INACTIVE;
        }
        Page<NhanVien> staffPage = staffRepository.getAllStaff(
                Helper.createPageableWithoutSort(request),
                normalize(request.getName()),
                normalize(request.getKey()),
                status,
                normalize(request.getRole())
        );

        List<Map<String, Object>> responseData = new ArrayList<>();
        staffPage.getContent().forEach(staff -> responseData.add(buildStaffResponse(staff)));

        Page<Map<String, Object>> serializedPage = new PageImpl<>(
                responseData,
                staffPage.getPageable(),
                staffPage.getTotalElements()
        );

        return new ResponseObject<>(
                PageableObject.of(serializedPage),
                HttpStatus.OK,
                "Lay thanh cong danh sach nhan vien"
        );
    }

    @Override
    @Transactional
    public ResponseObject<?> createStaff(ADCreateStaff request) {
        synchronized (STAFF_CREATE_LOCK) {
            normalizeRequest(request);

            if (staffRepository.findBySoDienThoai(request.getPhone()).isPresent()) {
                return ResponseObject.errorForward("So dien thoai da ton tai", HttpStatus.BAD_REQUEST);
            }
            if (staffRepository.findByEmail(request.getEmail()).isPresent()) {
                return ResponseObject.errorForward("Email da ton tai", HttpStatus.BAD_REQUEST);
            }
            if (staffRepository.findByCccd(request.getCitizenIdentifyCard()).isPresent()) {
                return ResponseObject.errorForward("CCCD da ton tai", HttpStatus.BAD_REQUEST);
            }

            PhanQuyen phanQuyen = phanQuyenRepository.findByMaPhanQuyen(request.getRole()).orElse(null);
            if (phanQuyen == null) {
                return ResponseObject.errorForward("Vai tro khong ton tai", HttpStatus.BAD_REQUEST);
            }

            String username = generateUsername(request.getFullName());
            String password = Helper.generateRandomPassword(8);
            String staffCode = generateUniqueStaffCode(request.getRole());

            TaiKhoan taiKhoan = new TaiKhoan();
            taiKhoan.setMaTaiKhoan(generateUniqueAccountCode());
            taiKhoan.setTenTaiKhoan(username);
            taiKhoan.setMatKhau(PasswordUtils.hashPassword(password));
            taiKhoan.setPhanQuyen(phanQuyen);
            taiKhoan.setStatus(EntityStatus.ACTIVE);
            taiKhoan = taiKhoanRepository.save(taiKhoan);

            NhanVien nhanVien = new NhanVien();
            nhanVien.setTaiKhoan(taiKhoan);
            nhanVien.setMaNhanVien(staffCode);
            nhanVien.setTenNhanVien(request.getFullName());
            nhanVien.setCccd(request.getCitizenIdentifyCard());
            nhanVien.setNgaySinh(request.getBirthday());
            nhanVien.setQueQuan(request.getHometown());
            nhanVien.setGioiTinh(request.getGender());
            nhanVien.setEmail(request.getEmail());
            nhanVien.setChucVu(phanQuyen.getQuyenHan());
            nhanVien.setTaiKhoanText(username);
            nhanVien.setMatKhauText(password);
            nhanVien.setAnhNhanVien(request.getAvatarUrl());
            nhanVien.setSoDienThoai(request.getPhone());
            nhanVien.setStatus(EntityStatus.ACTIVE);
            nhanVien = staffRepository.save(nhanVien);

            saveOrUpdateAddress(nhanVien, request);
            sendNewStaffNotificationsSafely(request, staffCode, username, password);

            return ResponseObject.successForward(buildStaffResponse(nhanVien), "Them nhan vien thanh cong");
        }
    }

    @Override
    @Transactional
    public ResponseObject<?> updateStaff(String id, ADCreateStaff request) {
        NhanVien nhanVien = staffRepository.findById(id).orElse(null);
        if (nhanVien == null) {
            return ResponseObject.errorForward("Khong tim thay nhan vien", HttpStatus.NOT_FOUND);
        }

        normalizeRequest(request);

        Optional<NhanVien> byPhone = staffRepository.findBySoDienThoai(request.getPhone());
        if (byPhone.isPresent() && !byPhone.get().getId().equals(id)) {
            return ResponseObject.errorForward("So dien thoai da ton tai", HttpStatus.BAD_REQUEST);
        }

        Optional<NhanVien> byEmail = staffRepository.findByEmail(request.getEmail());
        if (byEmail.isPresent() && !byEmail.get().getId().equals(id)) {
            return ResponseObject.errorForward("Email da ton tai", HttpStatus.BAD_REQUEST);
        }

        Optional<NhanVien> byCccd = staffRepository.findByCccd(request.getCitizenIdentifyCard());
        if (byCccd.isPresent() && !byCccd.get().getId().equals(id)) {
            return ResponseObject.errorForward("CCCD da ton tai", HttpStatus.BAD_REQUEST);
        }

        PhanQuyen phanQuyen = phanQuyenRepository.findByMaPhanQuyen(request.getRole()).orElse(null);
        if (phanQuyen == null) {
            return ResponseObject.errorForward("Vai tro khong ton tai", HttpStatus.BAD_REQUEST);
        }

        if (nhanVien.getTaiKhoan() != null) {
            nhanVien.getTaiKhoan().setPhanQuyen(phanQuyen);
            taiKhoanRepository.save(nhanVien.getTaiKhoan());
        }

        nhanVien.setTenNhanVien(request.getFullName());
        nhanVien.setCccd(request.getCitizenIdentifyCard());
        nhanVien.setNgaySinh(request.getBirthday());
        nhanVien.setQueQuan(request.getHometown());
        nhanVien.setGioiTinh(request.getGender());
        nhanVien.setEmail(request.getEmail());
        nhanVien.setChucVu(phanQuyen.getQuyenHan());
        nhanVien.setAnhNhanVien(request.getAvatarUrl());
        nhanVien.setSoDienThoai(request.getPhone());
        staffRepository.save(nhanVien);

        saveOrUpdateAddress(nhanVien, request);
        return ResponseObject.successForward(buildStaffResponse(nhanVien), "Cap nhat nhan vien thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> changeStatusStaff(String id) {
        NhanVien nhanVien = staffRepository.findById(id).orElse(null);
        if (nhanVien == null) {
            return ResponseObject.errorForward("Nhan vien khong ton tai", HttpStatus.BAD_REQUEST);
        }

        nhanVien.setStatus(nhanVien.getStatus() == EntityStatus.ACTIVE ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        staffRepository.save(nhanVien);
        return ResponseObject.successForward(null, "Cap nhat trang thai thanh cong");
    }

    @Override
    public ResponseObject<?> getStaffById(String id) {
        return staffRepository.findById(id)
                .map(staff -> ResponseObject.successForward(buildStaffResponse(staff), "Lay thong tin nhan vien thanh cong"))
                .orElse(ResponseObject.errorForward("Khong tim thay nhan vien", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public ResponseObject<?> resetPassword(String id) {
        NhanVien nhanVien = staffRepository.findById(id).orElse(null);
        if (nhanVien == null || nhanVien.getTaiKhoan() == null) {
            return ResponseObject.errorForward("Khong tim thay tai khoan nhan vien", HttpStatus.NOT_FOUND);
        }

        String rawPassword = Helper.generateRandomPassword(8);
        nhanVien.getTaiKhoan().setMatKhau(PasswordUtils.hashPassword(rawPassword));
        nhanVien.setMatKhauText(rawPassword);
        taiKhoanRepository.save(nhanVien.getTaiKhoan());
        staffRepository.save(nhanVien);

        revokeSessions(nhanVien.getTaiKhoan().getId());

        sendResetPasswordNotificationsSafely(nhanVien, rawPassword);

        Map<String, Object> response = new HashMap<>();
        response.put("staffId", nhanVien.getId());
        response.put("username", nhanVien.getTaiKhoan().getTenTaiKhoan());
        response.put("temporaryPassword", rawPassword);
        return ResponseObject.successForward(response, "Dat lai mat khau nhan vien thanh cong");
    }

    private void saveOrUpdateAddress(NhanVien nhanVien, ADCreateStaff request) {
        if (isBlank(request.getProvinceCity()) && isBlank(request.getWard()) && isBlank(request.getDetailAddress())) {
            return;
        }

        List<DiaChi> activeAddresses = diaChiRepository.findAllByNhanVien_IdAndStatus(nhanVien.getId(), EntityStatus.ACTIVE);
        DiaChi diaChi = activeAddresses.isEmpty() ? new DiaChi() : activeAddresses.get(0);
        if (activeAddresses.size() > 1) {
            for (int index = 1; index < activeAddresses.size(); index++) {
                DiaChi duplicateAddress = activeAddresses.get(index);
                duplicateAddress.setStatus(EntityStatus.INACTIVE);
                diaChiRepository.save(duplicateAddress);
            }
        }
        diaChi.setNhanVien(nhanVien);
        diaChi.setKhachHang(null);
        if (diaChi.getMaDiaChi() == null || diaChi.getMaDiaChi().isBlank()) {
            diaChi.setMaDiaChi(generateAddressCode());
        }
        diaChi.setThanhPhoTinh(request.getProvinceCity());
        diaChi.setPhuongXa(request.getWard());
        diaChi.setDiaChiChiTiet(request.getDetailAddress());
        diaChi.setStatus(EntityStatus.ACTIVE);
        diaChiRepository.save(diaChi);
    }

    private void sendNewStaffNotificationsSafely(ADCreateStaff request, String staffCode, String username, String password) {
        try {
            emailService.sendNewStaffEmail(request.getEmail(), request.getFullName(), staffCode, username, password);
        } catch (Exception exception) {
            log.warn("Khong the gui email tao moi nhan vien {}: {}", username, exception.getMessage());
        }

        try {
            smsService.sendNewStaffSms(request.getPhone(), request.getFullName(), username, password);
        } catch (Exception exception) {
            log.warn("Khong the gui SMS tao moi nhan vien {}: {}", username, exception.getMessage());
        }
    }

    private void sendResetPasswordNotificationsSafely(NhanVien nhanVien, String rawPassword) {
        try {
            if (nhanVien.getEmail() != null && !nhanVien.getEmail().isBlank()) {
                emailService.sendResetPasswordEmail(
                        nhanVien.getEmail(),
                        nhanVien.getTenNhanVien(),
                        nhanVien.getTaiKhoan().getTenTaiKhoan(),
                        rawPassword
                );
            }
        } catch (Exception exception) {
            log.warn("Khong the gui email dat lai mat khau cho nhan vien {}: {}", nhanVien.getId(), exception.getMessage());
        }

        try {
            if (nhanVien.getSoDienThoai() != null && !nhanVien.getSoDienThoai().isBlank()) {
                smsService.sendResetPasswordSms(
                        nhanVien.getSoDienThoai(),
                        nhanVien.getTenNhanVien(),
                        nhanVien.getTaiKhoan().getTenTaiKhoan(),
                        rawPassword
                );
            }
        } catch (Exception exception) {
            log.warn("Khong the gui SMS dat lai mat khau cho nhan vien {}: {}", nhanVien.getId(), exception.getMessage());
        }
    }

    private Map<String, Object> buildStaffResponse(NhanVien nhanVien) {
        Map<String, Object> response = new HashMap<>();
        DiaChi activeAddress = diaChiRepository.findAllByNhanVien_IdAndStatus(nhanVien.getId(), EntityStatus.ACTIVE)
                .stream()
                .findFirst()
                .orElse(null);
        response.put("id", nhanVien.getId());
        response.put("code", nhanVien.getMaNhanVien());
        response.put("fullName", nhanVien.getTenNhanVien());
        response.put("role", nhanVien.getTaiKhoan() != null && nhanVien.getTaiKhoan().getPhanQuyen() != null
                ? nhanVien.getTaiKhoan().getPhanQuyen().getMaPhanQuyen()
                : null);
        response.put("gender", nhanVien.getGioiTinh());
        response.put("email", nhanVien.getEmail());
        response.put("phone", nhanVien.getSoDienThoai());
        response.put("status", nhanVien.getStatus());
        response.put("hometown", nhanVien.getQueQuan());
        response.put("avatarUrl", nhanVien.getAnhNhanVien());
        response.put("birthday", nhanVien.getNgaySinh());
        response.put("citizenIdentifyCard", nhanVien.getCccd());
        response.put("provinceCity", activeAddress == null ? null : activeAddress.getThanhPhoTinh());
        response.put("ward", activeAddress == null ? null : activeAddress.getPhuongXa());
        response.put("detailAddress", activeAddress == null ? null : activeAddress.getDiaChiChiTiet());
        response.put("lastModifiedDate", nhanVien.getLastModifiedDate());
        return response;
    }

    private String generateUsername(String fullName) {
        String base = Helper.generateCodeFromName(fullName).toLowerCase().replace("_", ".");
        String candidate = base;
        int index = 1;
        while (taiKhoanRepository.findByTenTaiKhoan(candidate).isPresent()) {
            candidate = base + index++;
        }
        return candidate;
    }

    private String generateStaffCode(String role) {
        String prefix = RoleConstant.QUAN_LY.name().equals(role) ? "QL_" : "NV_";
        List<String> existingCodes = staffRepository.findStaffCodesByPattern(prefix + "%");
        return Helper.generateSequentialCode(existingCodes, prefix, 4);
    }

    private String generateUniqueStaffCode(String role) {
        String candidate = generateStaffCode(role);
        while (staffRepository.findByMaNhanVien(candidate).isPresent()) {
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

    private String generateAddressCode() {
        List<String> existingCodes = diaChiRepository.findAll().stream()
                .map(DiaChi::getMaDiaChi)
                .toList();
        return Helper.generateSequentialCode(existingCodes, "DC_", 4);
    }

    private String normalize(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private void normalizeRequest(ADCreateStaff request) {
        request.setFullName(normalizeHumanText(request.getFullName()));
        request.setCitizenIdentifyCard(normalizeDigits(request.getCitizenIdentifyCard()));
        request.setPhone(normalizeDigits(request.getPhone()));
        request.setEmail(normalizeEmail(request.getEmail()));
        request.setHometown(normalizeNullableText(request.getHometown()));
        request.setProvinceCity(normalizeNullableText(request.getProvinceCity()));
        request.setWard(normalizeNullableText(request.getWard()));
        request.setDetailAddress(normalizeNullableText(request.getDetailAddress()));
        request.setAvatarUrl(normalizeNullableText(request.getAvatarUrl()));
        request.setGender(normalizeNullableText(request.getGender()));
        request.setRole(normalizeNullableText(request.getRole()));
    }

    private String normalizeHumanText(String value) {
        return isBlank(value) ? "" : Helper.replaceManySpaceToOneSpace(value);
    }

    private String normalizeNullableText(String value) {
        return isBlank(value) ? null : Helper.replaceManySpaceToOneSpace(value);
    }

    private String normalizeEmail(String value) {
        return isBlank(value) ? "" : value.trim().toLowerCase();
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
}
