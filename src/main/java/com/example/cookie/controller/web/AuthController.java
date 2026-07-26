package com.example.cookie.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.cookie.dto.LoginUserDto;
import com.example.cookie.dto.SignupUserDto;
import com.example.cookie.entity.User;
import com.example.cookie.exception.EmailAlreadyExistsException;
import com.example.cookie.service.AuthService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("")
public class AuthController {

	private final AuthService authService;

	AuthController(AuthService authService) {
		this.authService = authService;
	}

	@GetMapping("/login")
	public String loginPage(Model model) {
		model.addAttribute("userLoginDto", new LoginUserDto());

		return "users/login";
	}

//	@PostMapping("/login")
//	public String loginUser(@Valid @ModelAttribute("userLoginDto") LoginUserDto userDto, BindingResult bindingResult,
//			Model model, HttpSession session) {
//	
//		try {
//			User user = authService.authenticate(userDto.getEmail(), userDto.getPassword());
//
//			session.setAttribute("loggedInUserId", user.getId());
//			return "redirect:/?login";
//
//		} catch (BadCredentialsException ex) {
//			// Catch custom/auth errors and dispaly them on the form
//			model.addAttribute("error", ex.getMessage());
//			return "users/login";
//		}
//	}

	@GetMapping("/signup")
	public String signupPage(Model model) {
		model.addAttribute("userDto", new SignupUserDto());

		return "users/signup";
	}

	@PostMapping("/signup")
	public String registerUser(@Valid @ModelAttribute("userDto") SignupUserDto userDto, BindingResult bindingResult,
			Model model, HttpSession session) {
		if (bindingResult.hasErrors()) {
			System.out.println("Reach bindingresult");
			return "users/signup";
		}

		try {
			User user = authService.registerUser(userDto);
			session.setAttribute("loggedInUserId", user.getId());
			System.out.println("Reach authservice");

			return "redirect:/login?registered";
		} catch (EmailAlreadyExistsException ex) {
			model.addAttribute("error", ex.getMessage());

			return "users/signup";
		}
	}

	@GetMapping("/reset-password")
	public String showResetPasswordPage() {
		return "users/reset-password";
	}

	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam("email") String email, @RequestParam("password") String password,
			@RequestParam("confirmPassword") String confirmPassword, Model model) {
		if (!password.equals(confirmPassword)) {
			model.addAttribute("error", "Passwords do not match");

			return "users/reset-password?resetSuccess";
		}

		try {
			authService.resetPasswordByEmail(email, password);
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());

			return "users/reset-password";
		}
		return "redirect:/login?resetSuccess";
	}

	@PostMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();

		return "redirect:/login?logout";
	}

}
