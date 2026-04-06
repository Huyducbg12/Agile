package udpm.hn.banmaytinh.core.admin.hedieuhanh.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.HeDieuHanh;
import udpm.hn.banmaytinh.repository.HeDieuHanhRepository;

@Service
@RequiredArgsConstructor
public class HeDieuHanhAdminService extends AbstractAdminCrudService<HeDieuHanh> {

    private final HeDieuHanhRepository repository;

    @Override
    protected JpaRepository<HeDieuHanh, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "he dieu hanh";
    }
}
