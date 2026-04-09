package udpm.hn.banmaytinh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.AuditLog;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.time.LocalDateTime;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    @Query("""
            select al
            from AuditLog al
            where al.status = :status
              and (:keyword is null or lower(al.actorUsername) like lower(concat('%', :keyword, '%'))
                   or lower(al.endpoint) like lower(concat('%', :keyword, '%'))
                   or lower(al.actionName) like lower(concat('%', :keyword, '%')))
              and (:roleCode is null or al.actorRole = :roleCode)
              and (:httpMethod is null or al.httpMethod = :httpMethod)
              and (:statusCode is null or al.statusCode = :statusCode)
              and (:fromTime is null or al.actionAt >= :fromTime)
              and (:toTime is null or al.actionAt <= :toTime)
            """)
    Page<AuditLog> findAllForAdmin(
            @Param("status") EntityStatus status,
            @Param("keyword") String keyword,
            @Param("roleCode") String roleCode,
            @Param("httpMethod") String httpMethod,
            @Param("statusCode") Integer statusCode,
            @Param("fromTime") LocalDateTime fromTime,
            @Param("toTime") LocalDateTime toTime,
            Pageable pageable
    );
}
