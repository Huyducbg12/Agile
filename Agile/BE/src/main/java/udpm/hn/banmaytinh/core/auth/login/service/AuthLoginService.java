package udpm.hn.banmaytinh.core.auth.login.service;

import jakarta.servlet.http.HttpServletRequest;
import udpm.hn.banmaytinh.core.auth.login.model.request.AuthChangePasswordRequest;
import udpm.hn.banmaytinh.core.auth.login.model.request.AuthLoginRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface AuthLoginService {

    ResponseObject<?> login(AuthLoginRequest request, HttpServletRequest servletRequest);

    ResponseObject<?> getCurrentUser();

    ResponseObject<?> logout();

    ResponseObject<?> changePassword(AuthChangePasswordRequest request);
}
