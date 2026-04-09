package udpm.hn.banmaytinh.core.admin.taikhoan.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.taikhoan.service.TaiKhoanAdminService;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_TAI_KHOAN)
public class TaiKhoanController extends AbstractAdminCrudController<TaiKhoan> {

    private final TaiKhoanAdminService service;

    @Override
    protected AbstractAdminCrudService<TaiKhoan> getService() {
        return service;
    }
}
