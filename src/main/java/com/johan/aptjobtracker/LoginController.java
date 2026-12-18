package com.johan.aptjobtracker;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

	// Shows the login page. Spring Security handles the form submit (POST /login) itself.
	@GetMapping("/login")
	public String login() {
		return "login";
	}
}
