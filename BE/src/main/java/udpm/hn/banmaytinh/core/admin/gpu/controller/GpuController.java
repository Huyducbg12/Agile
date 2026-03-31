package udpm.hn.banmaytinh.core.admin.gpu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.gpu.service.GpuAdminService;
import udpm.hn.banmaytinh.entity.Gpu;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_GPU)
public class GpuController extends AbstractAdminCrudController<Gpu> {

    private final GpuAdminService service;

    @Override
    protected AbstractAdminCrudService<Gpu> getService() {
        return service;
    }
}
