package udpm.hn.banmaytinh.core.admin.mausac.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.MauSac;
import udpm.hn.banmaytinh.repository.MauSacRepository;

@Service
@RequiredArgsConstructor
public class MauSacAdminService extends AbstractAdminCrudService<MauSac> {

    private final MauSacRepository repository;

    @Override
    protected JpaRepository<MauSac, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "mau sac";
    }
}
