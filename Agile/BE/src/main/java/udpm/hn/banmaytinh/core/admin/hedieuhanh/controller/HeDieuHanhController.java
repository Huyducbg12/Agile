package udpm.hn.banmaytinh.core.admin.hedieuhanh.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.hedieuhanh.service.HeDieuHanhAdminService;
import udpm.hn.banmaytinh.entity.HeDieuHanh;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_HE_DIEU_HANH)
public class HeDieuHanhController extends AbstractAdminCrudController<HeDieuHanh> {

    private final HeDieuHanhAdminService service;

    @Override
    protected AbstractAdminCrudService<HeDieuHanh> getService() {
        return service;
    }
}
