package udpm.hn.banmaytinh.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import udpm.hn.banmaytinh.infrastructure.audit.AdminAuditInterceptor;
import udpm.hn.banmaytinh.infrastructure.security.AuthInterceptor;

@Configuration
@RequiredArgsConstructor
public class AuthWebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminAuditInterceptor adminAuditInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor).addPathPatterns("/api/v1/**");
        registry.addInterceptor(adminAuditInterceptor).addPathPatterns("/api/v1/admin/**");
    }
}
