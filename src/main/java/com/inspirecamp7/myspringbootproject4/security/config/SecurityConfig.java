package com.inspirecamp7.myspringbootproject4.security.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity  // 웹 시큐리티 활성화
@EnableMethodSecurity // 메서드 시큐리티 권한 체크 활성화
public class SecurityConfig {
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
		UserDetails admin = User
			.withUsername("adminboot")
			.password(passwordEncoder.encode("pwd1"))
			.roles("ADMIN")
			.build();
		UserDetails user = User
			.withUsername("userboot")
			.password(passwordEncoder.encode("pwd2"))
			.roles("USER")
			.build();
		return new InMemoryUserDetailsManager(admin, user);

	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		return http.csrf(csrf->csrf.disable())
			.authorizeHttpRequests(auth->{
				auth.requestMatchers("/api/users/welcome").permitAll()
					.requestMatchers("/api/users/**").authenticated();
			})
			.formLogin(withDefaults())
			.build();
	}

}
