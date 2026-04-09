package udpm.hn.banmaytinh.core.admin.diachi.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.diachi.service.DiaChiAdminService;
import udpm.hn.banmaytinh.entity.DiaChi;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_DIA_CHI)
public class DiaChiController extends AbstractAdminCrudController<DiaChi> {

    private final DiaChiAdminService service;

    @Override
    protected AbstractAdminCrudService<DiaChi> getService() {
        return service;
    }
}
