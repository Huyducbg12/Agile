package udpm.hn.banmaytinh.core.admin.pin.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.pin.service.PinAdminService;
import udpm.hn.banmaytinh.entity.Pin;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PIN)
public class PinController extends AbstractAdminCrudController<Pin> {

    private final PinAdminService service;

    @Override
    protected AbstractAdminCrudService<Pin> getService() {
        return service;
    }
}
