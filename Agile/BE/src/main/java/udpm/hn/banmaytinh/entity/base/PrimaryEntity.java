package udpm.hn.banmaytinh.entity.base;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.banmaytinh.infrastructure.constant.CreatePrimaryEntityListener;
import udpm.hn.banmaytinh.infrastructure.constant.EntityProperties;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
@EntityListeners(CreatePrimaryEntityListener.class)
public abstract class PrimaryEntity extends AuditEntity implements IsIdentified {

    @Id
    @Column(length = EntityProperties.LENGTH_ID, updatable = false)
    private String id;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "trang_thai")
    private EntityStatus status = EntityStatus.ACTIVE;
}
