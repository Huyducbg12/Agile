package udpm.hn.banmaytinh.core.admin.staff.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.staff.model.request.ADCreateStaff;
import udpm.hn.banmaytinh.core.admin.staff.model.request.ADStaffRequest;
import udpm.hn.banmaytinh.core.admin.staff.service.ADStaffService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_STAFF)
public class ADStaffController {

    private final ADStaffService staffService;

    @GetMapping
    public ResponseEntity<?> getAllStaff(@ModelAttribute ADStaffRequest request) {
        return Helper.createResponseEntity(staffService.getAllStaff(request));
    }

    @PostMapping("/add")
    public ResponseEntity<?> createStaff(@RequestBody @Valid ADCreateStaff request) {
        return Helper.createResponseEntity(staffService.createStaff(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStaff(@PathVariable String id, @RequestBody @Valid ADCreateStaff request) {
        return Helper.createResponseEntity(staffService.updateStaff(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStaffStatus(@PathVariable String id) {
        return Helper.createResponseEntity(staffService.changeStatusStaff(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getStaffDetail(@PathVariable String id) {
        return Helper.createResponseEntity(staffService.getStaffById(id));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable String id) {
        return Helper.createResponseEntity(staffService.resetPassword(id));
    }
}
