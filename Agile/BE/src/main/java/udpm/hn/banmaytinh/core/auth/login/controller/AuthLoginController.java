package udpm.hn.banmaytinh.core.auth.login.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.auth.login.model.request.AuthChangePasswordRequest;
import udpm.hn.banmaytinh.core.auth.login.model.request.AuthLoginRequest;
import udpm.hn.banmaytinh.core.auth.login.service.AuthLoginService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
public class AuthLoginController {

    private final AuthLoginService authLoginService;

    @PostMapping(MappingConstants.API_LOGIN)
    public ResponseEntity<?> login(@Valid @RequestBody AuthLoginRequest request, HttpServletRequest servletRequest) {
        return Helper.createResponseEntity(authLoginService.login(request, servletRequest));
    }

    @GetMapping(MappingConstants.API_AUTH_ME)
    public ResponseEntity<?> me() {
        return Helper.createResponseEntity(authLoginService.getCurrentUser());
    }

    @PostMapping(MappingConstants.API_AUTH_LOGOUT)
    public ResponseEntity<?> logout() {
        return Helper.createResponseEntity(authLoginService.logout());
    }

    @PostMapping(MappingConstants.API_AUTH_CHANGE_PASSWORD)
    public ResponseEntity<?> changePassword(@Valid @RequestBody AuthChangePasswordRequest request) {
        return Helper.createResponseEntity(authLoginService.changePassword(request));
    }
}
