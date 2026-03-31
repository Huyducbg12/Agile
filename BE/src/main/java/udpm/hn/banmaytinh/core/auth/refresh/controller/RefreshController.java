package udpm.hn.banmaytinh.core.auth.refresh.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.auth.refresh.model.request.AuthRefreshRequest;
import udpm.hn.banmaytinh.core.auth.refresh.service.AuthRefreshService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
public class RefreshController {

    private final AuthRefreshService authRefreshService;

    @PostMapping(MappingConstants.API_AUTH_REFRESH)
    public ResponseEntity<?> refresh(@Valid @RequestBody AuthRefreshRequest request, HttpServletRequest servletRequest) {
        return Helper.createResponseEntity(authRefreshService.refresh(request, servletRequest));
    }
}
