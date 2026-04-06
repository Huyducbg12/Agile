package udpm.hn.banmaytinh.infrastructure.config.database;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.entity.PhanQuyen;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.config.database.repository.DBNhanVienRepository;
import udpm.hn.banmaytinh.infrastructure.config.database.repository.DBPhanQuyenRepository;
import udpm.hn.banmaytinh.infrastructure.config.database.repository.DBTaiKhoanRepository;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.RoleConstant;
import udpm.hn.banmaytinh.utils.Helper;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DBGenerator {

    @Value("${db.generator.is-generated}")
    private String isGenerated;

    @Value("${db.generator.user-email}")
    private String email;

    @Value("${db.generator.user-name}")
    private String username;

    @Value("${db.generator.account-username}")
    private String accountUsername;

    @Value("${db.generator.account-password}")
    private String accountPassword;

    private final DBTaiKhoanRepository taiKhoanRepository;
    private final DBNhanVienRepository nhanVienRepository;
    private final DBPhanQuyenRepository phanQuyenRepository;

    @PostConstruct
    public void init() {
        if ("true".equalsIgnoreCase(isGenerated)) {
            generateData();
        }
    }

    private void generateData() {
        generateRoles();

        Optional<TaiKhoan> optionalTaiKhoan = taiKhoanRepository.findByTenTaiKhoan(accountUsername);
        if (optionalTaiKhoan.isEmpty()) {
            TaiKhoan taiKhoan = new TaiKhoan();
            taiKhoan.setMaTaiKhoan("TK_" + Helper.generateCodeFromName(accountUsername));
            taiKhoan.setTenTaiKhoan(accountUsername);
            taiKhoan.setMatKhau(accountPassword);
            taiKhoan.setPhanQuyen(phanQuyenRepository.findByMaPhanQuyen(RoleConstant.QUAN_LY.name()).orElse(null));
            taiKhoan.setStatus(EntityStatus.ACTIVE);
            taiKhoanRepository.save(taiKhoan);
        }

        Optional<NhanVien> optionalNhanVien = nhanVienRepository.findByEmail(email);
        if (optionalNhanVien.isEmpty()) {
            NhanVien nhanVien = new NhanVien();
            nhanVien.setEmail(email);
            nhanVien.setMaNhanVien("NV_" + Helper.generateCodeFromName(username));
            nhanVien.setTenNhanVien(username);
            nhanVien.setChucVu(RoleConstant.QUAN_LY.getNameInVietnamese());
            nhanVien.setSoDienThoai("0900000000");
            nhanVien.setTaiKhoanText(accountUsername);
            nhanVien.setMatKhauText(accountPassword);
            nhanVien.setTaiKhoan(taiKhoanRepository.findByTenTaiKhoan(accountUsername).orElse(null));
            nhanVien.setStatus(EntityStatus.ACTIVE);
            nhanVienRepository.save(nhanVien);
        }
    }

    private void generateRoles() {
        List<String> codeRoles = RoleConstant.getAllRoles();
        List<String> nameRoles = RoleConstant.getAllRolesInVietnamese();

        for (int i = 0; i < codeRoles.size(); i++) {
            if (phanQuyenRepository.findByMaPhanQuyen(codeRoles.get(i)).isPresent()) {
                continue;
            }
            PhanQuyen phanQuyen = new PhanQuyen();
            phanQuyen.setMaPhanQuyen(codeRoles.get(i));
            phanQuyen.setQuyenHan(codeRoles.get(i));
            phanQuyen.setMoTa(nameRoles.get(i));
            phanQuyen.setStatus(EntityStatus.ACTIVE);
            phanQuyenRepository.save(phanQuyen);
        }
    }
}
