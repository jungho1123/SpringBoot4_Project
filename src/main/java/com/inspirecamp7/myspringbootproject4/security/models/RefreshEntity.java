package com.inspirecamp7.myspringbootproject4.security.models;

import java.time.LocalDateTime;

import org.springframework.data.repository.NoRepositoryBean;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;

	@Column(nullable = false, unique = true)
	private String userName;
	@Column(nullable = false)
	private String refreshToken;
	@Column(nullable = false)
	private LocalDateTime refreshTokenExpiry;

	public RefreshEntity(String userName, String refreshToken, LocalDateTime refreshTokenExpiry) {
		this.userName = userName;
		this.refreshToken = refreshToken;
		this.refreshTokenExpiry = refreshTokenExpiry;
	}

	public void updateToken(String refreshToken, LocalDateTime refreshTokenExpiry) {
		this.refreshToken = refreshToken;
		this.refreshTokenExpiry = refreshTokenExpiry;
	}

	public boolean isExpired() {
		return LocalDateTime.now().isAfter(refreshTokenExpiry);
	}
}
