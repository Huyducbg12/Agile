package udpm.hn.banmaytinh.core.admin.imeidaban.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.imeidaban.service.ImeiDaBanAdminService;
import udpm.hn.banmaytinh.entity.ImeiDaBan;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_IMEI_DA_BAN)
public class ImeiDaBanController extends AbstractAdminCrudController<ImeiDaBan> {

    private final ImeiDaBanAdminService service;

    @Override
    protected AbstractAdminCrudService<ImeiDaBan> getService() {
        return service;
    }
}
