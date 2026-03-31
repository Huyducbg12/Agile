package udpm.hn.banmaytinh.infrastructure.security;

import org.springframework.http.HttpStatus;
import udpm.hn.banmaytinh.exception.AppException;

public final class AuthContextHolder {

    private static final ThreadLocal<AuthUserPrincipal> CONTEXT = new ThreadLocal<>();

    private AuthContextHolder() {
    }

    public static void set(AuthUserPrincipal principal) {
        CONTEXT.set(principal);
    }

    public static AuthUserPrincipal get() {
        return CONTEXT.get();
    }

    public static AuthUserPrincipal getRequired() {
        AuthUserPrincipal principal = get();
        if (principal == null) {
            throw new AppException("Vui long dang nhap de tiep tuc", HttpStatus.UNAUTHORIZED);
        }
        return principal;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
