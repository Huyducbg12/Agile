package udpm.hn.banmaytinh.core.admin.ram.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.Ram;
import udpm.hn.banmaytinh.repository.RamRepository;

@Service
@RequiredArgsConstructor
public class RamAdminService extends AbstractAdminCrudService<Ram> {

    private final RamRepository repository;

    @Override
    protected JpaRepository<Ram, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "ram";
    }
}
