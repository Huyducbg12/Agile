package udpm.hn.banmaytinh.core.admin.manhinh.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.manhinh.service.ManHinhAdminService;
import udpm.hn.banmaytinh.entity.ManHinh;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_MAN_HINH)
public class ManHinhController extends AbstractAdminCrudController<ManHinh> {

    private final ManHinhAdminService service;

    @Override
    protected AbstractAdminCrudService<ManHinh> getService() {
        return service;
    }
}
