package udpm.hn.banmaytinh.infrastructure.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.exception.AppException;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.RoleConstant;
import udpm.hn.banmaytinh.repository.KhachHangRepository;
import udpm.hn.banmaytinh.repository.NhanVienRepository;

@Component
@RequiredArgsConstructor
public class AuthUserResolver {

    private final NhanVienRepository nhanVienRepository;
    private final KhachHangRepository khachHangRepository;

    public AuthUserPrincipal buildPrincipal(TaiKhoan taiKhoan, String sessionId) {
        if (taiKhoan == null || taiKhoan.getStatus() != EntityStatus.ACTIVE) {
            throw new AppException("Tai khoan khong hoat dong", HttpStatus.FORBIDDEN);
        }

        String roleCode = taiKhoan.getPhanQuyen() == null ? null : taiKhoan.getPhanQuyen().getMaPhanQuyen();
        if (roleCode == null || roleCode.isBlank()) {
            throw new AppException("Tai khoan chua duoc gan quyen", HttpStatus.FORBIDDEN);
        }

        NhanVien nhanVien = nhanVienRepository.findByTaiKhoan_Id(taiKhoan.getId()).orElse(null);
        if (nhanVien != null) {
            if (nhanVien.getStatus() != EntityStatus.ACTIVE) {
                throw new AppException("Nhan vien da bi khoa", HttpStatus.FORBIDDEN);
            }
            return AuthUserPrincipal.builder()
                    .sessionId(sessionId)
                    .accountId(taiKhoan.getId())
                    .username(taiKhoan.getTenTaiKhoan())
                    .roleCode(roleCode)
                    .roleName(taiKhoan.getPhanQuyen().getQuyenHan())
                    .actorType("STAFF")
                    .profileId(nhanVien.getId())
                    .displayName(nhanVien.getTenNhanVien())
                    .email(nhanVien.getEmail())
                    .avatar(nhanVien.getAnhNhanVien())
                    .build();
        }

        KhachHang khachHang = khachHangRepository.findByTaiKhoan_Id(taiKhoan.getId()).orElse(null);
        if (khachHang != null) {
            if (khachHang.getStatus() != EntityStatus.ACTIVE) {
                throw new AppException("Khach hang da bi khoa", HttpStatus.FORBIDDEN);
            }
            return AuthUserPrincipal.builder()
                    .sessionId(sessionId)
                    .accountId(taiKhoan.getId())
                    .username(taiKhoan.getTenTaiKhoan())
                    .roleCode(roleCode)
                    .roleName(taiKhoan.getPhanQuyen().getQuyenHan())
                    .actorType("CUSTOMER")
                    .profileId(khachHang.getId())
                    .displayName(khachHang.getTenKhachHang())
                    .email(khachHang.getEmail())
                    .avatar(khachHang.getHinhAnh())
                    .build();
        }

        if (RoleConstant.KHACH_HANG.name().equals(roleCode)) {
            throw new AppException("Khach hang khong hop le", HttpStatus.FORBIDDEN);
        }

        return AuthUserPrincipal.builder()
                .sessionId(sessionId)
                .accountId(taiKhoan.getId())
                .username(taiKhoan.getTenTaiKhoan())
                .roleCode(roleCode)
                .roleName(taiKhoan.getPhanQuyen().getQuyenHan())
                .actorType("ACCOUNT")
                .profileId(taiKhoan.getId())
                .displayName(taiKhoan.getTenTaiKhoan())
                .build();
    }
}
