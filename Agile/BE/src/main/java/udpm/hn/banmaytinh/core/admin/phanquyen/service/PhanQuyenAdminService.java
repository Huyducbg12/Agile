package udpm.hn.banmaytinh.core.admin.phanquyen.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.PhanQuyen;
import udpm.hn.banmaytinh.repository.PhanQuyenRepository;

@Service
public class PhanQuyenAdminService extends AbstractAdminCrudService<PhanQuyen> {

    private final PhanQuyenRepository repository;

    public PhanQuyenAdminService(@Qualifier("phanQuyenRepository") PhanQuyenRepository repository) {
        this.repository = repository;
    }

    @Override
    protected JpaRepository<PhanQuyen, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "phan quyen";
    }
}
