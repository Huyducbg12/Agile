package udpm.hn.banmaytinh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.banmaytinh.entity.AuthSession;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession, String> {

    @Query("""
            select session
            from AuthSession session
            join fetch session.taiKhoan account
            join fetch account.phanQuyen role
            where session.accessToken = :accessToken
              and session.status = :status
            """)
    Optional<AuthSession> findByAccessTokenAndStatus(@Param("accessToken") String accessToken, @Param("status") EntityStatus status);

    @Query("""
            select session
            from AuthSession session
            join fetch session.taiKhoan account
            join fetch account.phanQuyen role
            where session.refreshToken = :refreshToken
              and session.status = :status
            """)
    Optional<AuthSession> findByRefreshTokenAndStatus(@Param("refreshToken") String refreshToken, @Param("status") EntityStatus status);

    List<AuthSession> findAllByTaiKhoan_IdAndStatus(String taiKhoanId, EntityStatus status);
}
