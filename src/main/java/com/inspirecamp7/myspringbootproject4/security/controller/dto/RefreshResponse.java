package com.inspirecamp7.myspringbootproject4.security.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RefreshResponse {
	private String accessToken;
	private String refreshToken;
	private String userName;

	public static RefreshResponse of(String accessToken, String refreshToken,UserInfoResponse userInfoResponse) {
		return new RefreshResponse(accessToken, refreshToken,userInfoResponse.getEmail());
	}
}
