package udpm.hn.banmaytinh.core.admin.anhsanpham.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.entity.AnhSanPham;
import udpm.hn.banmaytinh.repository.AnhSanPhamRepository;

@Service
@RequiredArgsConstructor
public class AnhSanPhamAdminService extends AbstractAdminCrudService<AnhSanPham> {

    private final AnhSanPhamRepository repository;

    @Override
    protected JpaRepository<AnhSanPham, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "anh san pham";
    }
}
