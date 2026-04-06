package udpm.hn.banmaytinh.core.admin.imei.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.imei.service.ImeiAdminService;
import udpm.hn.banmaytinh.entity.Imei;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_IMEI)
public class ImeiController extends AbstractAdminCrudController<Imei> {

    private final ImeiAdminService service;

    @Override
    protected AbstractAdminCrudService<Imei> getService() {
        return service;
    }
}
