package com.example.cookie.controller.web;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.cookie.dto.CreateCommentDto;
import com.example.cookie.dto.UpdateCommentDto;
import com.example.cookie.entity.Comment;
import com.example.cookie.entity.User;
import com.example.cookie.service.CommentService;
import com.example.cookie.service.UserService;

@Controller
@RequestMapping("/comments")
public class CommentController {

	private final CommentService commentService;
	private final UserService userService;

	public CommentController(CommentService commentService, UserService userService) {

		this.commentService = commentService;
		this.userService = userService;
	}

	@GetMapping("/create/{productId}")
	public String showCreateCommentPage(Model model, Principal principal, @PathVariable int productId,
			@RequestHeader(value = "Referer", required = false) String referer) {
		// Spring Security sets principal.getName() to the user's email
		String email = principal.getName();
		User managedUser = userService.getUserByEmail(email);

		CreateCommentDto commentDto = commentService.createInitialCommentDtoForCreate(managedUser, productId);

		// Set a fallback if referer is missing
		String returnUrl = (referer != null && !referer.isEmpty()) ? referer : "/products/" + productId;
		commentDto.setRedirectUrl(returnUrl);

		model.addAttribute("loggedInUser", managedUser);
		model.addAttribute("commentDto", commentDto);

		return "comments/create-comment";
	}

	@PostMapping("/create")
	public String createComment(@ModelAttribute("commentDto") CreateCommentDto commentDto, BindingResult bindingResult,
			Model model, Principal principal, @RequestHeader(value = "Referer", required = false) String referer) {

		String email = principal.getName();
		User managedUser = userService.getUserByEmail(email);
		int sessionUserId = managedUser.getId();
		
		if (bindingResult.hasErrors()) {
			model.addAttribute("loggedInUser", managedUser);
			model.addAttribute("commentDto", commentDto);

			return "comments/create-comment";
		}

		commentService.addComment(sessionUserId, commentDto);

		// Use the passed redirectUrl if available, otherwise fallback to the product
		// details page
		String targetUrl = (commentDto.getRedirectUrl() != null && !commentDto.getRedirectUrl().isEmpty())
				? commentDto.getRedirectUrl()
				: "/products/" + commentDto.getProductId();

		return "redirect:" + targetUrl + "?commentCreated";
	}

	@GetMapping("/edit/{commentId}")
	public String showEditCommentPage(Model model, @PathVariable int commentId, Principal principal) {
		String email = principal.getName();
		User managedUser = userService.getUserByEmail(email);

		// 1. Fetch existing comment from database
		Comment comment = commentService.getCommentById(commentId);

		// 2. Security Check: ensure logged-in user owns this comment
		if (comment.getUser().getId() != managedUser.getId()) {
			return "redirect:/products/" + comment.getProduct().getId();
		}

		// create comment dto
		UpdateCommentDto commentDto = commentService.createInitialCommentDtoForUpdate(comment, managedUser);

		model.addAttribute("commentDto", commentDto);

		// model add comment dto
		return "comments/edit-comment";
	}

	@PostMapping("/edit")
	public String editComment(@ModelAttribute UpdateCommentDto commentDto, Principal principal) {
		String email = principal.getName();
		User managedUser = userService.getUserByEmail(email);
		int sessionUserId = managedUser.getId();

		commentService.updateComment(sessionUserId, commentDto);

		return "redirect:/products/" + commentDto.getProductId() + "?commentUpdated";
	}

	@GetMapping("/delete/{productId}")
	public String deleteComment(@PathVariable int productId, Principal principal) {
		String email = principal.getName();
		User managedUser = userService.getUserByEmail(email);
		int sessionUserId = managedUser.getId();

		commentService.deleteComment(sessionUserId, productId);

		return "redirect:/products/" + productId;
	}

}
