package udpm.hn.banmaytinh.core.admin.chatlieu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.common.controller.AbstractAdminCrudController;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.admin.chatlieu.service.ChatLieuAdminService;
import udpm.hn.banmaytinh.entity.ChatLieu;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_CHAT_LIEU)
public class ChatLieuController extends AbstractAdminCrudController<ChatLieu> {

    private final ChatLieuAdminService service;

    @Override
    protected AbstractAdminCrudService<ChatLieu> getService() {
        return service;
    }
}
