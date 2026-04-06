package udpm.hn.banmaytinh.core.admin.common.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import udpm.hn.banmaytinh.core.admin.common.service.AbstractAdminCrudService;
import udpm.hn.banmaytinh.core.common.base.PageableRequest;
import udpm.hn.banmaytinh.entity.base.PrimaryEntity;
import udpm.hn.banmaytinh.utils.Helper;

public abstract class AbstractAdminCrudController<T extends PrimaryEntity> {

    protected abstract AbstractAdminCrudService<T> getService();

    @GetMapping
    public ResponseEntity<?> getAll(@ModelAttribute PageableRequest request) {
        return Helper.createResponseEntity(getService().findAll(request));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllNoPaging() {
        return Helper.createResponseEntity(getService().findAllNoPaging());
    }

    @PostMapping("/add-update")
    public ResponseEntity<?> save(@RequestBody T payload) {
        return Helper.createResponseEntity(getService().save(payload));
    }

    @PostMapping("/detail/{id}")
    public ResponseEntity<?> getDetail(@PathVariable String id) {
        return Helper.createResponseEntity(getService().getDetail(id));
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        return Helper.createResponseEntity(getService().delete(id));
    }

    @PostMapping("/change-status/{id}")
    public ResponseEntity<?> changeStatus(@PathVariable String id) {
        return Helper.createResponseEntity(getService().changeStatus(id));
    }
}
