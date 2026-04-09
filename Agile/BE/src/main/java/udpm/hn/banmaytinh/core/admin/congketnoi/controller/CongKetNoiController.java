package udpm.hn.banmaytinh.core.admin.congketnoi.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.congketnoi.service.CongKetNoiAdminService;
import udpm.hn.banmaytinh.entity.CongKetNoi;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_CONG_KET_NOI)
public class CongKetNoiController extends AbstractAdminCrudController<CongKetNoi> {

    private final CongKetNoiAdminService service;

    @Override
    protected AbstractAdminCrudService<CongKetNoi> getService() {
        return service;
    }
}
