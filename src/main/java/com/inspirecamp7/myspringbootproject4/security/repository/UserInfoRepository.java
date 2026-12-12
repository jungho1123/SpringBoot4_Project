package com.inspirecamp7.myspringbootproject4.security.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.inspirecamp7.myspringbootproject4.security.models.UserInfo;

public interface UserInfoRepository extends JpaRepository<UserInfo, Long> {
	Optional<UserInfo> findByEmail(String email);
}
