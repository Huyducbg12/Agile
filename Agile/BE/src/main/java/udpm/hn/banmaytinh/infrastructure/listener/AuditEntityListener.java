package udpm.hn.banmaytinh.infrastructure.listener;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import udpm.hn.banmaytinh.entity.base.AuditEntity;

import java.time.LocalDateTime;
import java.util.Calendar;

public class AuditEntityListener {

    @PrePersist
    private void onCreate(AuditEntity entity) {
        entity.setCreatedDate(getCurrentTime());
        entity.setLastModifiedDate(getCurrentTime());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        if (entity.getCreatedBy() == null) {
            entity.setCreatedBy("system");
        }
        if (entity.getUpdatedBy() == null) {
            entity.setUpdatedBy(entity.getCreatedBy());
        }
    }

    @PreUpdate
    private void onUpdate(AuditEntity entity) {
        entity.setLastModifiedDate(getCurrentTime());
        entity.setUpdatedAt(LocalDateTime.now());
        if (entity.getUpdatedBy() == null) {
            entity.setUpdatedBy("system");
        }
    }

    private long getCurrentTime() {
        return Calendar.getInstance().getTimeInMillis();
    }
}
