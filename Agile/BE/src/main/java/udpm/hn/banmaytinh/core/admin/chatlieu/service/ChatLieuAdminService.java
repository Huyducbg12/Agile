package udpm.hn.banmaytinh.core.admin.chatlieu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.ChatLieu;
import udpm.hn.banmaytinh.repository.ChatLieuRepository;

@Service
@RequiredArgsConstructor
public class ChatLieuAdminService extends AbstractAdminCrudService<ChatLieu> {

    private final ChatLieuRepository repository;

    @Override
    protected JpaRepository<ChatLieu, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "chat lieu";
    }
}
