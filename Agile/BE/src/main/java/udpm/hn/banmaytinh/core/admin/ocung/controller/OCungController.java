package udpm.hn.banmaytinh.core.admin.ocung.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.ocung.service.OCungAdminService;
import udpm.hn.banmaytinh.entity.OCung;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_O_CUNG)
public class OCungController extends AbstractAdminCrudController<OCung> {

    private final OCungAdminService service;

    @Override
    protected AbstractAdminCrudService<OCung> getService() {
        return service;
    }
}
