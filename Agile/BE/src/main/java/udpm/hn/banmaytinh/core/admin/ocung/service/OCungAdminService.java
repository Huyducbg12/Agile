package udpm.hn.banmaytinh.core.admin.ocung.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.OCung;
import udpm.hn.banmaytinh.repository.OCungRepository;

@Service
@RequiredArgsConstructor
public class OCungAdminService extends AbstractAdminCrudService<OCung> {

    private final OCungRepository repository;

    @Override
    protected JpaRepository<OCung, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "o cung";
    }
}
