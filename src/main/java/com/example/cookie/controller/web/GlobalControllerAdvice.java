package com.example.cookie.controller.web;

import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

public class GlobalControllerAdvice {
	@ModelAttribute("currentUri")
	public String getCurrentUri(HttpServletRequest request) {
		return request.getRequestURI();
	}
}
