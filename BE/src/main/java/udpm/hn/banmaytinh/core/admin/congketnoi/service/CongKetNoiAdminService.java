package udpm.hn.banmaytinh.core.admin.congketnoi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.CongKetNoi;
import udpm.hn.banmaytinh.repository.CongKetNoiRepository;

@Service
@RequiredArgsConstructor
public class CongKetNoiAdminService extends AbstractAdminCrudService<CongKetNoi> {

    private final CongKetNoiRepository repository;

    @Override
    protected JpaRepository<CongKetNoi, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "cong ket noi";
    }
}
