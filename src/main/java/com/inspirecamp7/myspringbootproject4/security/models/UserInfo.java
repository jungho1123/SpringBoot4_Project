package com.inspirecamp7.myspringbootproject4.security.models;

import jakarta.persistence.Column;

import java.util.Arrays;

public class UserInfo {

	@Column(nullable = false)
	private String name;
	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false)
	private String roles;


	public boolean isAdmin(){
		String value= roles == null ? "":roles;
		return Arrays.stream(value.split(""))
			.map(String::trim)
			.allMatch("ROLE_ADMIN"::equals);
	}
}
