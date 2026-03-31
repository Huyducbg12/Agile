package udpm.hn.banmaytinh.core.admin.cpu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.Cpu;
import udpm.hn.banmaytinh.repository.CpuRepository;

@Service
@RequiredArgsConstructor
public class CpuAdminService extends AbstractAdminCrudService<Cpu> {

    private final CpuRepository repository;

    @Override
    protected JpaRepository<Cpu, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "cpu";
    }
}
