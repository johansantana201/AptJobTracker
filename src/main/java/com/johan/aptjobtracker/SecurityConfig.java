package com.johan.aptjobtracker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	private static final int THIRTY_DAYS_IN_SECONDS = 30 * 24 * 60 * 60;

	// Which pages need a login, and how logging in and out works.
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http,
			@Value("${app.remember-me-key}") String rememberMeKey) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				// The login page and its styles must be reachable before logging in.
				.requestMatchers("/login", "/css/**").permitAll()
				// Everything else (the jobs) needs a login.
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/jobs", true))
			// "Keep me logged in": a signed cookie so he doesn't have to
			// type his password on his phone every day.
			.rememberMe(remember -> remember
				.key(rememberMeKey)
				.tokenValiditySeconds(THIRTY_DAYS_IN_SECONDS))
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout"));
		return http.build();
	}

	// Stores passwords as a one-way hash (bcrypt), never as plain text.
	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	// The app has one user: him. The username and password come from
	// environment variables, so they are never written in the code or the repo.
	@Bean
	public UserDetailsService userDetailsService(
			@Value("${app.username}") String username,
			@Value("${app.password}") String password,
			PasswordEncoder passwordEncoder) {
		return new InMemoryUserDetailsManager(
			User.withUsername(username)
				.password(passwordEncoder.encode(password))
				.roles("USER")
				.build());
	}
}
