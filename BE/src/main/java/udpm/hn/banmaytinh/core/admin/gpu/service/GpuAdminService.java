package udpm.hn.banmaytinh.core.admin.gpu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.Gpu;
import udpm.hn.banmaytinh.repository.GpuRepository;

@Service
@RequiredArgsConstructor
public class GpuAdminService extends AbstractAdminCrudService<Gpu> {

    private final GpuRepository repository;

    @Override
    protected JpaRepository<Gpu, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "gpu";
    }
}
