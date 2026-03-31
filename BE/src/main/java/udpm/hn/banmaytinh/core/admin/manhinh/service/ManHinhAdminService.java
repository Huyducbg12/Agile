package udpm.hn.banmaytinh.core.admin.manhinh.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.ManHinh;
import udpm.hn.banmaytinh.repository.ManHinhRepository;

@Service
@RequiredArgsConstructor
public class ManHinhAdminService extends AbstractAdminCrudService<ManHinh> {

    private final ManHinhRepository repository;

    @Override
    protected JpaRepository<ManHinh, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "man hinh";
    }
}
