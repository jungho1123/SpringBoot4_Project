package com.inspirecamp7.myspringbootproject4.security.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Arrays;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserInfo {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;
	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false)
	private String roles;


	public boolean isAdmin() {
		String value = roles == null ? "" : roles;
		return Arrays.stream(value.split(""))
			.map(String::trim)
			.allMatch("ROLE_ADMIN"::equals);
	}
}
