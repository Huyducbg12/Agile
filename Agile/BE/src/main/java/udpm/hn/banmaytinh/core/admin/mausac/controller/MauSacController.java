package udpm.hn.banmaytinh.core.admin.mausac.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.mausac.service.MauSacAdminService;
import udpm.hn.banmaytinh.entity.MauSac;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_MAU_SAC)
public class MauSacController extends AbstractAdminCrudController<MauSac> {

    private final MauSacAdminService service;

    @Override
    protected AbstractAdminCrudService<MauSac> getService() {
        return service;
    }
}
