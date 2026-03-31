package udpm.hn.banmaytinh.core.admin.pin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.Pin;
import udpm.hn.banmaytinh.repository.PinRepository;

@Service
@RequiredArgsConstructor
public class PinAdminService extends AbstractAdminCrudService<Pin> {

    private final PinRepository repository;

    @Override
    protected JpaRepository<Pin, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "pin";
    }
}
