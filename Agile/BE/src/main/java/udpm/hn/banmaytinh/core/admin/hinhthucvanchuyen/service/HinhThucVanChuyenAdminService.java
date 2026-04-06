package udpm.hn.banmaytinh.core.admin.hinhthucvanchuyen.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.HinhThucVanChuyen;
import udpm.hn.banmaytinh.repository.HinhThucVanChuyenRepository;

@Service
@RequiredArgsConstructor
public class HinhThucVanChuyenAdminService extends AbstractAdminCrudService<HinhThucVanChuyen> {

    private final HinhThucVanChuyenRepository repository;

    @Override
    protected JpaRepository<HinhThucVanChuyen, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "hinh thuc van chuyen";
    }
}
