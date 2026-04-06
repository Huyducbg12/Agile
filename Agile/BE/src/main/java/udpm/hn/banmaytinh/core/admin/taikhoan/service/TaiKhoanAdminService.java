package udpm.hn.banmaytinh.core.admin.taikhoan.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.repository.TaiKhoanRepository;

@Service
public class TaiKhoanAdminService extends AbstractAdminCrudService<TaiKhoan> {

    private final TaiKhoanRepository repository;

    public TaiKhoanAdminService(@Qualifier("taiKhoanRepository") TaiKhoanRepository repository) {
        this.repository = repository;
    }

    @Override
    protected JpaRepository<TaiKhoan, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "tai khoan";
    }
}
