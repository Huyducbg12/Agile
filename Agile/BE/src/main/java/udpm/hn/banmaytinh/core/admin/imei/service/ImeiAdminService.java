package udpm.hn.banmaytinh.core.admin.imei.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.Imei;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.repository.ImeiRepository;
import udpm.hn.banmaytinh.repository.SanPhamChiTietRepository;

@Service
@RequiredArgsConstructor
public class ImeiAdminService extends AbstractAdminCrudService<Imei> {

    private final ImeiRepository repository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;

    @Override
    protected JpaRepository<Imei, String> getRepository() {
        return repository;
    }

    @Override
    protected String getEntityLabel() {
        return "imei";
    }

    @Override
    @Transactional
    public ResponseObject<?> save(Imei payload) {
        if (payload == null || payload.getImei() == null || payload.getImei().trim().isEmpty()) {
            return ResponseObject.errorForward("IMEI khong duoc de trong", HttpStatus.BAD_REQUEST);
        }

        Imei duplicate = repository.findByImei(payload.getImei().trim()).orElse(null);
        if (duplicate != null && (payload.getId() == null || !duplicate.getId().equals(payload.getId()))) {
            return ResponseObject.errorForward("IMEI da ton tai", HttpStatus.BAD_REQUEST);
        }

        String oldProductDetailId = null;
        if (payload.getId() != null && !payload.getId().isBlank()) {
            Imei existing = repository.findById(payload.getId()).orElse(null);
            if (existing != null && existing.getSanPhamChiTiet() != null) {
                oldProductDetailId = existing.getSanPhamChiTiet().getId();
            }
        }

        if (payload.getSanPhamChiTiet() != null && payload.getSanPhamChiTiet().getId() != null && !payload.getSanPhamChiTiet().getId().isBlank()) {
            SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(payload.getSanPhamChiTiet().getId()).orElse(null);
            if (sanPhamChiTiet == null) {
                return ResponseObject.errorForward("San pham chi tiet khong ton tai", HttpStatus.BAD_REQUEST);
            }
            payload.setSanPhamChiTiet(sanPhamChiTiet);
        } else {
            payload.setSanPhamChiTiet(null);
        }

        payload.setImei(payload.getImei().trim());
        ResponseObject<?> response = super.save(payload);
        if (!response.isSuccess() || !(response.getData() instanceof Imei saved)) {
            return response;
        }

        syncProductDetailStock(oldProductDetailId);
        syncProductDetailStock(saved.getSanPhamChiTiet() == null ? null : saved.getSanPhamChiTiet().getId());
        return response;
    }

    @Override
    @Transactional
    public ResponseObject<?> delete(String id) {
        Imei imei = repository.findById(id).orElse(null);
        String productDetailId = imei != null && imei.getSanPhamChiTiet() != null ? imei.getSanPhamChiTiet().getId() : null;
        ResponseObject<?> response = super.delete(id);
        if (response.isSuccess()) {
            syncProductDetailStock(productDetailId);
        }
        return response;
    }

    @Override
    @Transactional
    public ResponseObject<?> changeStatus(String id) {
        Imei imei = repository.findById(id).orElse(null);
        String productDetailId = imei != null && imei.getSanPhamChiTiet() != null ? imei.getSanPhamChiTiet().getId() : null;
        ResponseObject<?> response = super.changeStatus(id);
        if (response.isSuccess()) {
            syncProductDetailStock(productDetailId);
        }
        return response;
    }

    private void syncProductDetailStock(String productDetailId) {
        if (productDetailId == null || productDetailId.isBlank()) {
            return;
        }

        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(productDetailId).orElse(null);
        if (sanPhamChiTiet == null) {
            return;
        }

        long activeImeiCount = repository.countBySanPhamChiTiet_IdAndStatus(productDetailId, EntityStatus.ACTIVE);
        sanPhamChiTiet.setSoLuong((int) activeImeiCount);
        sanPhamChiTiet.setImei(repository.findFirstBySanPhamChiTiet_IdAndStatusOrderByCreatedDateAsc(productDetailId, EntityStatus.ACTIVE).orElse(null));
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }
}
