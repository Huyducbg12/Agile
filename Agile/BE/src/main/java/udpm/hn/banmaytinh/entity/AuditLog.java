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
@Table(name = "audit_log")
public class AuditLog extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_tai_khoan")
    private TaiKhoan taiKhoan;

    @Column(name = "actor_username", length = EntityProperties.LENGTH_NAME)
    private String actorUsername;

    @Column(name = "actor_role", length = EntityProperties.LENGTH_NAME)
    private String actorRole;

    @Column(name = "action_name", length = EntityProperties.LENGTH_NAME)
    private String actionName;

    @Column(name = "http_method", length = 20)
    private String httpMethod;

    @Column(name = "endpoint", length = EntityProperties.LENGTH_URL)
    private String endpoint;

    @Column(name = "ip_address", length = EntityProperties.LENGTH_NAME)
    private String ipAddress;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "note", length = EntityProperties.LENGTH_DESCRIPTION)
    private String note;

    @Column(name = "action_at")
    private LocalDateTime actionAt;
}
