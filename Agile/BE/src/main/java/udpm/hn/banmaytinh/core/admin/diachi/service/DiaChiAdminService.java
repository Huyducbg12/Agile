package udpm.hn.banmaytinh.core.admin.diachi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.DiaChi;
import udpm.hn.banmaytinh.repository.DiaChiRepository;

@Service
@RequiredArgsConstructor
public class DiaChiAdminService extends AbstractAdminCrudService<DiaChi> {

    private final DiaChiRepository repository;

    @Override
    protected JpaRepository<DiaChi, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "dia chi";
    }
}
