package udpm.hn.banmaytinh.core.admin.hinhthucvanchuyen.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.hinhthucvanchuyen.service.HinhThucVanChuyenAdminService;
import udpm.hn.banmaytinh.entity.HinhThucVanChuyen;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_HINH_THUC_VAN_CHUYEN)
public class HinhThucVanChuyenController extends AbstractAdminCrudController<HinhThucVanChuyen> {

    private final HinhThucVanChuyenAdminService service;

    @Override
    protected AbstractAdminCrudService<HinhThucVanChuyen> getService() {
        return service;
    }
}
