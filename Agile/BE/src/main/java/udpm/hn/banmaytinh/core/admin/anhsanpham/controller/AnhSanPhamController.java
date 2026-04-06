package udpm.hn.banmaytinh.core.admin.anhsanpham.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.anhsanpham.service.AnhSanPhamAdminService;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.AnhSanPham;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_ANH_SAN_PHAM)
public class AnhSanPhamController extends AbstractAdminCrudController<AnhSanPham> {

    private final AnhSanPhamAdminService service;

    @Override
    protected AbstractAdminCrudService<AnhSanPham> getService() {
        return service;
    }
}
