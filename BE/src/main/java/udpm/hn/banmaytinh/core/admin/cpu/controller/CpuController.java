package udpm.hn.banmaytinh.core.admin.cpu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.cpu.service.CpuAdminService;
import udpm.hn.banmaytinh.entity.Cpu;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_CPU)
public class CpuController extends AbstractAdminCrudController<Cpu> {

    private final CpuAdminService service;

    @Override
    protected AbstractAdminCrudService<Cpu> getService() {
        return service;
    }
}
