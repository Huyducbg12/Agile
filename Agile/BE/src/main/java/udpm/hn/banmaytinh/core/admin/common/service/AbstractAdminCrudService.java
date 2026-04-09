package udpm.hn.banmaytinh.core.admin.common.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.base.PrimaryEntity;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.utils.Helper;

public abstract class AbstractAdminCrudService<T extends PrimaryEntity> {

    protected abstract JpaRepository<T, String> getRepository();

    protected abstract String getEntityLabel();

    public ResponseObject<?> findAll(PageableRequest request) {
        return new ResponseObject<>(
                PageableObject.of(getRepository().findAll(Helper.createPageable(request, "createdDate"))),
                HttpStatus.OK,
                "Lay danh sach " + getEntityLabel() + " thanh cong"
        );
    }

    public ResponseObject<?> findAllNoPaging() {
        return ResponseObject.successForward(
                getRepository().findAll(),
                "Lay danh sach " + getEntityLabel() + " thanh cong"
        );
    }

    @Transactional
    public ResponseObject<?> save(T payload) {
        if (payload.getId() != null && !payload.getId().isBlank()) {
            T existing = getRepository().findById(payload.getId()).orElse(null);
            if (existing == null) {
                return ResponseObject.errorForward("Khong tim thay " + getEntityLabel(), HttpStatus.NOT_FOUND);
            }

            BeanUtils.copyProperties(payload, existing, "id", "status", "createdDate", "lastModifiedDate", "createdAt", "updatedAt", "createdBy", "updatedBy");
            if (payload.getStatus() != null) {
                existing.setStatus(payload.getStatus());
            }

            return ResponseObject.successForward(getRepository().save(existing), "Cap nhat " + getEntityLabel() + " thanh cong");
        }

        if (payload.getStatus() == null) {
            payload.setStatus(EntityStatus.ACTIVE);
        }
        return ResponseObject.successForward(getRepository().save(payload), "Them " + getEntityLabel() + " thanh cong");
    }

    public ResponseObject<?> getDetail(String id) {
        return getRepository().findById(id)
                .<ResponseObject<?>>map(entity -> ResponseObject.successForward(entity, "Lay chi tiet " + getEntityLabel() + " thanh cong"))
                .orElse(ResponseObject.errorForward("Khong tim thay " + getEntityLabel(), HttpStatus.NOT_FOUND));
    }

    @Transactional
    public ResponseObject<?> delete(String id) {
        T entity = getRepository().findById(id).orElse(null);
        if (entity == null) {
            return ResponseObject.errorForward("Khong tim thay " + getEntityLabel(), HttpStatus.NOT_FOUND);
        }
        entity.setStatus(EntityStatus.INACTIVE);
        getRepository().save(entity);
        return ResponseObject.successForward(entity, "Xoa mem " + getEntityLabel() + " thanh cong");
    }

    @Transactional
    public ResponseObject<?> changeStatus(String id) {
        T entity = getRepository().findById(id).orElse(null);
        if (entity == null) {
            return ResponseObject.errorForward("Khong tim thay " + getEntityLabel(), HttpStatus.NOT_FOUND);
        }
        entity.setStatus(entity.getStatus() == EntityStatus.ACTIVE ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        getRepository().save(entity);
        return ResponseObject.successForward(entity, "Thay doi trang thai " + getEntityLabel() + " thanh cong");
    }
}
