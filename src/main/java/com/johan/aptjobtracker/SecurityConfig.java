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
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;

@Configuration
public class SecurityConfig {

	private static final int THIRTY_DAYS_IN_SECONDS = 30 * 24 * 60 * 60;

	// Which pages need a login, and how logging in and out works.
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http,
			@Value("${app.remember-me-key}") String rememberMeKey,
			@Value("${app.password}") String password,
			UserDetailsService userDetailsService) throws Exception {
		RememberMeServices rememberMeServices =
			new RestartSafeRememberMeServices(rememberMeKey, userDetailsService, password);

		http
			.authorizeHttpRequests(auth -> auth
				// Reachable before logging in: the login page, its styles and script,
				// and the error page (otherwise an error would bounce to the login page
				// or show Spring's plain "Whitelabel" page).
				.requestMatchers("/login", "/error", "/css/**", "/js/**").permitAll()
				// Everything else needs a login.
				.anyRequest().authenticated())
			// Keep the security (CSRF) token in a cookie instead of the server's memory.
			// Render's free plan restarts the app after 15 idle minutes, which wipes
			// server memory. With the token in memory, a form left open across a restart
			// (the login page, or a half-filled job) would be rejected on submit.
			.csrf(csrf -> csrf
				.csrfTokenRepository(new CookieCsrfTokenRepository()))
			.exceptionHandling(ex -> ex
				.accessDeniedHandler(accessDeniedHandler()))
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/jobs", true))
			// "Keep me logged in": a signed cookie so he doesn't have to
			// type his password on his phone every day.
			.rememberMe(remember -> remember
				.key(rememberMeKey)
				.rememberMeServices(rememberMeServices))
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout"));
		return http.build();
	}

	// The "keep me logged in" cookie holds a signature made from the username, expiry
	// date, the secret key, and the password. Spring normally signs with the stored
	// password *hash*. But bcrypt makes a different hash every time the app starts
	// (it adds a random salt), and Render's free plan restarts the app after 15 idle
	// minutes. So every restart made old cookies invalid and logged him out.
	// This signs with the actual password instead, which stays the same across restarts.
	// The cookie still never contains the password (only a SHA-256 hash of it mixed
	// with the secret key), and changing APP_PASSWORD still logs out every device.
	private static final class RestartSafeRememberMeServices extends TokenBasedRememberMeServices {
		private final String password;

		RestartSafeRememberMeServices(String key, UserDetailsService users, String password) {
			super(key, users);
			this.password = password;
			setTokenValiditySeconds(THIRTY_DAYS_IN_SECONDS);
		}

		@Override
		protected String makeTokenSignature(long expiry, String username, String storedHash,
				RememberMeTokenAlgorithm algorithm) {
			return super.makeTokenSignature(expiry, username, password, algorithm);
		}

		@Override
		@SuppressWarnings("deprecation")
		protected String makeTokenSignature(long expiry, String username, String storedHash) {
			return super.makeTokenSignature(expiry, username, password);
		}
	}

	// If a form's security token is missing or stale (for example, the page sat open
	// for a long time), send him back to the login page with a "please try again"
	// message instead of an error page. Any other "access denied" uses the normal
	// 403 handling, which shows templates/error.html.
	private AccessDeniedHandler accessDeniedHandler() {
		AccessDeniedHandler standard = new AccessDeniedHandlerImpl();
		return (request, response, exception) -> {
			if (exception instanceof CsrfException) {
				response.sendRedirect(request.getContextPath() + "/login?expired");
			} else {
				standard.handle(request, response, exception);
			}
		};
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
