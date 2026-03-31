package udpm.hn.banmaytinh.core.admin.phanquyen.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.phanquyen.service.PhanQuyenAdminService;
import udpm.hn.banmaytinh.entity.PhanQuyen;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PHAN_QUYEN)
public class PhanQuyenController extends AbstractAdminCrudController<PhanQuyen> {

    private final PhanQuyenAdminService service;

    @Override
    protected AbstractAdminCrudService<PhanQuyen> getService() {
        return service;
    }
}
