package com.inspirecamp7.myspringbootproject4.security.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.inspirecamp7.myspringbootproject4.security.models.RefreshEntity;

public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {
	Optional<RefreshEntity> findByUserName(String userName);

	@Modifying
	@Query("DELETE FROM RefreshEntity r WHERE r.userName = :userName")
	void deleteByUserName(String userName);

	@Modifying
	@Query("DELETE FROM RefreshEntity r WHERE r.refreshTokenExpiry < :now")
	void deleteExpiredRefreshTokens(@Param("now") LocalDateTime now);
}
