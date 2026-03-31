package udpm.hn.banmaytinh.core.admin.imeidaban.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.ImeiDaBan;
import udpm.hn.banmaytinh.repository.ImeiDaBanRepository;

@Service
@RequiredArgsConstructor
public class ImeiDaBanAdminService extends AbstractAdminCrudService<ImeiDaBan> {

    private final ImeiDaBanRepository repository;

    @Override
    protected JpaRepository<ImeiDaBan, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "imei da ban";
    }
}
