package udpm.hn.banmaytinh.core.admin.ram.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.ram.service.RamAdminService;
import udpm.hn.banmaytinh.entity.Ram;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_RAM)
public class RamController extends AbstractAdminCrudController<Ram> {

    private final RamAdminService service;

    @Override
    protected AbstractAdminCrudService<Ram> getService() {
        return service;
    }
}
