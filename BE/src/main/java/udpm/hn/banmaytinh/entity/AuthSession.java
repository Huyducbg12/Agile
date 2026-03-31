package udpm.hn.banmaytinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.banmaytinh.entity.base.PrimaryEntity;
import udpm.hn.banmaytinh.infrastructure.constant.EntityProperties;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Entity
@Table(name = "auth_session")
public class AuthSession extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_tai_khoan")
    private TaiKhoan taiKhoan;

    @Column(name = "access_token", length = EntityProperties.LENGTH_CONTENT)
    private String accessToken;

    @Column(name = "refresh_token", length = EntityProperties.LENGTH_CONTENT)
    private String refreshToken;

    @Column(name = "access_expired_at")
    private LocalDateTime accessExpiredAt;

    @Column(name = "refresh_expired_at")
    private LocalDateTime refreshExpiredAt;

    @Column(name = "last_access_at")
    private LocalDateTime lastAccessAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "login_ip", length = EntityProperties.LENGTH_NAME)
    private String loginIp;

    @Column(name = "user_agent", length = EntityProperties.LENGTH_DESCRIPTION)
    private String userAgent;
}
