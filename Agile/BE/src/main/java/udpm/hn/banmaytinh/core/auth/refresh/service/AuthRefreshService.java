package udpm.hn.banmaytinh.core.auth.refresh.service;

import jakarta.servlet.http.HttpServletRequest;
import udpm.hn.banmaytinh.core.auth.refresh.model.request.AuthRefreshRequest;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

public interface AuthRefreshService {

    ResponseObject<?> refresh(AuthRefreshRequest request, HttpServletRequest servletRequest);
}
